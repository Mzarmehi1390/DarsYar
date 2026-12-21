package com.mzarmehi1390.darsyar.search

import com.mzarmehi1390.darsyar.core.common.JalaliDate
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.common.models.Flashcard
import com.mzarmehi1390.darsyar.core.common.models.FlashcardDeck
import com.mzarmehi1390.darsyar.features.exams.domain.ExamHistoryDateTime
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamResult
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamSheet
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudySession
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTask
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GlobalSearchEngineTest {
    private val tasks = listOf(
        StudyTask("task-math", "تمرین انتگرال", "ریاضی", dueDate = "2026-11-25"),
        StudyTask("task-bio", "مرور فصل", "زیست", done = true),
    )
    private val sessions = listOf(
        StudySession(
            id = "session-physics",
            title = "حل تست فیزیک",
            subject = "فیزیک",
            weekday = 2,
            startMinutes = 16 * 60,
            durationMinutes = 45,
            scheduledDate = "2026-11-24",
        ),
        StudySession(
            id = "session-legacy",
            title = "مرور هفتگی",
            subject = "عمومی",
            weekday = 6,
            startMinutes = 9 * 60,
            durationMinutes = 60,
        ),
    )
    private val examSheets = listOf(
        ExamSheet(
            id = "sheet-1",
            name = "آزمون جامع ریاضی",
            questionCount = 20,
            scheduledDate = "2026-11-28",
        ),
        ExamSheet(
            id = "sheet-2",
            name = "آزمون بدون تاریخ",
            isCompleted = true,
        ),
    )
    private val examResults = listOf(
        ExamResult(
            id = "result-1",
            examId = "sheet-2",
            examName = "آزمون پایان یافته",
            completedAt = "2026-11-24T12:00:00Z",
            questionCount = 20,
            correct = 15,
            wrong = 2,
            unanswered = 3,
            keyedQuestions = 20,
            percentage = 75.0,
        ),
    )

    private val flashcardDecks = listOf(
        FlashcardDeck("deck-math", "ریاضی", reviewDate = "2026-11-26"),
        FlashcardDeck("deck-chem", "شیمی"),
    )
    private val flashcards = listOf(
        Flashcard("card-1", "deck-math", "قضیه فیثاغورس", "a²+b²=c²"),
        Flashcard("card-2", "deck-math", "مشتق", "نرخ تغییر", known = true),
    )

    private fun search(query: String, filter: SearchFilter = SearchFilter.All) =
        GlobalSearchEngine.search(
            query = query,
            filter = filter,
            tasks = tasks,
            sessions = sessions,
            examSheets = examSheets,
            examResults = examResults,
            flashcardDecks = flashcardDecks,
            flashcards = flashcards,
        )

    @Test
    fun matchesTitlesSubjectsExamNamesAndPersianOrIsoDates() {
        assertEquals(listOf("task-math"), search("انتگرال").tasks.map(StudyTask::id))
        assertEquals(
            listOf("session-physics"),
            search("فيزيك").sessions.map(StudySession::id),
        )
        assertEquals(listOf("sheet-1"), search("جامع").examSheets.map(ExamSheet::id))
        assertEquals(
            listOf("result-1"),
            search("پایان یافته").examResults.map(ExamResult::id),
        )
        assertEquals(listOf("task-math"), search("2026-11-25").tasks.map(StudyTask::id))
        assertEquals(listOf("task-math"), search("2026/11/25").tasks.map(StudyTask::id))

        val jalaliDate = PersianDigits.toPersianDigits(
            JalaliDate.fromGregorian(LocalDate.parse("2026-11-25")).toDisplayString(),
        )
        assertEquals(listOf("task-math"), search(jalaliDate).tasks.map(StudyTask::id))

        val resultDate = ExamHistoryDateTime.parseInstant("2026-11-24T12:00:00Z")
            ?.atZone(ZoneId.systemDefault())
            ?.toLocalDate()
            .toString()
        assertEquals(listOf("result-1"), search(resultDate).examResults.map(ExamResult::id))
        assertEquals(
            listOf("session-physics"),
            search("2026-11-24").sessions.map(StudySession::id),
        )
        assertEquals(
            listOf("session-legacy"),
            search("شنبه").sessions.map(StudySession::id),
        )
    }

    @Test
    fun filtersReturnOnlyTheSelectedCollection() {
        val all = search("آزمون")
        assertEquals(listOf("sheet-1", "sheet-2"), all.examSheets.map(ExamSheet::id))
        assertEquals(listOf("result-1"), all.examResults.map(ExamResult::id))
        assertTrue(all.tasks.isEmpty())

        val sheetsOnly = search("آزمون", SearchFilter.ExamSheets)
        assertEquals(listOf("sheet-1", "sheet-2"), sheetsOnly.examSheets.map(ExamSheet::id))
        assertTrue(sheetsOnly.examResults.isEmpty())
        assertTrue(sheetsOnly.tasks.isEmpty())

        val resultsOnly = search("آزمون", SearchFilter.ExamResults)
        assertEquals(listOf("result-1"), resultsOnly.examResults.map(ExamResult::id))
        assertTrue(resultsOnly.examSheets.isEmpty())

        assertTrue(search("آزمون", SearchFilter.Tasks).tasks.isEmpty())
    }

    @Test
    fun blankQueryReturnsEmptyAndEveryTokenMustMatch() {
        assertTrue(search("").totalCount == 0)
        assertTrue(search("   ").totalCount == 0)

        assertEquals(listOf("task-bio"), search("مرور زیست").tasks.map(StudyTask::id))
        assertTrue(search("مرور ریاضی").totalCount == 0)
        assertEquals(listOf("task-math"), search("ریاضی 2026-11-25").tasks.map(StudyTask::id))
        assertEquals(
            listOf("session-legacy"),
            search("مرور هفتگي").sessions.map(StudySession::id),
        )
    }

    @Test
    fun malformedDatesAndCharactersStaySafe() {
        val malformed = listOf(
            StudyTask("task-bad", "کار bad", "عمومی", dueDate = "not-a-date"),
        )
        val resultsWithBadDate = listOf(
            ExamResult(
                id = "result-bad",
                examId = null,
                examName = "نتیجه بدون تاریخ",
                completedAt = "bad-instant",
                questionCount = 1,
                correct = 0,
                wrong = 0,
                unanswered = 1,
                keyedQuestions = 0,
                percentage = null,
            ),
        )

        val found = GlobalSearchEngine.search(
            query = "bad",
            filter = SearchFilter.All,
            tasks = malformed,
            sessions = emptyList(),
            examSheets = emptyList(),
            examResults = resultsWithBadDate,
        )

        assertEquals(listOf("task-bad"), found.tasks.map(StudyTask::id))
        assertEquals(listOf("result-bad"), found.examResults.map(ExamResult::id))
    }

    @Test
    fun searchesFlashcardDecksAndCardsAndScopesTheFlashcardsFilter() {
        val bySubject = search("ریاضی")
        assertEquals(listOf("deck-math"), bySubject.flashcardDecks.map(FlashcardDeck::id))
        assertEquals(listOf("card-1", "card-2"), bySubject.flashcards.map(Flashcard::id))

        val byQuestion = search("فیثاغورس", SearchFilter.Flashcards)
        assertEquals(listOf("card-1"), byQuestion.flashcards.map(Flashcard::id))
        assertTrue(byQuestion.flashcardDecks.isEmpty())
        assertTrue(byQuestion.tasks.isEmpty())

        val byAnswer = search("نرخ تغییر", SearchFilter.Flashcards)
        assertEquals(listOf("card-2"), byAnswer.flashcards.map(Flashcard::id))

        val byReviewDate = search("2026-11-26")
        assertEquals(listOf("deck-math"), byReviewDate.flashcardDecks.map(FlashcardDeck::id))
        assertTrue(byReviewDate.flashcards.isEmpty())

        val byDeckName = search("شیمی", SearchFilter.Flashcards)
        assertEquals(listOf("deck-chem"), byDeckName.flashcardDecks.map(FlashcardDeck::id))
        assertTrue(byDeckName.flashcards.isEmpty())

        assertTrue(search("ریاضی", SearchFilter.Tasks).flashcards.isEmpty())
        assertTrue(search("فیثاغورس", SearchFilter.ExamSheets).flashcards.isEmpty())
    }
}
