package com.mzarmehi1390.darsyar.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.mzarmehi1390.darsyar.core.common.models.Flashcard
import com.mzarmehi1390.darsyar.core.common.models.FlashcardDeck
import com.mzarmehi1390.darsyar.core.database.DarsYarDatabase
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamResult
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamSheet
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudySession
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyRecord
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTask
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DarsYarBackupServiceTest {
    private lateinit var database: DarsYarDatabase
    private lateinit var repository: DarsYarRepository
    private lateinit var backupService: DarsYarBackupService

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context,
            DarsYarDatabase::class.java,
        ).allowMainThreadQueries().build()
        repository = DarsYarRepository(database, context)
        backupService = DarsYarBackupService(repository)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun exportValidateAndRestore_roundTripsEveryCollection() = runBlocking {
        val task = StudyTask("task-1", "مرور هندسه", "ریاضی", true, "2026-11-26")
        val session = StudySession("session-1", "تمرین فیزیک", "فیزیک", 3, 720, 50, true, "2026-11-25")
        repository.insertStudyRecord(StudyRecord("focus-1", "ریاضی", 1795600000000L, 1795600900000L, 900, "2026-11-25", "session-1"))
        val exam = ExamSheet(
            id = "exam-1",
            name = "آزمون جامع",
            questionCount = 2,
            answers = mapOf(1 to 0, 2 to 1),
            answerKey = mapOf(1 to 0, 2 to 2),
            marked = setOf(2),
        )
        repository.upsertTask(task)
        repository.upsertStudySession(session)
        repository.upsertExamSheet(exam)
        repository.completeExam(exam.id, "result-1", "2026-11-24T12:00:00Z")
        repository.setActiveExam(exam.id)
        val deck = FlashcardDeck("deck-1", "ریاضی", reviewDate = "2026-11-27")
        val card = Flashcard("card-1", deck.id, "پرسش", "پاسخ", known = true)
        repository.upsertFlashcardDeck(deck)
        repository.upsertFlashcard(card)
        val original = repository.createBackupSnapshot()

        val backup = backupService.exportBackup()
        assertEquals(
            DarsYarBackupSummary(
                taskCount = 1,
                studySessionCount = 1,
                studyRecordCount = 1,
                examCount = 1,
                resultCount = 1,
                flashcardDeckCount = 1,
                flashcardCount = 1,
            ),
            backupService.validateBackup(backup),
        )

        repository.upsertTask(task.copy(title = "مقدار تغییریافته"))
        repository.upsertStudySession(session.copy(title = "جلسهٔ تغییریافته"))
        repository.upsertExamSheet(exam.copy(name = "آزمون تغییریافته"))
        repository.upsertFlashcardDeck(deck.copy(subject = "تغییریافته"))
        repository.deleteFlashcard(card.id)

        backupService.restoreBackup(backup)

        assertEquals(original, repository.createBackupSnapshot())
    }

    @Test
    fun exportBackup_includesOnlySelectedCollectionsAndValidatesPartialFiles() = runBlocking {
        val task = StudyTask("task-1", "کار انتخاب‌شده", "ریاضی")
        val session = StudySession("session-secret", "جلسهٔ خصوصی", "علوم", 2, 600, 45)
        val record = StudyRecord("record-1", "ریاضی", 1000, 2000, 1, "2026-11-24")
        val exam = ExamSheet(id = "exam-secret", name = "آزمون خصوصی")
        val deck = FlashcardDeck("deck-secret", "فلش‌کارت خصوصی")
        repository.upsertTask(task)
        repository.upsertStudySession(session)
        repository.insertStudyRecord(record)
        repository.upsertExamSheet(exam)
        repository.upsertFlashcardDeck(deck)
        repository.upsertFlashcard(Flashcard("card-secret", deck.id, "پرسش خصوصی", "پاسخ خصوصی"))
        val selection = DarsYarRestoreSelection(
            tasks = true,
            studySessions = false,
            studyRecords = true,
            exams = false,
            flashcards = false,
        )

        val backup = backupService.exportBackup(selection)
        val summary = backupService.validateBackup(backup)

        assertEquals(selection, summary.includedCategories)
        assertEquals(1, summary.taskCount)
        assertEquals(0, summary.studySessionCount)
        assertEquals(1, summary.studyRecordCount)
        assertEquals(0, summary.examCount)
        assertEquals(0, summary.resultCount)
        assertEquals(0, summary.flashcardDeckCount)
        assertEquals(0, summary.flashcardCount)
        assertEquals(false, backup.contains("جلسهٔ خصوصی"))
        assertEquals(false, backup.contains("آزمون خصوصی"))
        assertEquals(false, backup.contains("پرسش خصوصی"))
    }

    @Test
    fun partialBackupCannotRestoreUnavailableCategoriesAndRestoresOnlySelectedData() = runBlocking {
        val oldTask = StudyTask("old-task", "کار فعلی", "ریاضی")
        val oldSession = StudySession("old-session", "جلسهٔ فعلی", "علوم", 2, 600, 45)
        val oldExam = ExamSheet(id = "old-exam", name = "آزمون فعلی")
        repository.upsertTask(oldTask)
        repository.upsertStudySession(oldSession)
        repository.upsertExamSheet(oldExam)
        repository.setActiveExam(oldExam.id)
        val before = repository.createBackupSnapshot()

        val replacementTask = StudyTask("new-task", "کار نسخه", "فیزیک")
        val included = DarsYarRestoreSelection(
            tasks = true,
            studySessions = false,
            studyRecords = false,
            exams = false,
            flashcards = false,
        )
        val partialBackup = DarsYarBackupCodec.encode(
            snapshot = DarsYarSnapshot(
                tasks = listOf(replacementTask),
                studySessions = emptyList(),
                exams = emptyList(),
                results = emptyList(),
                activeExamId = null,
            ),
            exportedAt = "2026-11-24T12:00:00Z",
            includedCategories = included,
        )

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { backupService.restoreBackup(partialBackup) }
        }
        assertEquals(before, repository.createBackupSnapshot())

        backupService.restoreBackup(partialBackup, selection = included)

        val restored = repository.createBackupSnapshot()
        assertEquals(listOf(replacementTask), restored.tasks)
        assertEquals(before.studySessions, restored.studySessions)
        assertEquals(before.exams, restored.exams)
        assertEquals(before.activeExamId, restored.activeExamId)
    }

    @Test
    fun restoreBackup_preservesEveryHistoricalResultWhenLegacyIdsCollide() = runBlocking {
        val snapshot = DarsYarSnapshot(
            tasks = emptyList(),
            studySessions = emptyList(),
            exams = listOf(ExamSheet(id = "exam-1", name = "آزمون")),
            results = listOf(
                ExamResult(
                    id = "duplicate-id",
                    examId = "exam-1",
                    examName = "نتیجهٔ اول",
                    completedAt = "2026-11-24T10:00:00Z",
                    questionCount = 2,
                    correct = 1,
                    wrong = 0,
                    unanswered = 1,
                    keyedQuestions = 1,
                    percentage = 100.0,
                ),
                ExamResult(
                    id = "duplicate-id",
                    examId = "exam-1",
                    examName = "نتیجهٔ دوم",
                    completedAt = "2026-11-24T11:00:00Z",
                    questionCount = 2,
                    correct = 0,
                    wrong = 1,
                    unanswered = 1,
                    keyedQuestions = 1,
                    percentage = 0.0,
                ),
                ExamResult(
                    id = "legacy-result-1",
                    examId = "exam-1",
                    examName = "شناسهٔ رزروشده",
                    completedAt = "2026-11-24T12:00:00Z",
                    questionCount = 1,
                    correct = 1,
                    wrong = 0,
                    unanswered = 0,
                    keyedQuestions = 1,
                    percentage = 100.0,
                ),
            ),
            activeExamId = "exam-1",
        )
        val backup = DarsYarBackupCodec.encode(snapshot, "2026-11-26T12:00:00Z")

        backupService.restoreBackup(backup)

        val restored = repository.createBackupSnapshot().results
        assertEquals(3, restored.size)
        assertEquals(3, restored.map { it.id }.toSet().size)
        assertEquals(
            setOf("نتیجهٔ اول", "نتیجهٔ دوم", "شناسهٔ رزروشده"),
            restored.map { it.examName }.toSet(),
        )
        assertEquals(1, restored.count { it.id == "duplicate-id" })
        assertEquals("شناسهٔ رزروشده", restored.single { it.id == "legacy-result-1" }.examName)
    }

    @Test
    fun restoreBackup_migratesLegacySessionsIntoSaturdayBasedCurrentWeek() = runBlocking {
        val snapshot = DarsYarSnapshot(
            tasks = emptyList(),
            studySessions = listOf(
                StudySession("legacy-sun", "یکشنبه", "عمومی", 0, 540, 45),
                StudySession("legacy-thu", "پنجشنبه", "عمومی", 4, 600, 50),
                StudySession("dated", "جلسهٔ تاریخ‌دار", "علوم", 3, 720, 40, scheduledDate = "2026-11-25"),
            ),
            exams = listOf(ExamSheet(id = "exam-1", name = "آزمون")),
            results = emptyList(),
            activeExamId = "exam-1",
        )
        val backup = DarsYarBackupCodec.encode(snapshot, "2026-11-26T12:00:00Z")

        backupService.restoreBackup(backup, java.time.LocalDate.of(2026, 11, 26))

        assertEquals(
            listOf(
                StudySession("dated", "جلسهٔ تاریخ‌دار", "علوم", 3, 720, 40, scheduledDate = "2026-11-25"),
                StudySession("legacy-sun", "یکشنبه", "عمومی", 0, 540, 45, scheduledDate = "2026-11-22"),
                StudySession("legacy-thu", "پنجشنبه", "عمومی", 4, 600, 50, scheduledDate = "2026-11-26"),
            ),
            repository.createBackupSnapshot().studySessions.sortedBy(StudySession::id),
        )
    }

    @Test
    fun restoreBackup_rejectsInvalidInputWithoutMutatingExistingData() = runBlocking {
        val task = StudyTask("task-preserved", "اطلاعات محفوظ", "ریاضی", true)
        val exam = ExamSheet(id = "exam-preserved", name = "آزمون محفوظ")
        repository.upsertTask(task)
        repository.upsertExamSheet(exam)
        repository.setActiveExam(exam.id)
        val before = repository.createBackupSnapshot()

        assertThrows(BackupFormatException::class.java) {
            runBlocking {
                backupService.restoreBackup(
                    """{"app":"DarsYar","schemaVersion":1,"tasks":[{"id":"broken"}]}""",
                )
            }
        }

        assertEquals(before, repository.createBackupSnapshot())
    }

    @Test
    fun validateBackup_rejectsInvalidInputBeforeAnyRestoreCanOccur() = runBlocking {
        val task = StudyTask("task-1", "کار محفوظ", "عمومی")
        repository.upsertTask(task)
        repository.upsertExamSheet(ExamSheet(id = "exam-1", name = "آزمون"))
        val before = repository.createBackupSnapshot()

        assertThrows(BackupFormatException::class.java) {
            backupService.validateBackup("""{"app":"DarsYar","schemaVersion":"1"}""")
        }

        assertEquals(before, repository.createBackupSnapshot())
    }

    @Test
    fun encryptedBackupRequiresCorrectPasswordAndValidationBeforeRestore() = runBlocking {
        val preservedTask = StudyTask("preserved-task", "اطلاعات فعلی", "ریاضی")
        val preservedExam = ExamSheet(id = "preserved-exam", name = "آزمون فعلی")
        repository.upsertTask(preservedTask)
        repository.upsertExamSheet(preservedExam)
        val before = repository.createBackupSnapshot()

        val replacementTask = StudyTask("replacement-task", "نسخهٔ پشتیبان", "علوم")
        val replacementExam = ExamSheet(id = "replacement-exam", name = "آزمون پشتیبان")
        val backupJson = DarsYarBackupCodec.encode(
            DarsYarSnapshot(
                tasks = listOf(replacementTask),
                studySessions = emptyList(),
                exams = listOf(replacementExam),
                results = emptyList(),
                activeExamId = replacementExam.id,
            ),
            "2026-11-26T12:00:00Z",
        )
        val password = "correct backup password"
        val encrypted = DarsYarBackupEncryption.encrypt(backupJson, password.toCharArray())

        assertThrows(BackupDecryptionException::class.java) {
            DarsYarBackupEncryption.decryptIfEncrypted(encrypted, "wrong backup password".toCharArray())
        }
        assertEquals(before, repository.createBackupSnapshot())

        val invalidEncrypted = DarsYarBackupEncryption.encrypt(
            """{"app":"DarsYar","schemaVersion":"1"}""",
            password.toCharArray(),
        )
        assertThrows(BackupFormatException::class.java) {
            backupService.validateBackup(
                DarsYarBackupEncryption.decryptIfEncrypted(invalidEncrypted, password.toCharArray()),
            )
        }
        assertEquals(before, repository.createBackupSnapshot())

        val decrypted = DarsYarBackupEncryption.decryptIfEncrypted(encrypted, password.toCharArray())
        assertEquals(1, backupService.validateBackup(decrypted).taskCount)
        assertEquals(before, repository.createBackupSnapshot())

        backupService.restoreBackup(decrypted)

        val restored = repository.createBackupSnapshot()
        assertEquals(listOf(replacementTask), restored.tasks)
        assertEquals(listOf(replacementExam), restored.exams)
        assertEquals(emptyList<ExamResult>(), restored.results)
    }

    @Test
    fun selectiveRestoreReplacesChosenCollectionsAndPreservesOthersAndAppState() = runBlocking {
        val oldTask = StudyTask("old-task", "کار فعلی", "ریاضی")
        val oldSession = StudySession(
            "old-session", "جلسهٔ فعلی", "علوم", 2, 600, 45, scheduledDate = "2026-11-25",
        )
        val oldRecord = StudyRecord(
            "old-record", "ریاضی", 1_795_600_000_000L, 1_795_600_600_000L, 600, "2026-11-25",
        )
        val oldExam = ExamSheet(id = "old-exam", name = "آزمون فعلی")
        val oldDeck = FlashcardDeck("old-deck", "فعلی")
        val oldCard = Flashcard("old-card", oldDeck.id, "پرسش فعلی", "پاسخ فعلی")
        repository.upsertTask(oldTask)
        repository.upsertStudySession(oldSession)
        repository.insertStudyRecord(oldRecord)
        repository.upsertExamSheet(oldExam)
        repository.completeExam(oldExam.id, "old-result", "2026-11-25T12:00:00Z")
        repository.setActiveExam(oldExam.id)
        repository.upsertFlashcardDeck(oldDeck)
        repository.upsertFlashcard(oldCard)
        val oldAppState = database.appStateDao().get()!!.copy(
            activeExamQuestionNumber = 4,
            activeExamRemainingSeconds = 90,
            activeExamIsPaused = false,
            studyTimerDurationSeconds = 1_800,
            studyTimerRemainingSeconds = 900,
            studyTimerSubject = "زبان",
            studyTimerIsPaused = false,
        )
        database.appStateDao().upsert(oldAppState)
        val before = repository.createBackupSnapshot()

        val newTask = StudyTask("new-task", "کار نسخه", "فیزیک")
        val newSession = StudySession(
            "new-session", "جلسهٔ نسخه", "فیزیک", 3, 720, 50, scheduledDate = "2026-11-27",
        )
        val newRecord = StudyRecord(
            "new-record", "فیزیک", 1_795_800_000_000L, 1_795_800_300_000L, 300, "2026-11-27",
        )
        val newExam = ExamSheet(id = "new-exam", name = "آزمون نسخه")
        val newDeck = FlashcardDeck("new-deck", "نسخه")
        val newCard = Flashcard("new-card", newDeck.id, "پرسش نسخه", "پاسخ نسخه")
        val backup = DarsYarBackupCodec.encode(
            DarsYarSnapshot(
                tasks = listOf(newTask),
                studySessions = listOf(newSession),
                studyRecords = listOf(newRecord),
                exams = listOf(newExam),
                results = emptyList(),
                activeExamId = newExam.id,
                flashcardDecks = listOf(newDeck),
                flashcards = listOf(newCard),
            ),
            "2026-11-27T12:00:00Z",
        )

        backupService.restoreBackup(
            backup,
            selection = DarsYarRestoreSelection(
                tasks = true,
                studySessions = true,
                studyRecords = true,
                exams = false,
                flashcards = true,
            ),
        )

        val restored = repository.createBackupSnapshot()
        assertEquals(listOf(newTask), restored.tasks)
        assertEquals(listOf(newSession), restored.studySessions)
        assertEquals(listOf(newRecord), restored.studyRecords)
        assertEquals(before.exams, restored.exams)
        assertEquals(before.results, restored.results)
        assertEquals(before.activeExamId, restored.activeExamId)
        assertEquals(listOf(newDeck), restored.flashcardDecks)
        assertEquals(listOf(newCard), restored.flashcards)
        assertEquals(oldAppState, database.appStateDao().get())
    }

    @Test
    fun selectiveExamRestoreReplacesExamDataAndResetsExamSessionButPreservesStudyTimer() = runBlocking {
        val oldTask = StudyTask("keep-task", "کار فعلی", "عمومی")
        val oldSession = StudySession(
            "keep-session", "جلسهٔ فعلی", "عمومی", 1, 540, 45, scheduledDate = "2026-11-25",
        )
        val oldRecord = StudyRecord(
            "keep-record", "عمومی", 1_795_600_000_000L, 1_795_600_100_000L, 100, "2026-11-25",
        )
        val oldExam = ExamSheet(id = "old-exam", name = "آزمون فعلی")
        val oldDeck = FlashcardDeck("keep-deck", "فعلی")
        val oldCard = Flashcard("keep-card", oldDeck.id, "پرسش", "پاسخ")
        repository.upsertTask(oldTask)
        repository.upsertStudySession(oldSession)
        repository.insertStudyRecord(oldRecord)
        repository.upsertExamSheet(oldExam)
        repository.completeExam(oldExam.id, "old-result", "2026-11-25T12:00:00Z")
        repository.setActiveExam(oldExam.id)
        repository.upsertFlashcardDeck(oldDeck)
        repository.upsertFlashcard(oldCard)
        val before = repository.createBackupSnapshot()
        val beforeAppState = database.appStateDao().get()!!.copy(
            activeExamQuestionNumber = 4,
            activeExamDeadlineEpochMillis = 1_800_000_000_000L,
            activeExamRemainingSeconds = 120,
            activeExamIsPaused = false,
            studyTimerDurationSeconds = 1_800,
            studyTimerRemainingSeconds = 700,
            studyTimerDeadlineEpochMillis = 1_800_000_100_000L,
            studyTimerStartedAtEpochMillis = 1_800_000_000_000L,
            studyTimerSubject = "تاریخ",
            studyTimerIsPaused = false,
        )
        database.appStateDao().upsert(beforeAppState)

        val newExam = ExamSheet(id = "new-exam", name = "آزمون نسخه")
        val newResult = ExamResult(
            id = "new-result",
            examId = newExam.id,
            examName = newExam.name,
            completedAt = "2026-11-27T12:00:00Z",
            questionCount = 1,
            correct = 1,
            wrong = 0,
            unanswered = 0,
            keyedQuestions = 1,
            percentage = 100.0,
        )
        val backup = DarsYarBackupCodec.encode(
            DarsYarSnapshot(
                tasks = emptyList(),
                studySessions = emptyList(),
                studyRecords = emptyList(),
                exams = listOf(newExam),
                results = listOf(newResult),
                activeExamId = newExam.id,
            ),
            "2026-11-27T12:00:00Z",
        )

        backupService.restoreBackup(
            backup,
            selection = DarsYarRestoreSelection(
                tasks = false,
                studySessions = false,
                studyRecords = false,
                exams = true,
                flashcards = false,
            ),
        )

        val restored = repository.createBackupSnapshot()
        val restoredAppState = database.appStateDao().get()!!
        assertEquals(before.tasks, restored.tasks)
        assertEquals(before.studySessions, restored.studySessions)
        assertEquals(before.studyRecords, restored.studyRecords)
        assertEquals(listOf(newExam), restored.exams)
        assertEquals(listOf(newResult), restored.results)
        assertEquals(before.flashcardDecks, restored.flashcardDecks)
        assertEquals(before.flashcards, restored.flashcards)
        assertEquals(newExam.id, restored.activeExamId)
        assertEquals(newExam.id, restoredAppState.activeExamId)
        assertEquals(1, restoredAppState.activeExamQuestionNumber)
        assertEquals(null, restoredAppState.activeExamDeadlineEpochMillis)
        assertEquals(0, restoredAppState.activeExamRemainingSeconds)
        assertEquals(true, restoredAppState.activeExamIsPaused)
        assertEquals(beforeAppState.studyTimerDurationSeconds, restoredAppState.studyTimerDurationSeconds)
        assertEquals(beforeAppState.studyTimerRemainingSeconds, restoredAppState.studyTimerRemainingSeconds)
        assertEquals(beforeAppState.studyTimerDeadlineEpochMillis, restoredAppState.studyTimerDeadlineEpochMillis)
        assertEquals(beforeAppState.studyTimerStartedAtEpochMillis, restoredAppState.studyTimerStartedAtEpochMillis)
        assertEquals(beforeAppState.studyTimerSubject, restoredAppState.studyTimerSubject)
        assertEquals(beforeAppState.studyTimerIsPaused, restoredAppState.studyTimerIsPaused)
    }

    @Test
    fun selectiveRestoreRollsBackEverySelectedCategoryWhenOneWriteFails() = runBlocking {
        val oldTask = StudyTask("old-task", "کار محفوظ", "ریاضی")
        val oldRecord = StudyRecord(
            "old-record", "ریاضی", 1_795_600_000_000L, 1_795_600_100_000L, 100, "2026-11-25",
        )
        repository.upsertTask(oldTask)
        repository.insertStudyRecord(oldRecord)
        val before = repository.createBackupSnapshot()
        val newExam = ExamSheet(id = "backup-exam", name = "آزمون")
        val backup = DarsYarBackupCodec.encode(
            DarsYarSnapshot(
                tasks = listOf(StudyTask("new-task", "کار تازه", "علوم")),
                studySessions = emptyList(),
                studyRecords = listOf(
                    StudyRecord(
                        "new-record", "علوم", 1_795_800_000_000L, 1_795_800_100_000L, 100, "2026-11-27",
                    ),
                ),
                exams = listOf(newExam),
                results = emptyList(),
                activeExamId = newExam.id,
            ),
            "2026-11-27T12:00:00Z",
        )
        database.openHelper.writableDatabase.execSQL(
            """CREATE TRIGGER fail_selective_restore_records BEFORE INSERT ON study_records
                BEGIN SELECT RAISE(ABORT, 'forced restore failure'); END""".trimIndent(),
        )

        assertThrows(RuntimeException::class.java) {
            runBlocking {
                backupService.restoreBackup(
                    backup,
                    selection = DarsYarRestoreSelection(
                        tasks = true,
                        studySessions = false,
                        studyRecords = true,
                        exams = false,
                        flashcards = false,
                    ),
                )
            }
        }

        val after = repository.createBackupSnapshot()
        assertEquals(before.tasks, after.tasks)
        assertEquals(before.studyRecords, after.studyRecords)
    }
}
