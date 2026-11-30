package com.mzarmehi1390.darsyar.features.statistics.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExamPerformanceAnalyticsTest {
    @Test
    fun summarizesOnlyValidScoredAttempts() {
        val summary = ExamPerformanceAnalytics.summarize(
            listOf(
                ExamPerformanceRecord(80.0),
                ExamPerformanceRecord(60.0),
                ExamPerformanceRecord(null),
                ExamPerformanceRecord(Double.NaN),
                ExamPerformanceRecord(Double.POSITIVE_INFINITY),
                ExamPerformanceRecord(-1.0),
                ExamPerformanceRecord(101.0),
            ),
        )

        assertEquals(7, summary.attemptCount)
        assertEquals(2, summary.scoredAttemptCount)
        assertEquals(70.0, summary.averagePercentage!!, 0.0001)
        assertEquals(80.0, summary.bestPercentage!!, 0.0001)
    }

    @Test
    fun emptyAndUnscoredHistoryHasNoAverageOrBestScore() {
        val empty = ExamPerformanceAnalytics.summarize(emptyList())
        val unscored = ExamPerformanceAnalytics.summarize(
            listOf(ExamPerformanceRecord(null), ExamPerformanceRecord(Double.NaN)),
        )

        assertEquals(0, empty.attemptCount)
        assertEquals(0, empty.scoredAttemptCount)
        assertNull(empty.averagePercentage)
        assertNull(empty.bestPercentage)
        assertEquals(2, unscored.attemptCount)
        assertEquals(0, unscored.scoredAttemptCount)
        assertNull(unscored.averagePercentage)
        assertNull(unscored.bestPercentage)
    }

    @Test
    fun acceptsBoundaryPercentages() {
        val summary = ExamPerformanceAnalytics.summarize(
            listOf(ExamPerformanceRecord(0.0), ExamPerformanceRecord(100.0)),
        )

        assertEquals(50.0, summary.averagePercentage!!, 0.0)
        assertEquals(100.0, summary.bestPercentage!!, 0.0)
    }
}
