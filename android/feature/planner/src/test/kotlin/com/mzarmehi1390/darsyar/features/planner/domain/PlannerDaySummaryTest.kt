package com.mzarmehi1390.darsyar.features.planner.domain

import com.mzarmehi1390.darsyar.features.planner.domain.models.StudySession
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class PlannerDaySummaryTest {
    private fun session(
        id: String,
        weekday: Int,
        duration: Int,
        completed: Boolean = false,
        date: String? = null,
    ) = StudySession(
        id = id,
        title = id,
        subject = "عمومی",
        weekday = weekday,
        startMinutes = 9 * 60,
        durationMinutes = duration,
        completed = completed,
        scheduledDate = date,
    )

    @Test
    fun summariesAggregateDatedAndLegacyOccurrencesIntoSaturdayBasedDates() {
        val saturday = LocalDate.parse("2026-11-21")
        val tuesday = saturday.plusDays(3)
        val dates = (0L..6L).map(saturday::plusDays)
        val sessions = listOf(
            session("dated-saturday", 6, 40, completed = true, date = "2026-11-21"),
            session("legacy-saturday", 6, 25),
            session("dated-tuesday", 2, 60, date = "2026-11-24"),
            session("legacy-tuesday", 2, 15, completed = true),
            session("outside-week", 2, 90, date = "2026-11-28"),
            session("malformed", 2, 30, date = "24/11/2026"),
        )

        val summaries = PlannerOperations.sessionSummariesByDate(sessions, dates)

        assertEquals(2, summaries.getValue(saturday).sessionCount)
        assertEquals(65, summaries.getValue(saturday).plannedMinutes)
        assertEquals(1, summaries.getValue(saturday).completedSessionCount)
        assertEquals(0.5f, summaries.getValue(saturday).completion, 0.0001f)
        assertEquals(2, summaries.getValue(tuesday).sessionCount)
        assertEquals(75, summaries.getValue(tuesday).plannedMinutes)
        assertEquals(1, summaries.getValue(tuesday).completedSessionCount)
        assertEquals(0.5f, summaries.getValue(tuesday).completion, 0.0001f)
        assertEquals(0, summaries.getValue(saturday.plusDays(1)).sessionCount)
    }

    @Test
    fun summariesReturnZeroValuesForEmptyDaysAndEmptyDateRange() {
        val dates = listOf(LocalDate.parse("2026-11-21"), LocalDate.parse("2026-11-22"))

        val summaries = PlannerOperations.sessionSummariesByDate(
            listOf(session("only-saturday", 6, 30, date = "2026-11-21")),
            dates,
        )

        assertEquals(1, summaries.getValue(dates.first()).sessionCount)
        assertEquals(0, summaries.getValue(dates.last()).sessionCount)
        assertEquals(0, summaries.getValue(dates.last()).plannedMinutes)
        assertEquals(0f, summaries.getValue(dates.last()).completion)
        assertEquals(emptyMap<LocalDate, PlannerDaySummary>(),
            PlannerOperations.sessionSummariesByDate(emptyList(), emptyList()))
    }
}
