package com.mzarmehi1390.darsyar.core.common

import com.mzarmehi1390.darsyar.core.common.calendar.PlannerCalendar
import java.time.ZoneId
import java.util.Locale

/**
 * Pure rules for a task's optional reminder before its due date.
 *
 * Tasks store only a date, not a time, so reminders are delivered at a fixed
 * 09:00 local time on the chosen number of days before the due date. The
 * stored choice stays with the task data so the scheduler can rebuild the
 * alarm after edits.
 */
object TaskReminder {
    const val REMINDER_HOUR = 9
    const val REMINDER_MINUTE = 0
    const val MIN_DAYS_BEFORE = 1
    const val MAX_DAYS_BEFORE = 30

    val leadDayChoices: List<Int> = listOf(1, 3, 7)

    fun isValidDaysBefore(daysBefore: Int?): Boolean =
        daysBefore == null || daysBefore in MIN_DAYS_BEFORE..MAX_DAYS_BEFORE

    fun isValidChoice(daysBefore: Int?): Boolean =
        daysBefore == null || daysBefore in leadDayChoices

    fun triggerAtMillis(
        dueDateIso: String?,
        daysBefore: Int?,
    ): Long? = triggerAtMillis(dueDateIso, daysBefore, ZoneId.systemDefault())

    fun triggerAtMillis(
        dueDateIso: String?,
        daysBefore: Int?,
        zoneId: ZoneId,
    ): Long? {
        if (daysBefore == null || !isValidDaysBefore(daysBefore)) return null
        val dueDate = PlannerCalendar.parseDateKey(dueDateIso) ?: return null
        return dueDate
            .minusDays(daysBefore.toLong())
            .atTime(REMINDER_HOUR, REMINDER_MINUTE)
            .atZone(zoneId)
            .toInstant()
            .toEpochMilli()
    }

    fun label(daysBefore: Int?): String = when (daysBefore) {
        null -> "بدون یادآور"
        1 -> "۱ روز قبل"
        3 -> "۳ روز قبل"
        7 -> "۷ روز قبل"
        else -> "${PersianDigits.format(daysBefore ?: 0)} روز قبل"
    }

    fun timeLabel(): String =
        PersianDigits.toPersianDigits(
            String.format(Locale.ROOT, "%02d:%02d", REMINDER_HOUR, REMINDER_MINUTE),
        )
}
