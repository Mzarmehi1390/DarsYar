package com.mzarmehi1390.darsyar.features.planner.domain

import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyRecord
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TodayFocusSummaryTest {
    private val today = LocalDate.parse("2026-11-28")

    @Test
    fun sumsTodayIntervalsAndMinutesWhileIgnoringOtherDays() {
        val summary = TodayFocusSummaryOperations.from(
            records = listOf(
                record("today-1", "2026-11-28", 1_500),
                record("today-2", "2026-11-28", 900),
                record("yesterday", "2026-11-27", 3_600),
                record("tomorrow", "2026-11-29", 600),
            ),
            today = today,
        )

        assertEquals(2, summary.intervals)
        assertEquals(40, summary.totalMinutes)
        assertTrue(summary.hasHistory)
    }

    @Test
    fun emptyHistoryOrOtherDaysStayCalmAndEmpty() {
        val noRecords = TodayFocusSummaryOperations.from(emptyList(), today)
        val onlyOtherDays = TodayFocusSummaryOperations.from(
            listOf(record("old", "2026-11-27", 600)),
            today,
        )

        assertEquals(TodayFocusSummary(), noRecords)
        assertFalse(noRecords.hasHistory)
        assertFalse(onlyOtherDays.hasHistory)
        assertEquals(0, onlyOtherDays.totalMinutes)
    }

    @Test
    fun shortAndMalformedRecordsStaySafeWithoutNegativeTotals() {
        val summary = TodayFocusSummaryOperations.from(
            records = listOf(
                record("short", "2026-11-28", 30),
                record("invalid", "2026-11-28", -120),
                record("malformed-date", "not-a-date", 600),
            ),
            today = today,
        )

        assertEquals(1, summary.intervals)
        assertEquals(0, summary.totalMinutes)
    }

    private fun record(id: String, dateKey: String, seconds: Int) = StudyRecord(
        id = id,
        subject = "ریاضی",
        startedAtEpochMillis = 0L,
        endedAtEpochMillis = 1_000L,
        durationSeconds = seconds,
        dateKey = dateKey,
    )
}
