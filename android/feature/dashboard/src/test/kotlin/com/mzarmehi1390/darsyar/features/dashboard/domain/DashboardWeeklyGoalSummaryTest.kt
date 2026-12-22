package com.mzarmehi1390.darsyar.features.dashboard.domain

import com.mzarmehi1390.darsyar.core.common.WeeklyStudyGoal
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DashboardWeeklyGoalSummaryTest {
    private val friday = LocalDate.parse("2026-12-04")

    @Test
    fun sumsOnlyThisSaturdayToFridayWeekAndIgnoresMalformedRecords() {
        val summaries = DashboardWeeklyGoalSummary.from(
            records = listOf(
                DashboardStudyEntry("2026-11-28", 600),
                DashboardStudyEntry("2026-12-04", 1200),
                DashboardStudyEntry("2026-12-04", 300),
                DashboardStudyEntry("2026-11-27", 3000),
                DashboardStudyEntry("2026-12-05", 1800),
                DashboardStudyEntry("not-a-date", 600),
                DashboardStudyEntry("2026-12-02", -300),
            ),
            goalMinutes = 60,
            today = friday,
        )

        assertEquals(60, summaries.goalMinutes)
        assertEquals(35, summaries.studiedMinutes)
        assertEquals(25, summaries.remainingMinutes)
        assertEquals(35f / 60f, summaries.progress, 0.001f)
        assertEquals(58, summaries.progressPercent)
        assertFalse(summaries.goalReached)
        assertTrue(summaries.hasStudyRecords)
    }

    @Test
    fun emptyWeekAndMissingRecordsStayCalm() {
        val summaries = DashboardWeeklyGoalSummary.from(
            records = emptyList(),
            goalMinutes = 10,
            today = friday,
        )

        assertEquals(WeeklyStudyGoal.DEFAULT_MINUTES, summaries.goalMinutes)
        assertEquals(0, summaries.studiedMinutes)
        assertEquals(WeeklyStudyGoal.DEFAULT_MINUTES, summaries.remainingMinutes)
        assertEquals(0f, summaries.progress, 0.0001f)
        assertEquals(0, summaries.progressPercent)
        assertEquals(0, summaries.streakDays)
        assertEquals(7, summaries.lastSevenDays.size)
        assertTrue(summaries.lastSevenDays.none(DashboardStreakDay::studied))
        assertFalse(summaries.hasStudyRecords)
        assertFalse(summaries.goalReached)
    }

    @Test
    fun streakCountsConsecutiveDaysEndingTodayOrYesterdayAndTracksSevenDays() {
        val todayStreak = DashboardWeeklyGoalSummary.from(
            records = listOf(
                DashboardStudyEntry("2026-12-04", 1200),
                DashboardStudyEntry("2026-12-03", 600),
                DashboardStudyEntry("2026-12-01", 300),
                DashboardStudyEntry("2026-11-30", 600),
            ),
            goalMinutes = 600,
            today = friday,
        )

        assertEquals(2, todayStreak.streakDays)
        assertEquals(
            listOf(false, false, true, true, false, true, true),
            todayStreak.lastSevenDays.map(DashboardStreakDay::studied),
        )
        assertEquals("2026-11-28", todayStreak.lastSevenDays.first().date.toString())
        assertEquals("2026-12-04", todayStreak.lastSevenDays.last().date.toString())

        val yesterdayStreak = DashboardWeeklyGoalSummary.from(
            records = listOf(
                DashboardStudyEntry("2026-12-03", 600),
                DashboardStudyEntry("2026-12-02", 600),
            ),
            goalMinutes = 600,
            today = friday,
        )

        assertEquals(2, yesterdayStreak.streakDays)
        assertEquals(
            listOf(false, false, false, false, true, true, false),
            yesterdayStreak.lastSevenDays.map(DashboardStreakDay::studied),
        )
    }

    @Test
    fun goalReachedClampsProgressAndTracksMultipleRecordsPerDayTogether() {
        val summaries = DashboardWeeklyGoalSummary.from(
            records = listOf(
                DashboardStudyEntry("2026-12-04", 2000),
                DashboardStudyEntry("2026-12-04", 2000),
            ),
            goalMinutes = 60,
            today = friday,
        )

        assertEquals(66, summaries.studiedMinutes)
        assertEquals(0, summaries.remainingMinutes)
        assertEquals(1f, summaries.progress, 0.0001f)
        assertEquals(100, summaries.progressPercent)
        assertTrue(summaries.goalReached)
        assertEquals(1, summaries.streakDays)
    }
}
