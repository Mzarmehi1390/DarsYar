package com.mzarmehi1390.darsyar.features.statistics.domain

/**
 * Exam data is passed into Statistics as a feature-neutral projection so the
 * statistics module never depends directly on the exams feature.
 */
data class ExamPerformanceRecord(val percentage: Double?)

data class ExamPerformanceSummary(
    val attemptCount: Int,
    val scoredAttemptCount: Int,
    val averagePercentage: Double?,
    val bestPercentage: Double?,
)

object ExamPerformanceAnalytics {
    fun summarize(records: Iterable<ExamPerformanceRecord>): ExamPerformanceSummary {
        val allRecords = records.toList()
        val validScores = allRecords.mapNotNull { record ->
            record.percentage?.takeIf { it.isFinite() && it in 0.0..100.0 }
        }
        return ExamPerformanceSummary(
            attemptCount = allRecords.size,
            scoredAttemptCount = validScores.size,
            averagePercentage = validScores.takeIf { it.isNotEmpty() }?.average(),
            bestPercentage = validScores.maxOrNull(),
        )
    }
}
