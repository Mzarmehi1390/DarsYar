package com.mzarmehi1390.darsyar.features.dashboard.domain

import com.mzarmehi1390.darsyar.core.common.WeeklyStudyGoal
import com.mzarmehi1390.darsyar.core.common.calendar.PlannerCalendar
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.roundToInt

/** One persisted study record as seen by the dashboard summary. */
data class DashboardStudyEntry(
    val dateKey: String,
    val durationSeconds: Int,
)

/** One day in the recent seven-day study tracker. */
data class DashboardStreakDay(
    val date: LocalDate,
    val studied: Boolean,
)

/**
 * Weekly study minutes, goal progress and streak aggregates computed in one
 * bounded pass from existing study records. Dates use the same Saturday-Friday
 * week as the planner, and malformed records are ignored instead of failing.
 */
data class DashboardWeeklyGoalSummary(
    val goalMinutes: Int?,
    val studiedMinutes: Int,
    val remainingMinutes: Int?,
    val progress: Float,
    val progressPercent: Int,
    val streakDays: Int,
    val lastSevenDays: List<DashboardStreakDay>,
    val hasStudyRecords: Boolean,
) {
    val goalReached: Boolean
        get() = goalMinutes != null && remainingMinutes == 0

    companion object {
        fun from(
            records: Iterable<DashboardStudyEntry>,
            goalMinutes: Int?,
            today: LocalDate,
        ): DashboardWeeklyGoalSummary {
            val goal = WeeklyStudyGoal.sanitize(goalMinutes)
            val weekStart = PlannerCalendar.startOfWeek(today)
            val weekEnd = weekStart.plusDays(7)
            val secondsByDate = HashMap<LocalDate, Long>()
            var anyRecord = false

            for (record in records) {
                val duration = record.durationSeconds.coerceAtLeast(0)
                val date = PlannerCalendar.parseDateKey(record.dateKey) ?: continue
                if (duration <= 0) continue
                anyRecord = true
                secondsByDate[date] = (secondsByDate[date] ?: 0L) + duration.toLong()
            }

            var weeklySeconds = 0L
            for ((date, seconds) in secondsByDate) {
                if (!date.isBefore(weekStart) && date.isBefore(weekEnd)) {
                    weeklySeconds += seconds
                }
            }
            val studiedMinutes = (weeklySeconds / 60L).toInt().coerceAtLeast(0)
            val remainingMinutes = goal?.let { (it - studiedMinutes).coerceAtLeast(0) }
            val progress = if (goal == null) {
                0f
            } else {
                (studiedMinutes.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
            }
            val progressPercent = (progress * 100f).roundToInt().coerceIn(0, 100)
            val studiedDates = secondsByDate.keys

            var cursor = if (today in studiedDates) today else today.minusDays(1)
            var streak = 0
            while (cursor in studiedDates && streak < MAX_STREAK_DAYS) {
                streak++
                cursor = cursor.minusDays(1)
            }

            val lastSevenDays = (6L downTo 0L).map { offset ->
                val day = today.minusDays(offset)
                DashboardStreakDay(date = day, studied = day in studiedDates)
            }

            return DashboardWeeklyGoalSummary(
                goalMinutes = goal,
                studiedMinutes = studiedMinutes,
                remainingMinutes = remainingMinutes,
                progress = progress,
                progressPercent = progressPercent,
                streakDays = streak,
                lastSevenDays = lastSevenDays,
                hasStudyRecords = anyRecord,
            )
        }

        private const val MAX_STREAK_DAYS = 36_500
    }
}

/** Weekday helpers for the dashboard streak strip; Saturday starts the week. */
internal fun DashboardStreakDay.weekdayInitial(): String = when (date.dayOfWeek) {
    DayOfWeek.SATURDAY -> "ش"
    DayOfWeek.SUNDAY -> "ی"
    DayOfWeek.MONDAY -> "د"
    DayOfWeek.TUESDAY -> "س"
    DayOfWeek.WEDNESDAY -> "چ"
    DayOfWeek.THURSDAY -> "پ"
    DayOfWeek.FRIDAY -> "ج"
}

internal fun DashboardStreakDay.weekdayName(): String = when (date.dayOfWeek) {
    DayOfWeek.SATURDAY -> "شنبه"
    DayOfWeek.SUNDAY -> "یکشنبه"
    DayOfWeek.MONDAY -> "دوشنبه"
    DayOfWeek.TUESDAY -> "سه‌شنبه"
    DayOfWeek.WEDNESDAY -> "چهارشنبه"
    DayOfWeek.THURSDAY -> "پنجشنبه"
    DayOfWeek.FRIDAY -> "جمعه"
}
