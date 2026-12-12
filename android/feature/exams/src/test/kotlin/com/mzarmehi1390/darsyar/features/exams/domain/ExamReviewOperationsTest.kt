package com.mzarmehi1390.darsyar.features.exams.domain

import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamResult
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamSheet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Read-back of a finished attempt: what was chosen next to the recorded key. */
class ExamReviewOperationsTest {
    @Test
    fun finishedSheetKeepsEveryQuestionWithItsAnswerAndKey() {
        val sheet = ExamSheet(
            id = "exam-1",
            name = "آزمون ریاضی",
            questionCount = 4,
            answers = mapOf(1 to 2, 2 to 1),
            answerKey = mapOf(1 to 2, 2 to 0, 3 to 1),
        )

        val review = ExamReviewOperations.from(sheet)

        assertEquals("آزمون ریاضی", review.title)
        assertNull(review.completedAt)
        assertEquals(listOf(1, 2, 3, 4), review.questions.map { it.number })
        assertEquals(
            listOf(
                ExamReviewStatus.Correct,
                ExamReviewStatus.Wrong,
                ExamReviewStatus.Unanswered,
                ExamReviewStatus.AwaitingKey,
            ),
            review.questions.map { it.status },
        )
        assertEquals(2, review.questions[0].answer)
        assertEquals(2, review.questions[0].expected)
        assertEquals(1, review.questions[2].expected)
        assertNull(review.questions[3].expected)
        assertEquals(1, review.score.correct)
        assertEquals(1, review.score.wrong)
        assertEquals(2, review.score.unanswered)
        assertEquals(3, review.score.keyedQuestions)
        // One correct answer out of three keyed questions.
        assertEquals(100.0 / 3.0, review.score.percentage ?: -1.0, 0.001)
    }

    @Test
    fun historyResultIsReviewedFromItsOwnSnapshots() {
        val result = ExamResult(
            id = "result-1",
            examId = "exam-1",
            examName = "آزمون فیزیک",
            completedAt = "2026-11-23T12:00:00Z",
            questionCount = 3,
            correct = 2,
            wrong = 1,
            unanswered = 0,
            keyedQuestions = 3,
            percentage = 66.67,
            answers = mapOf(1 to 0, 2 to 3, 3 to 1),
            answerKey = mapOf(1 to 0, 2 to 3, 3 to 2),
        )

        val review = ExamReviewOperations.from(result)

        assertEquals("آزمون فیزیک", review.title)
        assertEquals("2026-11-23T12:00:00Z", review.completedAt)
        assertEquals(
            listOf(
                ExamReviewStatus.Correct,
                ExamReviewStatus.Correct,
                ExamReviewStatus.Wrong,
            ),
            review.questions.map { it.status },
        )
        assertEquals(2, review.score.correct)
        assertEquals(1, review.score.wrong)
        assertEquals(0, review.score.unanswered)
    }

    @Test
    fun unkeyedAttemptHasNoPercentageButStillListsItsAnswers() {
        val sheet = ExamSheet(
            id = "exam-2",
            name = "آزمون بدون کلید",
            questionCount = 2,
            answers = mapOf(1 to 1, 2 to 2),
        )

        val review = ExamReviewOperations.from(sheet)

        assertNull(review.score.percentage)
        assertEquals(0, review.score.keyedQuestions)
        assertTrue(review.questions.all { it.status == ExamReviewStatus.AwaitingKey })
        assertEquals(0, review.score.unanswered)
        assertEquals(2, review.questions.count { it.answer != null })
    }

    @Test
    fun invalidStoredOptionsAreNotShownAsAnAnswer() {
        val sheet = ExamSheet(
            id = "exam-3",
            name = "آزمون نامعتبر",
            questionCount = 1,
            answers = mapOf(1 to 7),
            answerKey = mapOf(1 to 9),
        )

        val review = ExamReviewOperations.from(sheet)

        assertNull(review.questions.single().answer)
        assertNull(review.questions.single().expected)
        assertEquals(ExamReviewStatus.AwaitingKey, review.questions.single().status)
    }
}
