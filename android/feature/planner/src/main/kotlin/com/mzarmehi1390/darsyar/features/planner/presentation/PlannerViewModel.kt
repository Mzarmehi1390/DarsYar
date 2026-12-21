package com.mzarmehi1390.darsyar.features.planner.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mzarmehi1390.darsyar.core.common.TaskReminder
import com.mzarmehi1390.darsyar.core.common.TaskTags
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerCalendar
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerDayCopyService
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerDayCopyResult
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerOperations
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerRepository
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerWeekCopyService
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerWeekCopyResult
import com.mzarmehi1390.darsyar.features.planner.domain.StudyRecordOperations
import com.mzarmehi1390.darsyar.features.planner.domain.StudySessionOperations
import com.mzarmehi1390.darsyar.features.planner.domain.SessionValidation
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudySession
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyRecord
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTask
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTimerSnapshot
import com.mzarmehi1390.darsyar.features.planner.domain.FocusBreakSettings
import com.mzarmehi1390.darsyar.features.planner.domain.TaskRescheduleOperations
import com.mzarmehi1390.darsyar.features.planner.domain.TaskRescheduleTarget
import com.mzarmehi1390.darsyar.features.planner.domain.StudyTimerOperations
import com.mzarmehi1390.darsyar.features.planner.domain.StudyTimerState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

data class PlannerUiState(
    val tasks: List<StudyTask> = emptyList(),
    val sessions: List<StudySession> = emptyList(),
    val studyRecords: List<StudyRecord> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val timer: StudyTimerState = StudyTimerState(),
    val breakEnabled: Boolean = false,
    val breakMinutes: Int = FocusBreakSettings.DEFAULT_BREAK_MINUTES,
)

sealed interface PlannerActionResult {
    data object Success : PlannerActionResult
    data class Invalid(val reason: String) : PlannerActionResult
    data class Failure(val cause: Throwable) : PlannerActionResult
}

private data class PlannerCollections(
    val tasks: List<StudyTask>,
    val sessions: List<StudySession>,
    val studyRecords: List<StudyRecord>,
)

private data class PlannerSources(
    val tasks: List<StudyTask>,
    val sessions: List<StudySession>,
    val studyRecords: List<StudyRecord>,
    val timerSnapshot: StudyTimerSnapshot,
)

@HiltViewModel
class PlannerViewModel @Inject constructor(
    private val repository: PlannerRepository,
) : ViewModel() {
    private val actionError = MutableStateFlow<String?>(null)
    private val sessionMutationMutex = Mutex()
    private val timerMutationMutex = Mutex()
    private val timerClock = MutableStateFlow(System.currentTimeMillis())
    private val breakSettings = MutableStateFlow(FocusBreakSettings())
    private val breakTimer = MutableStateFlow<StudyTimerState?>(null)
    private val weekCopyService = PlannerWeekCopyService()
    private val dayCopyService = PlannerDayCopyService()

    init {
        // Only tick while a persisted focus timer is actively counting down.
        // An unconditional ticker makes coroutine-test's advanceUntilIdle() run
        // forever and wastes work whenever the planner is idle.
        viewModelScope.launch {
            repository.observeStudyTimer().collectLatest { snapshot ->
                val deadline = snapshot.deadlineEpochMillis
                    ?.takeIf { !snapshot.isPaused }
                    ?: return@collectLatest
                while (System.currentTimeMillis() < deadline) {
                    timerClock.value = System.currentTimeMillis()
                    delay(1_000)
                }
                val completedAt = System.currentTimeMillis()
                timerClock.value = completedAt
                finishFocusTimer(
                    expectedDeadlineEpochMillis = deadline,
                    nowEpochMillis = completedAt,
                    startBreakAfterCompletion = true,
                )
            }
        }
        viewModelScope.launch {
            breakTimer.collectLatest { activeBreak ->
                val deadline = activeBreak?.deadlineEpochMillis
                    ?.takeIf { activeBreak.isRunning }
                    ?: return@collectLatest
                while (System.currentTimeMillis() < deadline) {
                    timerClock.value = System.currentTimeMillis()
                    delay(1_000)
                }
                val completedAt = System.currentTimeMillis()
                timerClock.value = completedAt
                completeBreakTimer(
                    expectedDeadlineEpochMillis = deadline,
                    nowEpochMillis = completedAt,
                )
            }
        }
    }

    private val plannerCollections = combine(
        combine(
            repository.observeTasks(),
            repository.observeStudySessions(),
        ) { tasks, sessions -> tasks to sessions },
        repository.observeStudyRecords(),
    ) { taskAndSessions, studyRecords ->
        PlannerCollections(taskAndSessions.first, taskAndSessions.second, studyRecords)
    }

    private val plannerSources = combine(
        plannerCollections,
        repository.observeStudyTimer(),
    ) { collections, timerSnapshot ->
        PlannerSources(
            tasks = collections.tasks,
            sessions = collections.sessions,
            studyRecords = collections.studyRecords,
            timerSnapshot = timerSnapshot,
        )
    }

    val uiState: StateFlow<PlannerUiState> = combine(
        plannerSources,
        actionError,
        timerClock,
        breakSettings,
        breakTimer,
    ) { sources, error, now, settings, activeBreak ->
        val focusTimer = StudyTimerOperations.refresh(sources.timerSnapshot.toTimerState(), now)
        val displayedTimer = activeBreak?.let { StudyTimerOperations.refresh(it, now) } ?: focusTimer
        PlannerUiState(
            tasks = sources.tasks,
            sessions = sources.sessions,
            studyRecords = sources.studyRecords,
            isLoading = false,
            errorMessage = error,
            timer = displayedTimer,
            breakEnabled = settings.enabled,
            breakMinutes = settings.breakMinutes,
        )
    }.onStart { emit(PlannerUiState()) }
        .catch { throwable ->
            if (throwable is CancellationException) throw throwable
            emit(PlannerUiState(isLoading = false, errorMessage = throwable.message ?: "خطا در دریافت اطلاعات برنامه‌ریز"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlannerUiState())

    fun saveTask(task: StudyTask, onResult: (PlannerActionResult) -> Unit = {}) {
        val normalizedTask = task.copy(
            title = task.title.trim(),
            subject = task.subject.trim().ifBlank { "عمومی" },
            tags = TaskTags.sanitize(task.tags),
        )
        val invalid = validateTask(normalizedTask)
        if (invalid != null) {
            onResult(PlannerActionResult.Invalid(invalid))
            return
        }
        performAction(onResult) { repository.upsertTask(normalizedTask) }
    }

    fun rescheduleTask(
        task: StudyTask,
        target: TaskRescheduleTarget,
        today: LocalDate = LocalDate.now(),
        onResult: (PlannerActionResult) -> Unit = {},
    ) {
        val updated = TaskRescheduleOperations.reschedule(task, target, today)
        val invalid = validateTask(updated)
        if (invalid != null) {
            onResult(PlannerActionResult.Invalid(invalid))
            return
        }
        performAction(onResult) { repository.upsertTask(updated) }
    }

    private fun validateTask(task: StudyTask): String? = when {
        task.id.isBlank() -> "شناسهٔ کار معتبر نیست"
        task.title.isBlank() -> "عنوان کار نمی‌تواند خالی باشد"
        task.dueDate != null &&
            PlannerCalendar.parseDateKey(task.dueDate) == null -> "تاریخ کار معتبر نیست"
        task.reminderDaysBefore != null &&
            !TaskReminder.isValidDaysBefore(task.reminderDaysBefore) ->
            "یادآور کار معتبر نیست"
        task.reminderDaysBefore != null && task.dueDate == null ->
            "برای یادآور، تاریخ سررسید را انتخاب کن"
        !TaskReminder.isValidMinuteOfDay(task.reminderMinuteOfDay) ->
            "ساعت یادآور معتبر نیست"
        else -> null
    }

    fun deleteTask(id: String, onResult: (PlannerActionResult) -> Unit = {}) {
        if (id.isBlank()) {
            onResult(PlannerActionResult.Invalid("شناسهٔ کار معتبر نیست"))
            return
        }
        performAction(onResult) { repository.deleteTask(id) }
    }

    fun toggleTask(task: StudyTask, onResult: (PlannerActionResult) -> Unit = {}) =
        saveTask(task.copy(done = !task.done), onResult)

    fun saveSession(
        session: StudySession,
        onResult: (PlannerActionResult) -> Unit = {},
    ) {
        val normalizedSession = session.copy(
            title = session.title.trim(),
            subject = session.subject.trim().ifBlank { "عمومی" },
        )
        when (val validation = StudySessionOperations.validate(normalizedSession)) {
            SessionValidation.Valid -> Unit
            else -> {
                onResult(PlannerActionResult.Invalid(validation.message()))
                return
            }
        }
        viewModelScope.launch {
            val result = try {
                sessionMutationMutex.withLock {
                    // Read the latest persisted collection inside the mutation lock.
                    // This prevents concurrent saves from both passing overlap validation.
                    val currentSessions = repository.observeStudySessions().first()
                    val overlapping = PlannerOperations.hasOverlap(
                        sessions = currentSessions,
                        candidate = normalizedSession,
                        excludingId = normalizedSession.id,
                    )
                    if (overlapping) {
                        PlannerActionResult.Invalid("این بازهٔ زمانی با برنامهٔ دیگری تداخل دارد")
                    } else {
                        repository.upsertStudySession(normalizedSession)
                        actionError.update { null }
                        PlannerActionResult.Success
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                actionError.update { failure.message ?: "ذخیرهٔ جلسهٔ مطالعه ناموفق بود" }
                PlannerActionResult.Failure(failure)
            }
            // Keep client callbacks outside the persistence try/catch. A callback failure
            // must never be mistaken for a database failure or trigger a second callback.
            onResult(result)
        }
    }

    fun deleteSession(id: String, onResult: (PlannerActionResult) -> Unit = {}) {
        if (id.isBlank()) {
            onResult(PlannerActionResult.Invalid("شناسهٔ جلسه معتبر نیست"))
            return
        }
        performSessionAction(onResult) { repository.deleteStudySession(id) }
    }

    private fun performSessionAction(
        onResult: (PlannerActionResult) -> Unit,
        action: suspend () -> Unit,
    ) {
        viewModelScope.launch {
            val result = try {
                sessionMutationMutex.withLock {
                    action()
                    actionError.update { null }
                    PlannerActionResult.Success
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                actionError.update { failure.message ?: "انجام عملیات جلسه ناموفق بود" }
                PlannerActionResult.Failure(failure)
            }
            // Keep callbacks outside the persistence try/catch and mutation lock.
            onResult(result)
        }
    }

    fun toggleSession(session: StudySession, onResult: (PlannerActionResult) -> Unit = {}) =
        saveSession(session.copy(completed = !session.completed), onResult)

    fun copyWeekToNext(sourceWeekStart: LocalDate, onResult: (PlannerActionResult) -> Unit = {}) {
        viewModelScope.launch {
            val result = try {
                sessionMutationMutex.withLock {
                    val plan = weekCopyService.createNextWeekPlan(
                        sessions = repository.observeStudySessions().first(),
                        tasks = repository.observeTasks().first(),
                        sourceWeekStart = sourceWeekStart,
                        createSessionId = { UUID.randomUUID().toString() },
                        createTaskId = { UUID.randomUUID().toString() },
                    )
                    when (repository.copyWeekPlan(plan)) {
                        is PlannerWeekCopyResult.Copied -> {
                            actionError.update { null }
                            PlannerActionResult.Success
                        }
                        PlannerWeekCopyResult.TargetWeekNotEmpty ->
                            PlannerActionResult.Invalid("هفتهٔ مقصد از قبل برنامه دارد؛ هیچ موردی جایگزین نشد")
                        PlannerWeekCopyResult.SessionConflict ->
                            PlannerActionResult.Invalid("جلسه‌های کپی‌شده با برنامه‌های هفتگی موجود تداخل دارند")
                        PlannerWeekCopyResult.IdCollision ->
                            PlannerActionResult.Invalid("شناسهٔ برنامهٔ کپی‌شده تکراری است")
                        PlannerWeekCopyResult.SourceChanged ->
                            PlannerActionResult.Invalid("برنامهٔ هفتهٔ مبدأ تغییر کرده است؛ دوباره تلاش کن")
                        PlannerWeekCopyResult.InvalidPlan ->
                            PlannerActionResult.Invalid("ساختار برنامهٔ هفتگی کپی‌شده معتبر نیست؛ دوباره تلاش کن")
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                actionError.update { failure.message ?: "کپی برنامهٔ هفتگی ناموفق بود" }
                PlannerActionResult.Failure(failure)
            }
            onResult(result)
        }
    }

    fun copySelectedDayTo(
        sourceDate: LocalDate,
        targetDate: LocalDate,
        onResult: (PlannerActionResult) -> Unit = {},
    ) {
        if (sourceDate == targetDate) {
            onResult(PlannerActionResult.Invalid("روز مبدأ و مقصد نمی‌توانند یکسان باشند"))
            return
        }
        viewModelScope.launch {
            val result = try {
                sessionMutationMutex.withLock {
                    val plan = dayCopyService.createPlan(
                        sessions = repository.observeStudySessions().first(),
                        sourceDate = sourceDate,
                        targetDate = targetDate,
                        createId = { UUID.randomUUID().toString() },
                    )
                    when (repository.copyDayPlan(plan)) {
                        is PlannerDayCopyResult.Copied -> {
                            actionError.update { null }
                            PlannerActionResult.Success
                        }
                        PlannerDayCopyResult.TargetDateNotEmpty ->
                            PlannerActionResult.Invalid("روز مقصد از قبل جلسه دارد؛ هیچ موردی جایگزین نشد")
                        PlannerDayCopyResult.SessionConflict ->
                            PlannerActionResult.Invalid("جلسه‌های این روز با برنامهٔ هفتگی موجود تداخل دارند")
                        PlannerDayCopyResult.IdCollision ->
                            PlannerActionResult.Invalid("شناسه یا تاریخ جلسهٔ کپی‌شده معتبر نیست")
                        PlannerDayCopyResult.SourceChanged ->
                            PlannerActionResult.Invalid("برنامهٔ روز مبدأ تغییر کرده است؛ دوباره تلاش کن")
                        PlannerDayCopyResult.InvalidPlan ->
                            PlannerActionResult.Invalid("ساختار برنامهٔ کپی‌شده معتبر نیست؛ دوباره تلاش کن")
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                actionError.update { failure.message ?: "کپی برنامهٔ روزانه ناموفق بود" }
                PlannerActionResult.Failure(failure)
            }
            onResult(result)
        }
    }

    fun setBreakEnabled(enabled: Boolean) {
        if (uiState.value.timer.hasStarted) return
        breakSettings.update { it.copy(enabled = enabled) }
    }

    fun setBreakMinutes(minutes: Int) {
        if (uiState.value.timer.hasStarted) return
        breakSettings.update { it.copy(breakMinutes = FocusBreakSettings.sanitize(minutes)) }
    }

    fun startFocusTimer(durationSeconds: Int, subject: String) {
        val normalizedSubject = subject.trim().take(120).ifBlank { "عمومی" }
        viewModelScope.launch {
            timerMutationMutex.withLock {
                val now = System.currentTimeMillis()
                val started = StudyTimerOperations.start(durationSeconds, now)
                repository.saveStudyTimer(
                    StudyTimerSnapshot(
                        durationSeconds = started.durationSeconds,
                        remainingSeconds = started.remainingSeconds,
                        deadlineEpochMillis = started.deadlineEpochMillis,
                        startedAtEpochMillis = now,
                        subject = normalizedSubject,
                        isPaused = false,
                    ),
                )
                breakTimer.value = null
                actionError.update { null }
            }
        }
    }

    fun pauseFocusTimer() {
        viewModelScope.launch {
            timerMutationMutex.withLock {
                val nowEpochMillis = System.currentTimeMillis()
                val activeBreak = breakTimer.value
                if (activeBreak != null) {
                    val paused = StudyTimerOperations.pause(activeBreak, nowEpochMillis)
                    breakTimer.value = if (paused.isComplete) null else paused
                    timerClock.value = nowEpochMillis
                    return@withLock
                }
                val snapshot = repository.observeStudyTimer().first()
                val paused = StudyTimerOperations.pause(snapshot.toTimerState(), nowEpochMillis)
                if (paused.isComplete) {
                    // If the deadline expires while the user presses pause, the
                    // repository update would cancel the expiry collector. Finalize
                    // here instead of persisting an unresumable completed timer.
                    finishFocusTimerLocked(
                        nowEpochMillis = nowEpochMillis,
                        startBreakAfterCompletion = true,
                    )
                } else {
                    repository.saveStudyTimer(snapshot.copy(
                        remainingSeconds = paused.remainingSeconds,
                        deadlineEpochMillis = null,
                        isPaused = true,
                    ))
                }
            }
        }
    }

    fun resumeFocusTimer() {
        viewModelScope.launch {
            timerMutationMutex.withLock {
                val nowEpochMillis = System.currentTimeMillis()
                val activeBreak = breakTimer.value
                if (activeBreak != null) {
                    val resumed = StudyTimerOperations.resume(activeBreak, nowEpochMillis)
                    breakTimer.value = if (resumed.isComplete) null else resumed
                    timerClock.value = nowEpochMillis
                    return@withLock
                }
                val snapshot = repository.observeStudyTimer().first()
                val resumed = StudyTimerOperations.resume(snapshot.toTimerState(), nowEpochMillis)
                repository.saveStudyTimer(snapshot.copy(
                    remainingSeconds = resumed.remainingSeconds,
                    deadlineEpochMillis = resumed.deadlineEpochMillis,
                    isPaused = !resumed.isRunning,
                ))
            }
        }
    }

    /** Ends the current focus interval and persists only active countdown time. */
    fun stopFocusTimer() {
        viewModelScope.launch {
            timerMutationMutex.withLock {
                val nowEpochMillis = System.currentTimeMillis()
                if (breakTimer.value != null) {
                    breakTimer.value = null
                    timerClock.value = nowEpochMillis
                    actionError.update { null }
                    return@withLock
                }
                finishFocusTimerLocked(nowEpochMillis = nowEpochMillis)
            }
        }
    }

    /** Reset is an explicit end action: partial focused time is saved before clearing. */
    fun resetFocusTimer() = stopFocusTimer()

    private suspend fun finishFocusTimer(
        expectedDeadlineEpochMillis: Long?,
        nowEpochMillis: Long,
        startBreakAfterCompletion: Boolean = false,
    ) {
        timerMutationMutex.withLock {
            finishFocusTimerLocked(
                expectedDeadlineEpochMillis = expectedDeadlineEpochMillis,
                nowEpochMillis = nowEpochMillis,
                startBreakAfterCompletion = startBreakAfterCompletion,
            )
        }
    }

    private suspend fun finishFocusTimerLocked(
        expectedDeadlineEpochMillis: Long? = null,
        nowEpochMillis: Long,
        startBreakAfterCompletion: Boolean = false,
    ) {
        val snapshot = repository.observeStudyTimer().first()
        if (expectedDeadlineEpochMillis != null &&
            snapshot.deadlineEpochMillis != expectedDeadlineEpochMillis
        ) return

        val refreshed = StudyTimerOperations.refresh(snapshot.toTimerState(), nowEpochMillis)
        if (refreshed.isRunning && expectedDeadlineEpochMillis != null) return

        val startedAt = snapshot.startedAtEpochMillis
        val activeSeconds = (snapshot.durationSeconds - refreshed.remainingSeconds)
            .coerceIn(0, snapshot.durationSeconds)
        if (startedAt != null && activeSeconds > 0) {
            val record = StudyRecordOperations.createWithDuration(
                id = "focus-$startedAt",
                subject = snapshot.subject.ifBlank { "عمومی" },
                startedAtEpochMillis = startedAt,
                endedAtEpochMillis = nowEpochMillis.coerceAtLeast(startedAt + 1L),
                durationSeconds = activeSeconds,
            )
            // Stable IDs plus REPLACE-on-conflict make recovery idempotent if the
            // process dies after inserting the record but before clearing the timer.
            repository.insertStudyRecord(record)
        }
        repository.clearStudyTimer()
        val settings = breakSettings.value
        breakTimer.value = if (startBreakAfterCompletion &&
            settings.enabled &&
            activeSeconds > 0 &&
            refreshed.isComplete
        ) {
            StudyTimerOperations.startBreak(settings.breakMinutes, nowEpochMillis)
        } else {
            null
        }
        timerClock.value = nowEpochMillis
        actionError.update { null }
    }

    private suspend fun completeBreakTimer(
        expectedDeadlineEpochMillis: Long,
        nowEpochMillis: Long,
    ) {
        timerMutationMutex.withLock {
            val activeBreak = breakTimer.value ?: return@withLock
            if (activeBreak.deadlineEpochMillis != expectedDeadlineEpochMillis) return@withLock
            val refreshed = StudyTimerOperations.refresh(activeBreak, nowEpochMillis)
            if (refreshed.isRunning) return@withLock
            breakTimer.value = null
            timerClock.value = nowEpochMillis
        }
    }

    fun clearError() {
        actionError.update { null }
    }

    private fun performAction(
        onResult: (PlannerActionResult) -> Unit,
        action: suspend () -> Unit,
    ) {
        viewModelScope.launch {
            val result = try {
                action()
                actionError.update { null }
                PlannerActionResult.Success
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                actionError.update { failure.message ?: "انجام عملیات با خطا روبه‌رو شد" }
                PlannerActionResult.Failure(failure)
            }
            // Do not catch exceptions thrown by UI/client callbacks as repository failures.
            onResult(result)
        }
    }

    private fun SessionValidation.message(): String = when (this) {
        SessionValidation.Valid -> ""
        SessionValidation.InvalidId -> "شناسهٔ جلسه معتبر نیست"
        SessionValidation.EmptyTitle -> "عنوان جلسه نمی‌تواند خالی باشد"
        SessionValidation.EmptySubject -> "نام درس نمی‌تواند خالی باشد"
        SessionValidation.InvalidWeekday -> "روز هفته معتبر نیست"
        SessionValidation.InvalidStartTime -> "زمان شروع معتبر نیست"
        SessionValidation.InvalidDuration -> "مدت جلسه باید بیشتر از صفر باشد"
        SessionValidation.CrossesMidnight -> "جلسه نباید از نیمه‌شب عبور کند"
        SessionValidation.InvalidDate -> "تاریخ جلسه معتبر نیست"
        SessionValidation.WeekdayDoesNotMatchDate -> "روز هفته با تاریخ جلسه هم‌خوانی ندارد"
    }
}

private fun StudyTimerSnapshot.toTimerState() = StudyTimerState(
    durationSeconds = durationSeconds,
    remainingSeconds = remainingSeconds,
    deadlineEpochMillis = deadlineEpochMillis,
    isRunning = !isPaused && deadlineEpochMillis != null,
    hasStarted = startedAtEpochMillis != null,
)
