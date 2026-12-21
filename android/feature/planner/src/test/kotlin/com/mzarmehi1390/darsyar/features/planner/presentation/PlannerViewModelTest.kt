package com.mzarmehi1390.darsyar.features.planner.presentation

import com.mzarmehi1390.darsyar.core.common.TaskPriority
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerRepository
import com.mzarmehi1390.darsyar.features.planner.domain.TaskRescheduleTarget
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerDayCopyPlan
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerDayCopyResult
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerWeekCopyPlan
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerWeekCopyResult
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudySession
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTask
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlannerViewModelTest {
    private val mainDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(mainDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun pausingAtExpiredDeadline_finalizesRecordAndClearsTimer() = runTest(mainDispatcher) {
        val expiredTimer = com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTimerSnapshot(
            durationSeconds = 60,
            remainingSeconds = 1,
            deadlineEpochMillis = 0L,
            startedAtEpochMillis = 0L,
            subject = "ریاضی",
            isPaused = false,
        )
        val repository = FakePlannerRepository(initialTimer = expiredTimer)
        val viewModel = PlannerViewModel(repository)

        viewModel.pauseFocusTimer()
        advanceUntilIdle()

        assertTrue(repository.studyRecordsSnapshot().single().subject == "ریاضی")
        assertEquals(60, repository.studyRecordsSnapshot().single().durationSeconds)
        assertEquals(
            com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTimerSnapshot(),
            repository.timerSnapshot(),
        )
    }

    @Test
    fun resettingActiveFocusPersistsIntervalForTodaySummary() = runTest(mainDispatcher) {
        val startedAt = System.currentTimeMillis() - 600_000L
        val pausedTimer = com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTimerSnapshot(
            durationSeconds = 1_500,
            remainingSeconds = 900,
            deadlineEpochMillis = null,
            startedAtEpochMillis = startedAt,
            subject = "ریاضی",
            isPaused = true,
        )
        val repository = FakePlannerRepository(initialTimer = pausedTimer)
        val viewModel = PlannerViewModel(repository)

        viewModel.resetFocusTimer()
        advanceUntilIdle()

        val localDate = java.time.Instant.ofEpochMilli(startedAt)
            .atZone(java.time.ZoneId.systemDefault())
            .toLocalDate()
        val summary = com.mzarmehi1390.darsyar.features.planner.domain.TodayFocusSummaryOperations.from(
            records = repository.studyRecordsSnapshot(),
            today = localDate,
        )
        assertEquals(1, summary.intervals)
        assertEquals(10, summary.totalMinutes)
        assertEquals(
            com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTimerSnapshot(),
            repository.timerSnapshot(),
        )
    }

    @Test
    fun idleFocusTimer_doesNotKeepVirtualSchedulerAlive() = runTest(mainDispatcher) {
        val viewModel = PlannerViewModel(FakePlannerRepository())

        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.timer.isRunning)
    }

    @Test
    fun completedFocusWithBreakEnabled_startsBreakAndStillRecordsFocusTime() = runTest(mainDispatcher) {
        val expiredTimer = com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTimerSnapshot(
            durationSeconds = 60,
            remainingSeconds = 1,
            deadlineEpochMillis = 0L,
            startedAtEpochMillis = 0L,
            subject = "ریاضی",
            isPaused = false,
        )
        val repository = FakePlannerRepository(initialTimer = expiredTimer)
        val viewModel = PlannerViewModel(repository)
        viewModel.setBreakEnabled(true)
        viewModel.setBreakMinutes(10)
        val stateJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        runCurrent()

        val breakState = viewModel.uiState.value
        assertEquals(
            com.mzarmehi1390.darsyar.features.planner.domain.StudyTimerPhase.Break,
            breakState.timer.phase,
        )
        assertEquals(600, breakState.timer.durationSeconds)
        assertTrue(breakState.breakEnabled)
        assertEquals(10, breakState.breakMinutes)
        assertEquals("ریاضی", repository.studyRecordsSnapshot().single().subject)

        // Break settings stay locked while the break is running.
        viewModel.setBreakEnabled(false)
        viewModel.setBreakMinutes(15)
        runCurrent()
        assertTrue(viewModel.uiState.value.breakEnabled)
        assertEquals(10, viewModel.uiState.value.breakMinutes)

        viewModel.stopFocusTimer()
        runCurrent()

        assertFalse(viewModel.uiState.value.timer.isRunning)
        assertEquals(
            com.mzarmehi1390.darsyar.features.planner.domain.StudyTimerPhase.Focus,
            viewModel.uiState.value.timer.phase,
        )
        assertEquals(1, repository.studyRecordsSnapshot().size)
        stateJob.cancel()
    }

    @Test
    fun copySelectedDayTo_createsFreshIncompleteDatedSessions() = runTest(mainDispatcher) {
        val source = StudySession(
            id = "source-session",
            title = "مطالعه ریاضی",
            subject = "ریاضی",
            weekday = 1,
            startMinutes = 9 * 60,
            durationMinutes = 45,
            completed = true,
            scheduledDate = "2026-11-23",
        )
        val repository = FakePlannerRepository(initialSessions = listOf(source))
        val viewModel = PlannerViewModel(repository)
        var result: PlannerActionResult? = null

        viewModel.copySelectedDayTo(
            sourceDate = java.time.LocalDate.parse("2026-11-23"),
            targetDate = java.time.LocalDate.parse("2026-11-24"),
        ) { result = it }
        advanceUntilIdle()

        assertEquals(PlannerActionResult.Success, result)
        assertEquals(2, repository.sessionsSnapshot().size)
        val copy = repository.sessionsSnapshot().single { it.id != source.id }
        assertEquals("2026-11-24", copy.scheduledDate)
        assertEquals(2, copy.weekday)
        assertEquals(9 * 60, copy.startMinutes)
        assertTrue(!copy.completed)
        assertEquals(source, repository.sessionsSnapshot().first { it.id == source.id })
    }

    @Test
    fun saveTask_persistsValidTaskAndReportsSuccess() = runTest(mainDispatcher) {
        val repository = FakePlannerRepository()
        val viewModel = PlannerViewModel(repository)
        val stateJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        val task = StudyTask(
            id = "task-1",
            title = "مرور جبر",
            subject = "ریاضی",
            dueDate = "2026-11-24",
        )
        var result: PlannerActionResult? = null

        viewModel.saveTask(task) { result = it }
        advanceUntilIdle()

        assertEquals(task, repository.tasks.value.single())
        assertEquals(PlannerActionResult.Success, result)
        assertTrue(viewModel.uiState.value.errorMessage == null)
        stateJob.cancel()
    }

    @Test
    fun saveTask_rejectsBlankTitleWithoutCallingRepository() = runTest(mainDispatcher) {
        val repository = FakePlannerRepository()
        val viewModel = PlannerViewModel(repository)
        var result: PlannerActionResult? = null

        viewModel.saveTask(StudyTask(id = "task-1", title = "  ", subject = "ریاضی")) {
            result = it
        }
        advanceUntilIdle()

        assertTrue(result is PlannerActionResult.Invalid)
        assertTrue(repository.savedTasks.isEmpty())
    }

    @Test
    fun saveTask_normalizesBlankSubjectAndTrimsTextBeforePersistence() = runTest(mainDispatcher) {
        val repository = FakePlannerRepository()
        val viewModel = PlannerViewModel(repository)
        var result: PlannerActionResult? = null

        viewModel.saveTask(
            StudyTask(
                id = "task-normalize",
                title = "  مرور فصل  ",
                subject = "   ",
            ),
        ) { result = it }
        advanceUntilIdle()

        assertEquals(PlannerActionResult.Success, result)
        assertEquals("مرور فصل", repository.tasks.value.single().title)
        assertEquals("عمومی", repository.tasks.value.single().subject)
    }

    @Test
    fun rescheduleTaskUpdatesDueDateReminderAndKeepsOtherFields() = runTest(mainDispatcher) {
        val repository = FakePlannerRepository()
        val viewModel = PlannerViewModel(repository)
        val task = StudyTask(
            id = "task-reschedule",
            title = "مرور فصل",
            subject = "ریاضی",
            done = true,
            dueDate = "2026-12-10",
            reminderDaysBefore = 3,
            priority = TaskPriority.High,
        )
        var result: PlannerActionResult? = null

        viewModel.rescheduleTask(
            task = task,
            target = TaskRescheduleTarget.Tomorrow,
            today = java.time.LocalDate.parse("2026-11-28"),
        ) { result = it }
        advanceUntilIdle()

        assertEquals(PlannerActionResult.Success, result)
        val saved = repository.savedTasks.single()
        assertEquals("2026-11-29", saved.dueDate)
        assertEquals(1, saved.reminderDaysBefore)
        assertEquals("مرور فصل", saved.title)
        assertEquals("ریاضی", saved.subject)
        assertTrue(saved.done)
        assertEquals(TaskPriority.High, saved.priority)
    }

    @Test
    fun rescheduleTaskRejectsInvalidTaskWithoutPersisting() = runTest(mainDispatcher) {
        val repository = FakePlannerRepository()
        val viewModel = PlannerViewModel(repository)
        val task = StudyTask(
            id = "task-invalid",
            title = " ",
            subject = "ریاضی",
            dueDate = "2026-12-10",
        )
        var result: PlannerActionResult? = null

        viewModel.rescheduleTask(
            task = task,
            target = TaskRescheduleTarget.NextWeek,
            today = java.time.LocalDate.parse("2026-11-28"),
        ) { result = it }
        advanceUntilIdle()

        assertTrue(result is PlannerActionResult.Invalid)
        assertTrue(repository.savedTasks.isEmpty())
    }

    @Test
    fun saveTask_persistsPriorityWithoutChangingReminderValidation() = runTest(mainDispatcher) {
        val repository = FakePlannerRepository()
        val viewModel = PlannerViewModel(repository)
        var result: PlannerActionResult? = null

        viewModel.saveTask(
            StudyTask(
                id = "task-priority",
                title = "تمرین اولویت‌دار",
                subject = "ریاضی",
                dueDate = "2026-11-24",
                reminderDaysBefore = 1,
                priority = TaskPriority.High,
            ),
        ) { result = it }
        advanceUntilIdle()

        assertEquals(PlannerActionResult.Success, result)
        val saved = repository.tasks.value.single()
        assertEquals(TaskPriority.High, saved.priority)
        assertEquals(1, saved.reminderDaysBefore)
    }

    @Test
    fun saveTask_normalizesOptionalTagsBeforePersistence() = runTest(mainDispatcher) {
        val repository = FakePlannerRepository()
        val viewModel = PlannerViewModel(repository)
        var result: PlannerActionResult? = null

        viewModel.saveTask(
            StudyTask(
                id = "task-tags",
                title = "تمرین برچسب‌دار",
                subject = "ریاضی",
                tags = listOf(" #مرور ", "مرور", "مهم", " "),
            ),
        ) { result = it }
        advanceUntilIdle()

        assertEquals(PlannerActionResult.Success, result)
        assertEquals(listOf("مرور", "مهم"), repository.tasks.value.single().tags)
    }

    @Test
    fun concurrentOverlappingSessionSaves_areSerializedAndOnlyOnePersists() = runTest(mainDispatcher) {
        val repository = FakePlannerRepository()
        val viewModel = PlannerViewModel(repository)
        val first = StudySession(
            id = "session-a",
            title = "مطالعه اول",
            subject = "ریاضی",
            weekday = 1,
            startMinutes = 9 * 60,
            durationMinutes = 60,
        )
        val second = first.copy(
            id = "session-b",
            title = "مطالعه دوم",
            startMinutes = 9 * 60 + 30,
        )
        val results = mutableListOf<PlannerActionResult>()

        viewModel.saveSession(first) { results += it }
        viewModel.saveSession(second) { results += it }
        advanceUntilIdle()

        assertEquals(1, repository.savedSessions.size)
        assertEquals(1, results.count { it == PlannerActionResult.Success })
        assertEquals(1, results.count { it is PlannerActionResult.Invalid })
    }

    @Test
    fun saveSession_persistsDatedSessionWithItsConcreteWeekday() = runTest(mainDispatcher) {
        val repository = FakePlannerRepository()
        val viewModel = PlannerViewModel(repository)
        val session = StudySession(
            id = "dated-session",
            title = "مطالعه تاریخ‌دار",
            subject = "ریاضی",
            weekday = 2,
            startMinutes = 10 * 60,
            durationMinutes = 45,
            scheduledDate = "2026-11-24",
        )
        var result: PlannerActionResult? = null

        viewModel.saveSession(session) { result = it }
        advanceUntilIdle()

        assertEquals(PlannerActionResult.Success, result)
        assertEquals(session, repository.sessionsSnapshot().single())
    }

    @Test
    fun saveSession_rejectsWeekdayThatDoesNotMatchScheduledDate() = runTest(mainDispatcher) {
        val repository = FakePlannerRepository()
        val viewModel = PlannerViewModel(repository)
        val inconsistent = StudySession(
            id = "dated-weekday-mismatch",
            title = "جلسه با روز ناسازگار",
            subject = "ریاضی",
            weekday = 1,
            startMinutes = 10 * 60,
            durationMinutes = 45,
            scheduledDate = "2026-11-24",
        )
        var result: PlannerActionResult? = null

        viewModel.saveSession(inconsistent) { result = it }
        advanceUntilIdle()

        assertTrue(result is PlannerActionResult.Invalid)
        assertTrue(repository.savedSessions.isEmpty())
        assertTrue(repository.sessionsSnapshot().isEmpty())
    }

    @Test
    fun saveSession_trimsTitleAndUsesGeneralSubjectWhenSubjectIsBlank() = runTest(mainDispatcher) {
        val repository = FakePlannerRepository()
        val viewModel = PlannerViewModel(repository)
        val session = StudySession(
            id = "session-normalize",
            title = "  مرور فصل  ",
            subject = "   ",
            weekday = 2,
            startMinutes = 16 * 60,
            durationMinutes = 55,
            scheduledDate = "2026-11-24",
        )
        var result: PlannerActionResult? = null

        viewModel.saveSession(session) { result = it }
        advanceUntilIdle()

        assertEquals(PlannerActionResult.Success, result)
        val saved = repository.sessionsSnapshot().single()
        assertEquals("مرور فصل", saved.title)
        assertEquals("عمومی", saved.subject)
        assertEquals("session-normalize", saved.id)
        assertEquals("2026-11-24", saved.scheduledDate)
        assertEquals(16 * 60, saved.startMinutes)
        assertEquals(55, saved.durationMinutes)
    }

    @Test
    fun saveSession_persistsWeeklyLegacySessionWithoutDate() = runTest(mainDispatcher) {
        val repository = FakePlannerRepository()
        val viewModel = PlannerViewModel(repository)
        val session = StudySession(
            id = "weekly-session",
            title = "مطالعه هفتگی",
            subject = "علوم",
            weekday = 4,
            startMinutes = 16 * 60,
            durationMinutes = 30,
        )
        var result: PlannerActionResult? = null

        viewModel.saveSession(session) { result = it }
        advanceUntilIdle()

        assertEquals(PlannerActionResult.Success, result)
        assertEquals(session, repository.sessionsSnapshot().single())
        assertEquals(null, repository.sessionsSnapshot().single().scheduledDate)
    }

    @Test
    fun saveSession_rejectsOverlappingOccurrence() = runTest(mainDispatcher) {
        val existing = StudySession(
            id = "session-1",
            title = "مطالعه اول",
            subject = "ریاضی",
            weekday = 2,
            startMinutes = 9 * 60,
            durationMinutes = 60,
        )
        val repository = FakePlannerRepository(initialSessions = listOf(existing))
        val viewModel = PlannerViewModel(repository)
        val stateJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()
        var result: PlannerActionResult? = null

        viewModel.saveSession(
            existing.copy(
                id = "session-2",
                title = "مطالعه دوم",
                startMinutes = 9 * 60 + 15,
                durationMinutes = 45,
            ),
        ) { result = it }
        advanceUntilIdle()

        assertTrue(result is PlannerActionResult.Invalid)
        assertTrue(repository.savedSessions.isEmpty())
        stateJob.cancel()
    }

    @Test
    fun saveSession_rejectsOverlapBetweenDatedAndLegacyOccurrences() = runTest(mainDispatcher) {
        val datedTuesdayWithStaleWeekday = StudySession(
            id = "dated-session",
            title = "جلسه تاریخ‌دار",
            subject = "ریاضی",
            weekday = 1,
            startMinutes = 9 * 60,
            durationMinutes = 60,
            scheduledDate = "2026-11-24",
        )
        val repository = FakePlannerRepository(initialSessions = listOf(datedTuesdayWithStaleWeekday))
        val viewModel = PlannerViewModel(repository)
        val legacyTuesday = StudySession(
            id = "legacy-session",
            title = "جلسه قدیمی",
            subject = "علوم",
            weekday = 2,
            startMinutes = 9 * 60 + 30,
            durationMinutes = 45,
        )
        var result: PlannerActionResult? = null

        viewModel.saveSession(legacyTuesday) { result = it }
        advanceUntilIdle()

        assertTrue(result is PlannerActionResult.Invalid)
        assertTrue(repository.savedSessions.isEmpty())
    }

    @Test
    fun saveTask_rejectsReminderWithoutDueDateOrInvalidLeadDays() = runTest(mainDispatcher) {
        val repository = FakePlannerRepository()
        val viewModel = PlannerViewModel(repository)
        var result: PlannerActionResult? = null

        viewModel.saveTask(
            StudyTask(id = "no-date", title = "تمرین", subject = "ریاضی", reminderDaysBefore = 1),
        ) { result = it }
        advanceUntilIdle()
        assertTrue(result is PlannerActionResult.Invalid)
        assertTrue(repository.savedTasks.isEmpty())

        result = null
        viewModel.saveTask(
            StudyTask(
                id = "bad-reminder",
                title = "تمرین",
                subject = "ریاضی",
                dueDate = "2026-11-25",
                reminderDaysBefore = 0,
            ),
        ) { result = it }
        advanceUntilIdle()
        assertTrue(result is PlannerActionResult.Invalid)
        assertTrue(repository.savedTasks.isEmpty())
    }

    @Test
    fun saveTask_updatesExistingTaskAndPreservesCompletionAndDueDate() = runTest(mainDispatcher) {
        val existing = StudyTask(
            id = "task-edit",
            title = "عنوان قبلی",
            subject = "ریاضی",
            done = true,
            dueDate = "2026-11-24",
        )
        val repository = FakePlannerRepository()
        repository.tasks.value = listOf(existing)
        val viewModel = PlannerViewModel(repository)
        var result: PlannerActionResult? = null

        viewModel.saveTask(
            existing.copy(title = "عنوان جدید", subject = "علوم", dueDate = "2026-11-26"),
        ) { result = it }
        advanceUntilIdle()

        assertEquals(PlannerActionResult.Success, result)
        assertEquals(1, repository.tasks.value.size)
        assertEquals("عنوان جدید", repository.tasks.value.single().title)
        assertEquals("علوم", repository.tasks.value.single().subject)
        assertTrue(repository.tasks.value.single().done)
        assertEquals("2026-11-26", repository.tasks.value.single().dueDate)
        assertEquals(1, repository.savedTasks.size)
    }

    @Test
    fun saveTask_rejectsMalformedDueDateWithoutCallingRepository() = runTest(mainDispatcher) {
        val repository = FakePlannerRepository()
        val viewModel = PlannerViewModel(repository)
        var result: PlannerActionResult? = null

        viewModel.saveTask(
            StudyTask("task-bad-date", "تمرین", "ریاضی", dueDate = "24-11-2026"),
        ) { result = it }
        advanceUntilIdle()

        assertTrue(result is PlannerActionResult.Invalid)
        assertTrue(repository.savedTasks.isEmpty())
        assertTrue(repository.tasks.value.isEmpty())
    }

    @Test
    fun saveSession_updatesExistingSessionWithoutChangingIdentityOrCompletion() = runTest(mainDispatcher) {
        val existing = StudySession(
            id = "session-edit",
            title = "عنوان قبلی",
            subject = "ریاضی",
            weekday = 2,
            startMinutes = 9 * 60,
            durationMinutes = 60,
            completed = true,
        )
        val repository = FakePlannerRepository(initialSessions = listOf(existing))
        val viewModel = PlannerViewModel(repository)
        var result: PlannerActionResult? = null

        viewModel.saveSession(
            existing.copy(title = "عنوان جدید", subject = "علوم", startMinutes = 11 * 60),
        ) { result = it }
        advanceUntilIdle()

        assertEquals(PlannerActionResult.Success, result)
        assertEquals(1, repository.savedSessions.size)
        assertEquals(1, repository.sessionsSnapshot().size)
        val saved = repository.sessionsSnapshot().single()
        assertEquals("session-edit", saved.id)
        assertEquals("عنوان جدید", saved.title)
        assertEquals("علوم", saved.subject)
        assertTrue(saved.completed)
    }

    @Test
    fun editingSessionIntoAnotherSessionsTimeRangeIsRejectedWithoutMutation() = runTest(mainDispatcher) {
        val original = StudySession(
            id = "session-edit-source",
            title = "جلسه قابل ویرایش",
            subject = "ریاضی",
            weekday = 2,
            startMinutes = 9 * 60,
            durationMinutes = 45,
        )
        val conflicting = StudySession(
            id = "session-conflict",
            title = "جلسه مقصد",
            subject = "علوم",
            weekday = 2,
            startMinutes = 11 * 60,
            durationMinutes = 60,
        )
        val repository = FakePlannerRepository(initialSessions = listOf(original, conflicting))
        val viewModel = PlannerViewModel(repository)
        var result: PlannerActionResult? = null

        viewModel.saveSession(original.copy(startMinutes = 11 * 60 + 15)) { result = it }
        advanceUntilIdle()

        assertTrue(result is PlannerActionResult.Invalid)
        assertTrue(repository.savedSessions.isEmpty())
        assertEquals(listOf(original, conflicting), repository.sessionsSnapshot())
    }

    @Test
    fun toggleSessionChangesOnlyCompletionAndPreservesSessionIdentityAndSchedule() = runTest(mainDispatcher) {
        val original = StudySession(
            id = "session-toggle",
            title = "مرور فیزیک",
            subject = "فیزیک",
            weekday = 2,
            startMinutes = 16 * 60,
            durationMinutes = 55,
            completed = false,
            scheduledDate = "2026-11-24",
        )
        val repository = FakePlannerRepository(initialSessions = listOf(original))
        val viewModel = PlannerViewModel(repository)
        var result: PlannerActionResult? = null

        viewModel.toggleSession(original) { result = it }
        advanceUntilIdle()

        assertEquals(PlannerActionResult.Success, result)
        assertEquals(1, repository.sessionsSnapshot().size)
        assertEquals(original.copy(completed = true), repository.sessionsSnapshot().single())
    }

    @Test
    fun deleteSessionRemovesOnlyTheRequestedSession() = runTest(mainDispatcher) {
        val first = StudySession(
            id = "session-delete",
            title = "حذف‌شدنی",
            subject = "ریاضی",
            weekday = 2,
            startMinutes = 9 * 60,
            durationMinutes = 45,
        )
        val retained = first.copy(id = "session-retained", title = "باقی‌مانده")
        val repository = FakePlannerRepository(initialSessions = listOf(first, retained))
        val viewModel = PlannerViewModel(repository)
        var result: PlannerActionResult? = null

        viewModel.deleteSession(first.id) { result = it }
        advanceUntilIdle()

        assertEquals(PlannerActionResult.Success, result)
        assertEquals(listOf(retained), repository.sessionsSnapshot())
    }

    @Test
    fun deleteSessionWaitsForInFlightSaveAndRunsAfterTheMutationLockIsReleased() = runTest(mainDispatcher) {
        val repository = FakePlannerRepository()
        val viewModel = PlannerViewModel(repository)
        val saveEnteredRepository = CompletableDeferred<Unit>()
        val releaseSave = CompletableDeferred<Unit>()
        repository.beforeUpsertSession = {
            saveEnteredRepository.complete(Unit)
            releaseSave.await()
        }
        val session = StudySession(
            id = "session-serialized-delete",
            title = "جلسه برای حذف",
            subject = "ریاضی",
            weekday = 2,
            startMinutes = 16 * 60,
            durationMinutes = 55,
        )
        val results = mutableListOf<PlannerActionResult>()

        viewModel.saveSession(session) { results += it }
        runCurrent()
        saveEnteredRepository.await()

        viewModel.deleteSession(session.id) { results += it }
        runCurrent()
        assertTrue(repository.deletedSessionIds.isEmpty())

        releaseSave.complete(Unit)
        advanceUntilIdle()

        assertEquals(listOf(session.id), repository.deletedSessionIds)
        assertTrue(repository.sessionsSnapshot().isEmpty())
        assertEquals(2, results.count { it == PlannerActionResult.Success })
    }

    private class FakePlannerRepository(
        initialSessions: List<StudySession> = emptyList(),
        initialTimer: com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTimerSnapshot =
            com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTimerSnapshot(),
    ) : PlannerRepository {
        val tasks = MutableStateFlow<List<StudyTask>>(emptyList())
        private val sessionFlow = MutableStateFlow(initialSessions)
        private val timerFlow = MutableStateFlow(initialTimer)
        val savedTasks = mutableListOf<StudyTask>()
        val savedSessions = mutableListOf<StudySession>()
        val deletedSessionIds = mutableListOf<String>()
        var beforeUpsertSession: suspend () -> Unit = {}
        fun sessionsSnapshot(): List<StudySession> = sessionFlow.value
        fun studyRecordsSnapshot() = studyRecords.value
        fun timerSnapshot() = timerFlow.value

        override fun observeTasks(): Flow<List<StudyTask>> = tasks.asStateFlow()
        override fun observeStudySessions(): Flow<List<StudySession>> = sessionFlow.asStateFlow()
        private val studyRecords = MutableStateFlow<List<com.mzarmehi1390.darsyar.features.planner.domain.models.StudyRecord>>(emptyList())

        override fun observeStudyRecords(): Flow<List<com.mzarmehi1390.darsyar.features.planner.domain.models.StudyRecord>> =
            studyRecords.asStateFlow()

        override suspend fun insertStudyRecord(
            record: com.mzarmehi1390.darsyar.features.planner.domain.models.StudyRecord,
        ) {
            studyRecords.value = studyRecords.value.filterNot { it.id == record.id } + record
        }

        override fun observeStudyTimer(): Flow<com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTimerSnapshot> =
            timerFlow.asStateFlow()

        override suspend fun saveStudyTimer(
            snapshot: com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTimerSnapshot,
        ) {
            timerFlow.value = snapshot
        }

        override suspend fun clearStudyTimer() {
            timerFlow.value = com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTimerSnapshot()
        }

        override suspend fun upsertTask(task: StudyTask) {
            savedTasks += task
            tasks.value = tasks.value.filterNot { it.id == task.id } + task
        }

        override suspend fun deleteTask(id: String) {
            tasks.value = tasks.value.filterNot { it.id == id }
        }

        override suspend fun upsertStudySession(session: StudySession) {
            beforeUpsertSession()
            savedSessions += session
            sessionFlow.value = sessionFlow.value.filterNot { it.id == session.id } + session
        }

        override suspend fun deleteStudySession(id: String) {
            deletedSessionIds += id
            sessionFlow.value = sessionFlow.value.filterNot { it.id == id }
        }

        override suspend fun copyDayPlan(plan: PlannerDayCopyPlan): PlannerDayCopyResult {
            if (sessionFlow.value.any { it.scheduledDate == plan.targetDate.toString() }) {
                return PlannerDayCopyResult.TargetDateNotEmpty
            }
            sessionFlow.value = sessionFlow.value + plan.copiedSessions
            return PlannerDayCopyResult.Copied(plan.copiedSessions.size)
        }

        override suspend fun copyWeekPlan(plan: PlannerWeekCopyPlan): PlannerWeekCopyResult {
            tasks.value = tasks.value + plan.copiedTasks
            sessionFlow.value = sessionFlow.value + plan.copiedSessions
            return PlannerWeekCopyResult.Copied(plan.copiedSessions.size, plan.copiedTasks.size)
        }
    }
}
