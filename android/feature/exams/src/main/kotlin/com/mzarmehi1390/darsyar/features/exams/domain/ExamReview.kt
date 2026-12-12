package com.mzarmehi1390.darsyar.features.exams.domain

import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamResult
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamSheet

/** How one question of a finished attempt was answered. */
enum class ExamReviewStatus {
    /** The chosen option matches the recorded key. */
    Correct,

    /** The chosen option differs from the recorded key. */
    Wrong,

    /** The question was left blank. */
    Unanswered,

    /** The question has no recorded key, so it cannot be scored. */
    AwaitingKey,
}

/** One numbered question with the answer the user chose and the recorded key. */
data class ExamReviewQuestion(
    val number: Int,
    val answer: Int?,
    val expected: Int?,
    val status: ExamReviewStatus,
)

/** A finished attempt read back question by question. */
data class ExamReview(
    val title: String,
    val completedAt: String?,
    val score: AnswerScore,
    val questions: List<ExamReviewQuestion>,
)

/**
 * Builds the read-back view of a finished attempt.
 *
 * A finished sheet keeps its answers, and every history row stores its own
 * answer and key snapshots, so both can be shown without new persistence.
 */
object ExamReviewOperations {
    fun from(sheet: ExamSheet): ExamReview = build(
        title = sheet.name,
        completedAt = null,
        questionCount = sheet.questionCount,
        answers = sheet.answers,
        answerKey = sheet.answerKey,
        negativeMarking = sheet.negativeMarking,
    )

    fun from(result: ExamResult): ExamReview = build(
        title = result.examName,
        completedAt = result.completedAt,
        questionCount = result.questionCount,
        answers = result.answers,
        answerKey = result.answerKey,
        negativeMarking = result.negativeMarking,
    )

    private fun build(
        title: String,
        completedAt: String?,
        questionCount: Int,
        answers: Map<Int, Int>,
        answerKey: Map<Int, Int>,
        negativeMarking: Boolean,
    ): ExamReview {
        val count = questionCount.coerceAtLeast(0)
        val questions = (1..count).map { number ->
            val answer = answers[number]?.takeIf { it in 0..3 }
            val expected = answerKey[number]?.takeIf { it in 0..3 }
            ExamReviewQuestion(
                number = number,
                answer = answer,
                expected = expected,
                status = when {
                    expected == null -> ExamReviewStatus.AwaitingKey
                    answer == null -> ExamReviewStatus.Unanswered
                    answer == expected -> ExamReviewStatus.Correct
                    else -> ExamReviewStatus.Wrong
                },
            )
        }
        return ExamReview(
            title = title,
            completedAt = completedAt,
            score = AnswerScoring.calculate(
                answers = answers,
                answerKey = answerKey,
                questionCount = count,
                negativeMarking = negativeMarking,
            ),
            questions = questions,
        )
    }
}
