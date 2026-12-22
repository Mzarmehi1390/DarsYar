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
}
