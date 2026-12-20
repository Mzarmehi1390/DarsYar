package com.mzarmehi1390.darsyar.insights

import com.mzarmehi1390.darsyar.core.common.JalaliDate
import com.mzarmehi1390.darsyar.core.common.WeeklyStudyGoal
import com.mzarmehi1390.darsyar.core.common.calendar.PlannerCalendar
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamResult
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyRecord
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTask
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyInsightsEngineTest {
    private val today = LocalDate.of(2026, 11, 24)

    private fun record(
        id: String,
        subject: String,
        dateKey: String,
        seconds: Int,
    ) = StudyRecord(
        id = id,
        subject = subject,
        startedAtEpochMillis = 0L,
        endedAtEpochMillis = 1_000L,
        durationSeconds = seconds,
        dateKey = dateKey,
    )

    private fun task(id: String, done: Boolean) = StudyTask(
        id = id,
        title = "وظیفه",
        subject = "ریاضی",
        done = done,
    )

    private fun result(
        id: String,
        name: String,
        percentage: Double?,
        completedAt: String,
    ) = ExamResult(
        id = id,
        examId = null,
        examName = name,
        completedAt = completedAt,
        questionCount = 10,
        correct = 0,
        wrong = 0,
        unanswered = 10,
        keyedQuestions = 0,
        percentage = percentage,
    )

    @Test
    fun weekRangeAggregatesSubjectsTasksWeeklyGoalAndExamTrend() {
        val insights = StudyInsightsEngine.calculate(
            records = listOf(
                record("math-a", "ریاضی", "2026-11-22", 60 * 60),
                record("math-b", "ریاضی", "2026-11-24", 30 * 60),
                record("physics", "فیزیک", "2026-11-21", 20 * 60),
                record("previous", "ریاضی", "2026-11-20", 120 * 60),
                record("next", "شیمی", "2026-11-28", 60 * 60),
                record("malformed", "شیمی", "24/11/2026", 15 * 60),
                record("zero", "شیمی", "2026-11-23", 0),
            ),
            tasks = listOf(task("a", true), task("b", true), task("c", false)),
            examResults = listOf(
                result("in-week", "آزمون هفته", 80.0, "2026-11-23T10:00:00Z"),
                result("previous-week", "آزمون قبل", 60.0, "2026-11-18T10:00:00Z"),
                result("no-score", "بدون درصد", null, "2026-11-22T10:00:00Z"),
            ),
            range = InsightsRange.Week,
            today = today,
            weeklyGoalMinutes = 200,
        )

        assertEquals(110, insights.totalStudyMinutes)
        assertEquals(110, insights.weeklyStudiedMinutes)
        assertEquals(200, insights.weeklyGoalMinutes)
        assertEquals(0.55f, insights.weeklyGoalProgress, 0.001f)
        assertEquals(55, insights.weeklyGoalPercent)
        assertEquals(2, insights.completedTaskCount)
        assertEquals(3, insights.totalTaskCount)
        assertEquals(67, insights.taskCompletionPercent)
        assertTrue(insights.hasHistory)
        assertTrue(insights.hasTasks)

        assertEquals(listOf("ریاضی", "فیزیک"), insights.subjects.map { it.subject })
        assertEquals(90, insights.subjects[0].minutes)
        assertEquals(82, insights.subjects[0].sharePercent)
        assertEquals(1f, insights.subjects[0].barFraction, 0.001f)
        assertEquals(20, insights.subjects[1].minutes)
        assertEquals(18, insights.subjects[1].sharePercent)
        assertEquals(20f / 90f, insights.subjects[1].barFraction, 0.001f)

        assertEquals(1, insights.weeks.size)
        assertEquals(LocalDate.of(2026, 11, 21), insights.weeks.single().weekStart)
        assertEquals(110, insights.weeks.single().minutes)
        assertEquals(listOf("in-week"), insights.examScores.map { it.id })
        assertEquals(0.8f, insights.examScores.single().barFraction, 0.001f)
    }

    @Test
    fun monthRangeUsesTheCurrentJalaliMonthAndAllTimeIncludesEverything() {
        val jalali = JalaliDate.fromGregorian(today)
        val monthStart = JalaliDate.toGregorian(JalaliDate(jalali.year, jalali.month, 1))
        val nextMonth = if (jalali.month == 12) {
            JalaliDate(jalali.year + 1, 1, 1)
        } else {
            JalaliDate(jalali.year, jalali.month + 1, 1)
        }
        val monthEnd = JalaliDate.toGregorian(nextMonth)
        val records = listOf(
            record("before-month", "ریاضی", monthStart.minusDays(1).toString(), 10 * 60),
            record("start-of-month", "ریاضی", monthStart.toString(), 20 * 60),
            record("end-of-month", "فیزیک", monthEnd.minusDays(1).toString(), 30 * 60),
            record("next-month", "شیمی", monthEnd.toString(), 40 * 60),
        )

        val month = StudyInsightsEngine.calculate(
            records = records,
            tasks = emptyList(),
            examResults = emptyList(),
            range = InsightsRange.Month,
            today = today,
            weeklyGoalMinutes = WeeklyStudyGoal.DEFAULT_MINUTES,
        )
        val allTime = StudyInsightsEngine.calculate(
            records = records,
            tasks = emptyList(),
            examResults = emptyList(),
            range = InsightsRange.AllTime,
            today = today,
            weeklyGoalMinutes = WeeklyStudyGoal.DEFAULT_MINUTES,
        )

        assertEquals(50, month.totalStudyMinutes)
        assertEquals(listOf("فیزیک", "ریاضی"), month.subjects.map { it.subject })
        assertEquals(100, allTime.totalStudyMinutes)
        assertEquals(listOf("شیمی", "فیزیک", "ریاضی"), allTime.subjects.map { it.subject })
    }

    @Test
    fun weeklyGoalStaysOnTheCurrentWeekWhileOtherRangesShowOlderStudy() {
        val insights = StudyInsightsEngine.calculate(
            records = listOf(
                record("current", "ریاضی", "2026-11-23", 30 * 60),
                record("old", "ریاضی", "2026-09-01", 100 * 60),
            ),
            tasks = emptyList(),
            examResults = emptyList(),
            range = InsightsRange.AllTime,
            today = today,
            weeklyGoalMinutes = 60,
        )

        assertEquals(130, insights.totalStudyMinutes)
        assertEquals(30, insights.weeklyStudiedMinutes)
        assertEquals(60, insights.weeklyGoalMinutes)
        assertEquals(0.5f, insights.weeklyGoalProgress, 0.001f)
        assertEquals(50, insights.weeklyGoalPercent)
        assertEquals(2, insights.weeks.size)
        assertEquals(0.3f, insights.weeks[0].barFraction, 0.001f)
        assertEquals(1f, insights.weeks[1].barFraction, 0.001f)
    }

    @Test
    fun weeklyBreakdownKeepsOnlyTheLatestSixWeeksInChronologicalOrder() {
        val currentWeekStart = PlannerCalendar.startOfWeek(today)
        val records = (0..7).map { offset ->
            val weekStart = currentWeekStart.minusWeeks((7 - offset).toLong())
            record(
                id = "week-$offset",
                subject = "ریاضی",
                dateKey = weekStart.toString(),
                seconds = (offset + 1) * 60 * 60,
            )
        }

        val insights = StudyInsightsEngine.calculate(
            records = records,
            tasks = emptyList(),
            examResults = emptyList(),
            range = InsightsRange.AllTime,
            today = today,
            weeklyGoalMinutes = WeeklyStudyGoal.DEFAULT_MINUTES,
        )

        assertEquals(6, insights.weeks.size)
        assertEquals(currentWeekStart.minusWeeks(5), insights.weeks.first().weekStart)
        assertEquals(currentWeekStart, insights.weeks.last().weekStart)
        assertEquals(1f, insights.weeks.last().barFraction, 0.001f)
        assertEquals(3f / 8f, insights.weeks.first().barFraction, 0.001f)
        assertTrue(insights.weeks.zipWithNext().all { (first, second) -> first.weekStart < second.weekStart })
    }

    @Test
    fun examTrendFiltersByRangeKeepsScoredResultsAndLimitsTheLatestSeven() {
        val results = (0..7).map { index ->
            result(
                id = "exam-$index",
                name = "آزمون $index",
                percentage = 50.0 + index * 5.0,
                completedAt = "2026-11-${(10 + index).toString().padStart(2, '0')}T10:00:00Z",
            )
        } + listOf(
            result("invalid-score", "درصد خراب", 120.0, "2026-11-23T10:00:00Z"),
            result("missing-score", "بدون کلید", null, "2026-11-23T10:00:00Z"),
        )

        val allTime = StudyInsightsEngine.calculate(
            records = emptyList(),
            tasks = emptyList(),
            examResults = results,
            range = InsightsRange.AllTime,
            today = today,
            weeklyGoalMinutes = WeeklyStudyGoal.DEFAULT_MINUTES,
        )
        val week = StudyInsightsEngine.calculate(
            records = emptyList(),
            tasks = emptyList(),
            examResults = results,
            range = InsightsRange.Week,
            today = today,
            weeklyGoalMinutes = WeeklyStudyGoal.DEFAULT_MINUTES,
        )

        assertEquals(7, allTime.examScores.size)
        assertEquals("exam-1", allTime.examScores.first().id)
        assertEquals("exam-7", allTime.examScores.last().id)
        assertEquals(85.0, allTime.examScores.last().percentage, 0.001)
        assertEquals(
            listOf("exam-1", "exam-2", "exam-3", "exam-4", "exam-5", "exam-6", "exam-7"),
            allTime.examScores.map { it.id },
        )
        assertTrue(week.examScores.isEmpty())
        assertTrue(
            allTime.examScores.zipWithNext().all { (first, second) ->
                first.completedAt <= second.completedAt
            },
        )
    }

    @Test
    fun emptyHistoryProducesCalmZeroSummaryAndSanitizesTheGoal() {
        val insights = StudyInsightsEngine.calculate(
            records = listOf(record("bad", "ریاضی", "not-a-date", 600)),
            tasks = emptyList(),
            examResults = emptyList(),
            range = InsightsRange.AllTime,
            today = today,
            weeklyGoalMinutes = 0,
        )

        assertFalse(insights.hasHistory)
        assertEquals(0, insights.totalStudyMinutes)
        assertEquals(0, insights.weeklyStudiedMinutes)
        assertEquals(WeeklyStudyGoal.DEFAULT_MINUTES, insights.weeklyGoalMinutes)
        assertEquals(0f, insights.weeklyGoalProgress, 0.001f)
        assertEquals(0, insights.weeklyGoalPercent)
        assertEquals(0, insights.completedTaskCount)
        assertEquals(0, insights.totalTaskCount)
        assertEquals(0, insights.taskCompletionPercent)
        assertFalse(insights.hasTasks)
        assertTrue(insights.subjects.isEmpty())
        assertTrue(insights.weeks.isEmpty())
        assertTrue(insights.examScores.isEmpty())
    }
}
