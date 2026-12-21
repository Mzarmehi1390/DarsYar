package com.mzarmehi1390.darsyar.data

import android.content.Context
import androidx.room.withTransaction
import com.mzarmehi1390.darsyar.core.database.DarsYarDatabase
import com.mzarmehi1390.darsyar.core.database.entity.AppStateEntity
import com.mzarmehi1390.darsyar.core.common.TaskReminder
import com.mzarmehi1390.darsyar.core.common.TaskTags
import com.mzarmehi1390.darsyar.core.common.models.Flashcard
import com.mzarmehi1390.darsyar.core.common.models.FlashcardDeck
import com.mzarmehi1390.darsyar.flashcards.domain.FlashcardRepository
import com.mzarmehi1390.darsyar.features.exams.domain.ExamRepository
import com.mzarmehi1390.darsyar.features.exams.domain.ExamResultOperations
import com.mzarmehi1390.darsyar.features.exams.domain.ExamSessionSnapshot
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamResult
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamSheet
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerRepository
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerWeekCopyPlan
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerDayCopyPlan
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerDayCopyResult
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerWeekCopyResult
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerCalendar
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerOperations
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyRecord
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudySession
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTask
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTimerSnapshot
import com.mzarmehi1390.darsyar.features.settings.reminder.StudyReminderScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

data class DarsYarSnapshot(
    val tasks: List<StudyTask>,
    val studySessions: List<StudySession>,
    val studyRecords: List<StudyRecord> = emptyList(),
    val exams: List<ExamSheet>,
    val results: List<ExamResult>,
    val activeExamId: String?,
    val flashcardDecks: List<FlashcardDeck> = emptyList(),
    val flashcards: List<Flashcard> = emptyList(),
)

data class DarsYarRestoreSelection(
    val tasks: Boolean = true,
    val studySessions: Boolean = true,
    val studyRecords: Boolean = true,
    val exams: Boolean = true,
    val flashcards: Boolean = true,
) {
    val hasSelectedCategory: Boolean
        get() = tasks || studySessions || studyRecords || exams || flashcards

    fun isSubsetOf(available: DarsYarRestoreSelection): Boolean =
        (!tasks || available.tasks) &&
            (!studySessions || available.studySessions) &&
            (!studyRecords || available.studyRecords) &&
            (!exams || available.exams) &&
            (!flashcards || available.flashcards)

    companion object {
        val ALL = DarsYarRestoreSelection()
    }
}

@Singleton
class DarsYarRepository @Inject constructor(
    private val database: DarsYarDatabase,
    @ApplicationContext private val context: Context,
) : PlannerRepository, ExamRepository, FlashcardRepository {
    override fun observeTasks(): Flow<List<StudyTask>> =
        database.studyTaskDao().observeAll().map { rows -> rows.map { it.toDomain() } }

    override fun observeStudySessions(): Flow<List<StudySession>> =
        database.studySessionDao().observeAll().map { rows -> rows.map { it.toDomain() } }

    override fun observeStudyRecords(): Flow<List<StudyRecord>> =
        database.studyRecordDao().observeAll().map { rows -> rows.map { it.toDomain() } }

    override suspend fun insertStudyRecord(record: StudyRecord) {
        require(record.id.isNotBlank())
        require(record.subject.isNotBlank() && record.subject.length <= 120)
        require(record.startedAtEpochMillis >= 0L)
        require(record.endedAtEpochMillis > record.startedAtEpochMillis)
        require(record.durationSeconds > 0)
        database.studyRecordDao().insert(record.toEntity())
    }

    override fun observeExamSheets(): Flow<List<ExamSheet>> =
        database.examSheetDao().observeAll().map { rows -> rows.map { it.toDomain() } }

    override fun observeExamResults(): Flow<List<ExamResult>> =
        database.examResultDao().observeAll().map { rows -> rows.map { it.toDomain() } }

    override fun observeActiveExamId(): Flow<String?> =
        database.appStateDao().observe().map { it?.activeExamId }

    override fun observeStudyTimer(): Flow<StudyTimerSnapshot> =
        database.appStateDao().observe().map { state ->
            if (state == null) StudyTimerSnapshot()
            else StudyTimerSnapshot(
                durationSeconds = state.studyTimerDurationSeconds,
                remainingSeconds = state.studyTimerRemainingSeconds,
                deadlineEpochMillis = state.studyTimerDeadlineEpochMillis,
                startedAtEpochMillis = state.studyTimerStartedAtEpochMillis,
                subject = state.studyTimerSubject,
                isPaused = state.studyTimerIsPaused,
            )
        }

    override suspend fun saveStudyTimer(snapshot: StudyTimerSnapshot) {
        require(snapshot.durationSeconds in 60..28_800)
        require(snapshot.remainingSeconds in 0..snapshot.durationSeconds)
        require(snapshot.subject.length <= 120)
        database.withTransaction {
            val current = database.appStateDao().get()
            database.appStateDao().upsert(
                (current ?: AppStateEntity(
                    activeExamId = null,
                    updatedAtEpochMillis = System.currentTimeMillis(),
                )).copy(
                    studyTimerDurationSeconds = snapshot.durationSeconds,
                    studyTimerRemainingSeconds = snapshot.remainingSeconds,
                    studyTimerDeadlineEpochMillis = snapshot.deadlineEpochMillis,
                    studyTimerStartedAtEpochMillis = snapshot.startedAtEpochMillis,
                    studyTimerSubject = snapshot.subject.trim(),
                    studyTimerIsPaused = snapshot.isPaused,
                    updatedAtEpochMillis = System.currentTimeMillis(),
                ),
            )
        }
    }

    override suspend fun clearStudyTimer() {
        saveStudyTimer(StudyTimerSnapshot())
    }

    /**
     * Read every portable record under one Room transaction so an exported
     * backup cannot mix rows from different points in concurrent edits.
     */
    suspend fun createBackupSnapshot(): DarsYarSnapshot = database.withTransaction {
        DarsYarSnapshot(
            tasks = database.studyTaskDao().observeAll().first().map { it.toDomain() },
            studySessions = database.studySessionDao().observeAll().first().map { it.toDomain() },
            studyRecords = database.studyRecordDao().observeAll().first().map { it.toDomain() },
            exams = database.examSheetDao().observeAll().first().map { it.toDomain() },
            results = database.examResultDao().getAll().map { it.toDomain() },
            activeExamId = database.appStateDao().get()?.activeExamId,
            flashcardDecks = database.flashcardDao().observeDecks().first().map { it.toDomain() },
            flashcards = database.flashcardDao().observeCards().first().map { it.toDomain() },
        )
    }

    override fun observeFlashcardDecks(): Flow<List<FlashcardDeck>> =
        database.flashcardDao().observeDecks().map { rows -> rows.map { it.toDomain() } }

    override fun observeFlashcards(): Flow<List<Flashcard>> =
        database.flashcardDao().observeCards().map { rows -> rows.map { it.toDomain() } }

    override suspend fun upsertFlashcardDeck(deck: FlashcardDeck) {
        require(deck.id.isNotBlank()) { "شناسهٔ دسته معتبر نیست" }
        require(deck.subject.isNotBlank()) { "نام درس دسته نمی‌تواند خالی باشد" }
        val dao = database.flashcardDao()
        val entity = deck.toEntity()
        if (dao.findDeckById(deck.id) == null) dao.insertDeck(entity) else dao.updateDeck(entity)
    }

    override suspend fun upsertFlashcard(card: Flashcard) {
        require(card.id.isNotBlank()) { "شناسهٔ کارت معتبر نیست" }
        require(card.deckId.isNotBlank()) { "شناسهٔ دستهٔ کارت معتبر نیست" }
        require(card.question.isNotBlank()) { "متن پرسش نمی‌تواند خالی باشد" }
        require(card.answer.isNotBlank()) { "متن پاسخ نمی‌تواند خالی باشد" }
        val dao = database.flashcardDao()
        require(dao.findDeckById(card.deckId) != null) { "دستهٔ کارت پیدا نشد" }
        val entity = card.toEntity()
        if (dao.findCardById(card.id) == null) dao.insertCard(entity) else dao.updateCard(entity)
    }

    override suspend fun insertFlashcards(cards: List<Flashcard>) {
        require(cards.isNotEmpty()) { "برای افزودن گروهی، دست‌کم یک کارت لازم است" }
        val deckId = cards.first().deckId
        require(deckId.isNotBlank()) { "شناسهٔ دستهٔ کارت معتبر نیست" }
        require(cards.all { card ->
            card.id.isNotBlank() && card.deckId == deckId &&
                card.question.isNotBlank() && card.answer.isNotBlank()
        }) { "کارت‌های گروهی معتبر نیستند" }
        require(cards.map(Flashcard::id).distinct().size == cards.size) {
            "شناسهٔ کارت‌های گروهی باید یکتا باشد"
        }

        database.withTransaction {
            val dao = database.flashcardDao()
            require(dao.findDeckById(deckId) != null) { "دستهٔ کارت پیدا نشد" }
            dao.insertCards(cards.map { it.toEntity() })
        }
    }

    override suspend fun deleteFlashcardDeck(deckId: String) {
        if (deckId.isBlank()) return
        database.withTransaction {
            val dao = database.flashcardDao()
            dao.deleteCardsByDeckId(deckId)
            dao.deleteDeckById(deckId)
        }
    }

    override suspend fun deleteFlashcard(cardId: String) {
        if (cardId.isBlank()) return
        database.flashcardDao().deleteCardById(cardId)
    }

    override fun observeExamSession(): Flow<ExamSessionSnapshot?> =
        database.appStateDao().observe().map { state ->
            val id = state?.activeExamId ?: return@map null
            ExamSessionSnapshot(
                examId = id,
                currentQuestionNumber = state.activeExamQuestionNumber,
                deadlineEpochMillis = state.activeExamDeadlineEpochMillis,
                remainingSeconds = state.activeExamRemainingSeconds,
                // The deadline is authoritative for timer state. Older native
                // installs may contain the pre-fix flag/deadline mismatch.
                isPaused = state.activeExamDeadlineEpochMillis == null,
            )
        }

    override suspend fun upsertTask(task: StudyTask) {
        require(TaskReminder.isValidMinuteOfDay(task.reminderMinuteOfDay))
        var previousReminderDaysBefore: Int? = null
        var hadExistingTask = false
        database.withTransaction {
            val dao = database.studyTaskDao()
            val entity = task.copy(tags = TaskTags.sanitize(task.tags)).toEntity()
            val existing = dao.findById(task.id)
            hadExistingTask = existing != null
            previousReminderDaysBefore = existing?.reminderDaysBefore
            // REPLACE deletes and reinserts a row, changing its rowid and therefore
            // its Flutter-compatible position. Update existing rows in place.
            if (existing == null) dao.insert(entity) else dao.update(entity)
        }
        val reminderDaysBefore = task.reminderDaysBefore
        if (reminderDaysBefore != null) {
            StudyReminderScheduler.scheduleTaskReminder(context, task)
        } else if (hadExistingTask && previousReminderDaysBefore != null) {
            StudyReminderScheduler.cancelTaskReminder(context, task.id)
        }
    }

    override suspend fun deleteTask(id: String) {
        database.studyTaskDao().deleteById(id)
        StudyReminderScheduler.cancelTaskReminder(context, id)
    }

    override suspend fun upsertStudySession(session: StudySession) {
        database.studySessionDao().upsertAll(listOf(session.toEntity()))
    }

    override suspend fun deleteStudySession(id: String) {
        database.studySessionDao().deleteById(id)
    }

    /** Atomically inserts a prepared week without overwriting target records. */
    override suspend fun copyWeekPlan(plan: PlannerWeekCopyPlan): PlannerWeekCopyResult {
        val result = database.withTransaction {
            val sourceStart = PlannerCalendar.startOfWeek(plan.sourceWeekStart)
            val targetStart = sourceStart.plusDays(7)
            if (plan.sourceWeekStart != sourceStart || plan.targetWeekStart != targetStart) {
                return@withTransaction PlannerWeekCopyResult.InvalidPlan
            }
            val targetEnd = targetStart.plusDays(7)
            val existingSessions = database.studySessionDao().observeAll().first().map { it.toDomain() }
            val existingTasks = database.studyTaskDao().observeAll().first().map { it.toDomain() }
            // Keep repository snapshot validation identical to the plan builder:
            // only explicitly dated sessions in the selected source week are eligible.
            val currentSourceSessions = existingSessions.filter { item ->
                PlannerCalendar.parseDateKey(item.scheduledDate)?.let {
                    PlannerCalendar.isInWeek(it, sourceStart)
                } == true
            }
            val currentSourceTasks = existingTasks.filter { item ->
                PlannerCalendar.parseDateKey(item.dueDate)?.let {
                    PlannerCalendar.isInWeek(it, sourceStart)
                } == true
            }
            if (currentSourceSessions != plan.sourceSessions || currentSourceTasks != plan.sourceTasks) {
                return@withTransaction PlannerWeekCopyResult.SourceChanged
            }
            if (plan.copiedSessions.size != plan.sourceSessions.size ||
                plan.copiedTasks.size != plan.sourceTasks.size
            ) return@withTransaction PlannerWeekCopyResult.InvalidPlan

            val sessionCopiesMatch = plan.sourceSessions.zip(plan.copiedSessions).all { (source, copy) ->
                val sourceDate = PlannerCalendar.parseDateKey(source.scheduledDate)
                    ?.takeIf { PlannerCalendar.isInWeek(it, sourceStart) }
                sourceDate != null && copy == source.copy(
                    id = copy.id,
                    weekday = PlannerCalendar.weekdayForDate(sourceDate.plusDays(7)),
                    completed = false,
                    scheduledDate = PlannerCalendar.dateKey(sourceDate.plusDays(7)),
                )
            }
            val taskCopiesMatch = plan.sourceTasks.zip(plan.copiedTasks).all { (source, copy) ->
                val sourceDate = PlannerCalendar.parseDateKey(source.dueDate)
                sourceDate != null && copy == source.copy(
                    id = copy.id,
                    done = false,
                    dueDate = PlannerCalendar.dateKey(sourceDate.plusDays(7)),
                )
            }
            if (!sessionCopiesMatch || !taskCopiesMatch) {
                return@withTransaction PlannerWeekCopyResult.InvalidPlan
            }

            val targetOccupied = existingSessions.any { item ->
                PlannerCalendar.parseDateKey(item.scheduledDate)?.let {
                    !it.isBefore(targetStart) && it.isBefore(targetEnd)
                } == true
            } || existingTasks.any { item ->
                PlannerCalendar.parseDateKey(item.dueDate)?.let {
                    !it.isBefore(targetStart) && it.isBefore(targetEnd)
                } == true
            }
            if (targetOccupied) return@withTransaction PlannerWeekCopyResult.TargetWeekNotEmpty

            val sessionIds = plan.copiedSessions.map { it.id }
            val taskIds = plan.copiedTasks.map { it.id }
            if (sessionIds.any(String::isBlank) || taskIds.any(String::isBlank) ||
                sessionIds.size != sessionIds.toSet().size || taskIds.size != taskIds.toSet().size ||
                sessionIds.any { database.studySessionDao().findById(it) != null } ||
                taskIds.any { database.studyTaskDao().findById(it) != null }
            ) return@withTransaction PlannerWeekCopyResult.IdCollision

            // A legacy weekday-only source row represents the occurrence being
            // materialized in the target week. Do not let that same recurring row
            // collide with its own dated copy; unrelated legacy rows remain protected.
            val copiedLegacySourceIds = plan.sourceSessions
                .asSequence()
                .filter { it.scheduledDate == null }
                .mapTo(hashSetOf(), StudySession::id)
            val overlapBaseline = existingSessions.filterNot { it.id in copiedLegacySourceIds }

            val accepted = mutableListOf<StudySession>()
            for (candidate in plan.copiedSessions) {
                val date = PlannerCalendar.parseDateKey(candidate.scheduledDate)
                    ?: return@withTransaction PlannerWeekCopyResult.SessionConflict
                if (date.isBefore(targetStart) || !date.isBefore(targetEnd) ||
                    PlannerOperations.hasOverlap(overlapBaseline + accepted, candidate)
                ) return@withTransaction PlannerWeekCopyResult.SessionConflict
                accepted += candidate
            }
            if (plan.copiedTasks.any { item ->
                    val date = PlannerCalendar.parseDateKey(item.dueDate)
                    date == null || date.isBefore(targetStart) || !date.isBefore(targetEnd)
                }
            ) return@withTransaction PlannerWeekCopyResult.InvalidPlan

            database.studySessionDao().upsertAll(plan.copiedSessions.map { it.toEntity() })
            database.studyTaskDao().upsertAll(plan.copiedTasks.map { it.toEntity() })
            PlannerWeekCopyResult.Copied(plan.copiedSessions.size, plan.copiedTasks.size)
        }
        if (result is PlannerWeekCopyResult.Copied) {
            plan.copiedTasks.forEach { task ->
                if (task.reminderDaysBefore != null) {
                    StudyReminderScheduler.scheduleTaskReminder(context, task)
                }
            }
        }
        return result
    }

    /** Atomically copies one dated day's sessions without replacing target records. */
    override suspend fun copyDayPlan(plan: PlannerDayCopyPlan): PlannerDayCopyResult =
        database.withTransaction {
            val currentSessions = database.studySessionDao().observeAll().first().map { it.toDomain() }
            val sourceDateKey = PlannerCalendar.dateKey(plan.sourceDate)
            val sourceWeekday = PlannerCalendar.weekdayForDate(plan.sourceDate)
            val currentSource = currentSessions.filter { current ->
                PlannerCalendar.sameOccurrence(
                    firstDateKey = current.scheduledDate,
                    firstWeekday = current.weekday,
                    secondDateKey = sourceDateKey,
                    secondWeekday = sourceWeekday,
                )
            }.sortedBy(StudySession::startMinutes)
            if (currentSource != plan.sourceSessions) {
                return@withTransaction PlannerDayCopyResult.SourceChanged
            }
            if (plan.sourceDate == plan.targetDate ||
                currentSource.isEmpty() ||
                plan.copiedSessions.size != currentSource.size
            ) return@withTransaction PlannerDayCopyResult.InvalidPlan

            val targetDateKey = PlannerCalendar.dateKey(plan.targetDate)
            val targetWeekday = PlannerCalendar.weekdayForDate(plan.targetDate)
            // Legacy weekday-only rows are recurring templates. When copying one
            // occurrence to another date with the same weekday, exclude the selected
            // source templates from target occupancy and overlap checks; otherwise
            // each template would incorrectly occupy every future matching weekday.
            val copiedLegacySourceIds = currentSource
                .asSequence()
                .filter { it.scheduledDate == null }
                .mapTo(hashSetOf(), StudySession::id)
            val existingOutsideSource = currentSessions.filterNot { it.id in copiedLegacySourceIds }
            if (existingOutsideSource.any { current ->
                    PlannerCalendar.sameOccurrence(
                        firstDateKey = current.scheduledDate,
                        firstWeekday = current.weekday,
                        secondDateKey = targetDateKey,
                        secondWeekday = targetWeekday,
                    )
                }
            ) return@withTransaction PlannerDayCopyResult.TargetDateNotEmpty

            val ids = plan.copiedSessions.map { it.id }
            if (ids.any(String::isBlank) || ids.size != ids.toSet().size ||
                ids.any { database.studySessionDao().findById(it) != null } ||
                plan.copiedSessions.any { copied ->
                    PlannerCalendar.parseDateKey(copied.scheduledDate) != plan.targetDate ||
                        copied.weekday != PlannerCalendar.weekdayForDate(plan.targetDate) ||
                        copied.completed
                }
            ) return@withTransaction PlannerDayCopyResult.IdCollision

            val copyContentMatchesSource = currentSource.zip(plan.copiedSessions).all { (source, copy) ->
                copy == source.copy(
                    id = copy.id,
                    weekday = targetWeekday,
                    completed = false,
                    scheduledDate = targetDateKey,
                )
            }
            if (!copyContentMatchesSource) {
                return@withTransaction PlannerDayCopyResult.InvalidPlan
            }

            val accepted = mutableListOf<StudySession>()
            for (candidate in plan.copiedSessions) {
                if (PlannerOperations.hasOverlap(existingOutsideSource + accepted, candidate)) {
                    return@withTransaction PlannerDayCopyResult.SessionConflict
                }
                accepted += candidate
            }
            database.studySessionDao().upsertAll(plan.copiedSessions.map { it.toEntity() })
            PlannerDayCopyResult.Copied(plan.copiedSessions.size)
        }

    /** Persist sheet edits and synchronize linked history atomically. */
    override suspend fun upsertExamSheet(sheet: ExamSheet) {
        database.withTransaction {
            val previous = database.examSheetDao().findById(sheet.id)?.toDomain()
            val existingResults = database.examResultDao().getAll().map { it.toDomain() }
            var synchronized = existingResults
            val legacyNameIsUnique = previous?.let {
                database.examSheetDao().countByName(it.name) == 1
            } ?: false

            if (previous != null && previous.name != sheet.name) {
                synchronized = ExamResultOperations.synchronizeName(
                    results = synchronized,
                    sheetId = sheet.id,
                    previousName = previous.name,
                    newName = sheet.name,
                    includeLegacyNameLinks = legacyNameIsUnique,
                )
            }
            if (previous != null && previous.answerKey != sheet.answerKey) {
                synchronized = ExamResultOperations.synchronizeAnswerKey(
                    results = synchronized,
                    sheet = sheet,
                    includeLegacyNameLinks = legacyNameIsUnique,
                )
            }
            database.examSheetDao().upsertAll(listOf(sheet.toEntity()))
            if (synchronized != existingResults) {
                database.examResultDao().upsertAll(synchronized.map { it.toEntity() })
            }
        }
    }

    override suspend fun completeExam(
        sheetId: String,
        resultId: String,
        completedAt: String,
    ): ExamResult? = database.withTransaction {
        val sheetEntity = database.examSheetDao().findById(sheetId)
            ?: return@withTransaction null
        require(database.examResultDao().findById(resultId) == null) {
            "Result ID already exists."
        }
        val sheet = sheetEntity.toDomain()
        val result = ExamResultOperations.create(sheet, resultId, completedAt)
        database.examSheetDao().upsertAll(listOf(sheet.copy(isCompleted = true).toEntity()))
        database.examResultDao().upsertAll(listOf(result.toEntity()))
        val appState = database.appStateDao().get()
        if (appState?.activeExamId == sheetId) {
            database.appStateDao().upsert(appState.clearExamSession())
        }
        result
    }

    override suspend fun updateExamResult(result: ExamResult): Boolean = database.withTransaction {
        if (database.examResultDao().findById(result.id) == null) return@withTransaction false
        database.examResultDao().upsertAll(listOf(result.toEntity()))
        true
    }

    override suspend fun deleteExamSheet(id: String): Boolean = database.withTransaction {
        val sheet = database.examSheetDao().findById(id) ?: return@withTransaction false
        if (database.examSheetDao().count() <= 1) return@withTransaction false
        database.examResultDao().deleteByExamId(sheet.id)
        if (database.examSheetDao().countByName(sheet.name) == 1) {
            database.examResultDao().deleteLegacyByName(sheet.name)
        }
        database.examSheetDao().deleteById(sheet.id)
        val appState = database.appStateDao().get()
        if (appState?.activeExamId == id) {
            database.appStateDao().upsert(appState.clearExamSession())
        }
        true
    }

    override suspend fun setActiveExam(id: String): Boolean = database.withTransaction {
        if (database.examSheetDao().findById(id) == null) return@withTransaction false
        val current = database.appStateDao().get()
        // Re-selecting the current exam is a resume/navigation action, not a new session.
        // Preserve its durable timer and question progress in that case.
        if (current?.activeExamId == id) return@withTransaction true

        database.appStateDao().upsert(
            (current ?: AppStateEntity(
                activeExamId = null,
                updatedAtEpochMillis = System.currentTimeMillis(),
            )).copy(
                activeExamId = id,
                activeExamQuestionNumber = 1,
                activeExamDeadlineEpochMillis = null,
                activeExamRemainingSeconds = 0,
                activeExamIsPaused = true,
                updatedAtEpochMillis = System.currentTimeMillis(),
            ),
        )
        true
    }

    override suspend fun saveExamSession(session: ExamSessionSnapshot): Boolean =
        database.withTransaction {
            val current = database.appStateDao().get() ?: return@withTransaction false
            if (current.activeExamId != session.examId) return@withTransaction false
            val sheet = database.examSheetDao().findById(session.examId)
                ?: return@withTransaction false
            if (session.currentQuestionNumber !in 1..sheet.questionCount) return@withTransaction false
            database.appStateDao().upsert(
                current.copy(
                    activeExamQuestionNumber = session.currentQuestionNumber,
                    activeExamDeadlineEpochMillis = session.deadlineEpochMillis,
                    activeExamRemainingSeconds = session.remainingSeconds,
                    activeExamIsPaused = session.isPaused,
                    updatedAtEpochMillis = System.currentTimeMillis(),
                ),
            )
            true
        }

    override suspend fun clearActiveExam(id: String?) = database.withTransaction {
        val current = database.appStateDao().get() ?: return@withTransaction
        if (id == null || current.activeExamId == id) {
            database.appStateDao().upsert(current.clearExamSession())
        }
    }

    suspend fun replaceAll(snapshot: DarsYarSnapshot) {
        restoreSelected(snapshot, DarsYarRestoreSelection.ALL)
    }

    suspend fun restoreSelected(
        snapshot: DarsYarSnapshot,
        selection: DarsYarRestoreSelection,
    ) {
        require(selection.hasSelectedCategory) { "Select at least one backup category to restore." }
        if (selection.exams) {
            require(snapshot.exams.isNotEmpty()) { "A backup must contain at least one exam sheet." }
        }
        val activeId = if (selection.exams) {
            snapshot.activeExamId
                ?.takeIf { requested -> snapshot.exams.any { it.id == requested } }
                ?: snapshot.exams.first().id
        } else {
            null
        }
        var previousTasks = emptyList<StudyTask>()

        database.withTransaction {
            if (selection.tasks) {
                previousTasks = database.studyTaskDao().observeAll().first().map { it.toDomain() }
                database.studyTaskDao().deleteAll()
                database.studyTaskDao().upsertAll(snapshot.tasks.map { it.toEntity() })
            }
            if (selection.studySessions) {
                database.studySessionDao().deleteAll()
                database.studySessionDao().upsertAll(snapshot.studySessions.map { it.toEntity() })
            }
            if (selection.studyRecords) {
                database.studyRecordDao().deleteAll()
                database.studyRecordDao().upsertAll(snapshot.studyRecords.map { it.toEntity() })
            }
            if (selection.exams) {
                database.examResultDao().deleteAll()
                database.examSheetDao().deleteAll()
                database.examSheetDao().upsertAll(snapshot.exams.map { it.toEntity() })
                database.examResultDao().upsertAll(snapshot.results.map { it.toEntity() })

                val current = database.appStateDao().get()
                val updatedAt = System.currentTimeMillis()
                val restoredState = if (selection == DarsYarRestoreSelection.ALL) {
                    AppStateEntity(
                        activeExamId = activeId,
                        activeExamIsPaused = true,
                        legacyImportCompleted = current?.legacyImportCompleted ?: false,
                        updatedAtEpochMillis = updatedAt,
                    )
                } else {
                    (current ?: AppStateEntity(activeExamId = activeId, updatedAtEpochMillis = updatedAt))
                        .copy(
                            activeExamId = activeId,
                            activeExamQuestionNumber = 1,
                            activeExamDeadlineEpochMillis = null,
                            activeExamRemainingSeconds = 0,
                            activeExamIsPaused = true,
                            updatedAtEpochMillis = updatedAt,
                        )
                }
                database.appStateDao().upsert(restoredState)
            }
            if (selection.flashcards) {
                database.flashcardDao().deleteAllCards()
                database.flashcardDao().deleteAllDecks()
                database.flashcardDao().upsertDecks(snapshot.flashcardDecks.map { it.toEntity() })
                database.flashcardDao().upsertCards(snapshot.flashcards.map { it.toEntity() })
            }
        }

        if (selection.tasks) {
            previousTasks.forEach { task ->
                if (task.reminderDaysBefore != null) {
                    StudyReminderScheduler.cancelTaskReminder(context, task.id)
                }
            }
            snapshot.tasks.forEach { task ->
                if (task.reminderDaysBefore != null) {
                    StudyReminderScheduler.scheduleTaskReminder(context, task)
                }
            }
        }
    }

    private fun AppStateEntity.clearExamSession(): AppStateEntity = copy(
        activeExamId = null,
        activeExamQuestionNumber = 1,
        activeExamDeadlineEpochMillis = null,
        activeExamRemainingSeconds = 0,
        activeExamIsPaused = false,
        updatedAtEpochMillis = System.currentTimeMillis(),
    )
}
