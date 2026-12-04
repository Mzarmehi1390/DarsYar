package com.mzarmehi1390.darsyar.features.statistics.domain

import com.mzarmehi1390.darsyar.core.common.models.StudySession
import com.mzarmehi1390.darsyar.core.common.models.StudyTask
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class StudyStatisticsTest {
    private val saturday = LocalDate.parse("2026-11-21")

    @Test
    fun aggregatesDatedSessionsAndCompletedMinutesByPlannerWeek() {
        val sessions = listOf(
            session("1", "2026-11-21", 60, true),
            session("2", "2026-11-22", 45, false),
            session("3", "2026-11-27", 30, true),
            session("4", "2026-11-28", 90, true),
        )
        val result = StudyStatistics.calculate(sessions, emptyList(), saturday.plusDays(3))
        assertEquals(135, result.totalPlannedMinutes)
        assertEquals(90, result.totalCompletedMinutes)
        assertEquals(60, result.dailyTotals[0].completedMinutes)
        assertEquals(45, result.dailyTotals[1].plannedMinutes)
        assertEquals(30, result.dailyTotals[6].plannedMinutes)
        assertEquals(2.0 / 3.0, result.completion, 0.0001)
    }

    @Test
    fun legacyWeekdaySessionsAreMappedIntoCurrentPlannerWeek() {
        val legacySaturday = StudySession("legacy", "مرور", "علوم", 6, 540, 55, true)
        val result = StudyStatistics.calculate(listOf(legacySaturday), emptyList(), saturday)
        assertEquals(55, result.totalPlannedMinutes)
        assertEquals(55, result.dailyTotals.first().completedMinutes)
    }

    @Test
    fun malformedDatedSessionsAreIgnoredInsteadOfTreatedAsLegacy() {
        val malformed = session("bad", "not-a-date", 100, true)
        val result = StudyStatistics.calculate(
            listOf(malformed),
            listOf(StudyTask("t1", "تمرین", "ریاضی", done = true)),
            saturday,
        )
        assertEquals(0, result.totalPlannedMinutes)
        assertEquals(1, result.completedTaskCount)
        assertEquals(1, result.totalTaskCount)
        assertEquals(0.0, result.completion, 0.0)
        assertEquals(1.0, result.taskCompletion, 0.0)
    }


    @Test
    fun aggregatesRealStudyRecordsSeparatelyFromPlannedSessions() {
        val records = listOf(
            StudyRecordSummary("2026-11-21", "ریاضی", 1_800),
            StudyRecordSummary("2026-11-21", "علوم", 900),
            StudyRecordSummary("2026-11-22", "ریاضی", 600),
            StudyRecordSummary("invalid", "نامعتبر", 3_600),
        )
        val result = StudyStatistics.calculate(emptyList(), emptyList(), saturday, records)
        assertEquals(55, result.totalActualStudyMinutes)
        assertEquals(45, result.dailyTotals[0].actualMinutes)
        assertEquals(10, result.dailyTotals[1].actualMinutes)
        assertEquals(40, result.subjectStudyMinutes["ریاضی"])
        assertEquals(15, result.subjectStudyMinutes["علوم"])
        assertEquals(0, result.totalCompletedMinutes)
    }

    @Test
    fun combinesSecondsBeforeRoundingDailyAndSubjectTotals() {
        val records = listOf(
            StudyRecordSummary("2026-11-21", "ریاضی", 40),
            StudyRecordSummary("2026-11-21", "ریاضی", 40),
            StudyRecordSummary("2026-11-21", "علوم", 40),
        )
        val result = StudyStatistics.calculate(emptyList(), emptyList(), saturday, records)
        assertEquals(2, result.dailyTotals.first().actualMinutes)
        assertEquals(2, result.totalActualStudyMinutes)
        assertEquals(1, result.subjectStudyMinutes["ریاضی"])
        assertEquals(0, result.subjectStudyMinutes["علوم"] ?: 0)
    }

    @Test
    fun retainsSubMinuteStudyTimeInWeeklyAndSubjectTotals() {
        val records = listOf(
            StudyRecordSummary("2026-11-21", "ریاضی", 40),
            StudyRecordSummary("2026-11-21", "ریاضی", 40),
            StudyRecordSummary("2026-11-21", "علوم", 40),
        )

        val result = StudyStatistics.calculate(emptyList(), emptyList(), saturday, records)

        assertEquals(120L, result.totalActualStudySeconds)
        assertEquals(120L, result.dailyTotals.first().actualSeconds)
        assertEquals(80L, result.subjectStudySeconds["ریاضی"])
        assertEquals(40L, result.subjectStudySeconds["علوم"])
        assertEquals(2, result.totalActualStudyMinutes)
    }

    @Test
    fun largeStudyHistoryDoesNotOverflowSecondAggregates() {
        val records = listOf(
            StudyRecordSummary("2026-11-21", "ریاضی", 1_500_000_000),
            StudyRecordSummary("2026-11-21", "ریاضی", 1_500_000_000),
            StudyRecordSummary("2026-11-22", "علوم", 1_500_000_000),
        )

        val result = StudyStatistics.calculate(emptyList(), emptyList(), saturday, records)

        assertEquals(3_000_000_000L, result.dailyTotals[0].actualSeconds)
        assertEquals(1_500_000_000L, result.dailyTotals[1].actualSeconds)
        assertEquals(4_500_000_000L, result.totalActualStudySeconds)
        assertEquals(75_000_000, result.dailyTotals[0].actualMinutes)
        assertEquals(25_000_000, result.dailyTotals[1].actualMinutes)
        assertEquals(100_000_000, result.totalActualStudyMinutes)
    }
    private fun session(id: String, date: String, minutes: Int, completed: Boolean) =
        StudySession(id, "مطالعه", "علوم", 0, 540, minutes, completed, date)
}
