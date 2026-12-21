package com.mzarmehi1390.darsyar.insights

import com.mzarmehi1390.darsyar.core.common.JalaliDate
import com.mzarmehi1390.darsyar.core.common.WeeklyStudyGoal
import com.mzarmehi1390.darsyar.core.common.calendar.PlannerCalendar
import com.mzarmehi1390.darsyar.features.exams.domain.ExamHistoryDateTime
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamResult
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyRecord
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTask
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

enum class InsightsRange {
    Week,
    Month,
    AllTime,
}

data class SubjectStudyInsight(
    val subject: String,
    val minutes: Int,
    val sharePercent: Int,
    val barFraction: Float,
)

data class WeeklyStudyInsight(
    val weekStart: LocalDate,
    val minutes: Int,
    val barFraction: Float,
)

data class ExamScoreInsight(
    val id: String,
    val examName: String,
    val percentage: Double,
    val completedAt: String,
    val barFraction: Float,
)

data class StudyInsights(
    val range: InsightsRange,
    val totalStudyMinutes: Int,
    val weeklyGoalMinutes: Int?,
    val weeklyStudiedMinutes: Int,
    val weeklyGoalProgress: Float,
    val weeklyGoalPercent: Int,
    val completedTaskCount: Int,
    val totalTaskCount: Int,
    val taskCompletionPercent: Int,
    val subjects: List<SubjectStudyInsight>,
    val weeks: List<WeeklyStudyInsight>,
    val examScores: List<ExamScoreInsight>,
    val hasHistory: Boolean,
) {
    val hasTasks: Boolean
        get() = totalTaskCount > 0
}

/**
 * Read-only insights over the app's existing study records, tasks and exam
 * results. No data is written or recalculated; malformed rows are ignored and
 * all aggregates stay deterministic for the selected calendar range.
 */
object StudyInsightsEngine {
    fun calculate(
        records: List<StudyRecord>,
        tasks: List<StudyTask>,
        examResults: List<ExamResult>,
        range: InsightsRange,
        today: LocalDate,
        weeklyGoalMinutes: Int?,
    ): StudyInsights {
        val window = windowFor(range, today)
        val currentWeekStart = PlannerCalendar.startOfWeek(today)
        val currentWeekEnd = currentWeekStart.plusDays(7)
        val secondsBySubject = LinkedHashMap<String, Long>()
        val secondsByWeek = HashMap<LocalDate, Long>()
        var totalSeconds = 0L
        var currentWeekSeconds = 0L
        var hasValidStudy = false

        for (record in records) {
            val duration = record.durationSeconds
            if (duration <= 0) continue
            val date = PlannerCalendar.parseDateKey(record.dateKey) ?: continue
            hasValidStudy = true
            if (!date.isBefore(currentWeekStart) && date.isBefore(currentWeekEnd)) {
                currentWeekSeconds += duration.toLong()
            }
            if (!inWindow(date, window)) continue
            totalSeconds += duration.toLong()
            val subject = record.subject.trim().takeIf { it.isNotEmpty() } ?: "عمومی"
            secondsBySubject[subject] = (secondsBySubject[subject] ?: 0L) + duration.toLong()
            val weekStart = PlannerCalendar.startOfWeek(date)
            secondsByWeek[weekStart] = (secondsByWeek[weekStart] ?: 0L) + duration.toLong()
        }

        val subjectRows = secondsBySubject.entries
            .sortedWith(
                compareByDescending<Map.Entry<String, Long>> { it.value }
                    .thenBy { it.key },
            )
        val maxSubjectSeconds = subjectRows.maxOfOrNull { it.value } ?: 0L
        val subjects = subjectRows.map { (subject, seconds) ->
            SubjectStudyInsight(
                subject = subject,
                minutes = toMinutes(seconds),
                sharePercent = percentOf(seconds, totalSeconds),
                barFraction = fractionOf(seconds, maxSubjectSeconds),
            )
        }

        val weekRows = secondsByWeek.entries
            .sortedBy { it.key }
            .takeLast(MAX_TREND_WEEKS)
        val maxWeekSeconds = weekRows.maxOfOrNull { it.value } ?: 0L
        val weeks = weekRows.map { (weekStart, seconds) ->
            WeeklyStudyInsight(
                weekStart = weekStart,
                minutes = toMinutes(seconds),
                barFraction = fractionOf(seconds, maxWeekSeconds),
            )
        }

        val completedTasks = tasks.count { it.done }
        val totalTasks = tasks.size
        val taskCompletionPercent = if (totalTasks == 0) {
            0
        } else {
            ((completedTasks.toDouble() / totalTasks.toDouble()) * 100.0)
                .roundToInt()
                .coerceIn(0, 100)
        }

        val examScores = examResults.mapNotNull { result ->
            val percentage = result.percentage?.takeIf { it.isFinite() && it in 0.0..100.0 }
                ?: return@mapNotNull null
            val instant = ExamHistoryDateTime.parseInstant(result.completedAt)
            val date = instant?.atZone(ZoneId.systemDefault())?.toLocalDate()
            if (!inWindow(date, window)) return@mapNotNull null
            ScoredResult(
                result = result,
                percentage = percentage,
                sortMillis = instant?.toEpochMilli() ?: 0L,
            )
        }
            .sortedWith(compareBy<ScoredResult> { it.sortMillis }.thenBy { it.result.id })
            .takeLast(MAX_TREND_EXAMS)
            .map { scored ->
                ExamScoreInsight(
                    id = scored.result.id,
                    examName = scored.result.examName.trim().ifBlank { "آزمون بدون نام" },
                    percentage = scored.percentage,
                    completedAt = scored.result.completedAt,
                    barFraction = (scored.percentage / 100.0).toFloat().coerceIn(0f, 1f),
                )
            }

        val goal = WeeklyStudyGoal.sanitize(weeklyGoalMinutes)
        val weeklyStudiedMinutes = toMinutes(currentWeekSeconds)
        val weeklyProgress = if (goal == null) {
            0f
        } else {
            (weeklyStudiedMinutes.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
        }
        return StudyInsights(
            range = range,
            totalStudyMinutes = toMinutes(totalSeconds),
            weeklyGoalMinutes = goal,
            weeklyStudiedMinutes = weeklyStudiedMinutes,
            weeklyGoalProgress = weeklyProgress,
            weeklyGoalPercent = (weeklyProgress * 100f).roundToInt().coerceIn(0, 100),
            completedTaskCount = completedTasks,
            totalTaskCount = totalTasks,
            taskCompletionPercent = taskCompletionPercent,
            subjects = subjects,
            weeks = weeks,
            examScores = examScores,
            hasHistory = hasValidStudy || tasks.isNotEmpty() || examResults.isNotEmpty(),
        )
    }

    private data class ScoredResult(
        val result: ExamResult,
        val percentage: Double,
        val sortMillis: Long,
    )

    private data class DateWindow(
        val start: LocalDate?,
        val endExclusive: LocalDate?,
    )

    private fun windowFor(range: InsightsRange, today: LocalDate): DateWindow = when (range) {
        InsightsRange.Week -> {
            val start = PlannerCalendar.startOfWeek(today)
            DateWindow(start, start.plusDays(7))
        }
        InsightsRange.Month -> {
            val current = JalaliDate.fromGregorian(today)
            val start = runCatching {
                JalaliDate.toGregorian(JalaliDate(current.year, current.month, 1))
            }.getOrElse {
                today.withDayOfMonth(1)
            }
            val next = if (current.month == 12) {
                JalaliDate(current.year + 1, 1, 1)
            } else {
                JalaliDate(current.year, current.month + 1, 1)
            }
            val end = runCatching { JalaliDate.toGregorian(next) }
                .getOrElse { start.plusMonths(1) }
            DateWindow(start, end)
        }
        InsightsRange.AllTime -> DateWindow(null, null)
    }

    private fun inWindow(date: LocalDate?, window: DateWindow): Boolean {
        val start = window.start
        val end = window.endExclusive
        if (start == null || end == null) return true
        if (date == null) return false
        return !date.isBefore(start) && date.isBefore(end)
    }

    private fun toMinutes(seconds: Long): Int =
        (seconds / 60L).coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()

    private fun percentOf(seconds: Long, totalSeconds: Long): Int =
        if (totalSeconds <= 0L) {
            0
        } else {
            ((seconds.toDouble() / totalSeconds.toDouble()) * 100.0)
                .roundToInt()
                .coerceIn(0, 100)
        }

    private fun fractionOf(seconds: Long, maxSeconds: Long): Float =
        if (maxSeconds <= 0L) {
            0f
        } else {
            (seconds.toFloat() / maxSeconds.toFloat()).coerceIn(0f, 1f)
        }

    private const val MAX_TREND_WEEKS = 6
    private const val MAX_TREND_EXAMS = 7
}
