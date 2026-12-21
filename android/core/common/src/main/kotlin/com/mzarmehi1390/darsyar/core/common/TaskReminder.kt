package com.mzarmehi1390.darsyar.core.common

import com.mzarmehi1390.darsyar.core.common.calendar.PlannerCalendar
import java.time.ZoneId
import java.util.Locale

/** Pure rules for a task's optional reminder before its due date. */
object TaskReminder {
    const val DEFAULT_MINUTE_OF_DAY = 9 * 60
    const val REMINDER_HOUR = DEFAULT_MINUTE_OF_DAY / 60
    const val REMINDER_MINUTE = DEFAULT_MINUTE_OF_DAY % 60
    const val MIN_DAYS_BEFORE = 1
    const val MAX_DAYS_BEFORE = 30

    val leadDayChoices: List<Int> = listOf(1, 3, 7)

    fun isValidDaysBefore(daysBefore: Int?): Boolean =
        daysBefore == null || daysBefore in MIN_DAYS_BEFORE..MAX_DAYS_BEFORE

    fun isValidChoice(daysBefore: Int?): Boolean =
        daysBefore == null || daysBefore in leadDayChoices

    fun isValidMinuteOfDay(minuteOfDay: Int): Boolean = minuteOfDay in 0 until 24 * 60

    fun sanitizeMinuteOfDay(minuteOfDay: Int): Int =
        if (isValidMinuteOfDay(minuteOfDay)) minuteOfDay else DEFAULT_MINUTE_OF_DAY

    fun triggerAtMillis(
        dueDateIso: String?,
        daysBefore: Int?,
    ): Long? = triggerAtMillis(dueDateIso, daysBefore, DEFAULT_MINUTE_OF_DAY)

    fun triggerAtMillis(
        dueDateIso: String?,
        daysBefore: Int?,
        zoneId: ZoneId,
    ): Long? = triggerAtMillis(dueDateIso, daysBefore, DEFAULT_MINUTE_OF_DAY, zoneId)

    fun triggerAtMillis(
        dueDateIso: String?,
        daysBefore: Int?,
        minuteOfDay: Int,
    ): Long? = triggerAtMillis(dueDateIso, daysBefore, minuteOfDay, ZoneId.systemDefault())

    fun triggerAtMillis(
        dueDateIso: String?,
        daysBefore: Int?,
        minuteOfDay: Int,
        zoneId: ZoneId,
    ): Long? {
        if (daysBefore == null || !isValidDaysBefore(daysBefore) || !isValidMinuteOfDay(minuteOfDay)) {
            return null
        }
        val dueDate = PlannerCalendar.parseDateKey(dueDateIso) ?: return null
        return dueDate
            .minusDays(daysBefore.toLong())
            .atTime(minuteOfDay / 60, minuteOfDay % 60)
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

    fun timeLabel(minuteOfDay: Int = DEFAULT_MINUTE_OF_DAY): String {
        val safeMinute = sanitizeMinuteOfDay(minuteOfDay)
        return PersianDigits.toPersianDigits(
            String.format(Locale.ROOT, "%02d:%02d", safeMinute / 60, safeMinute % 60),
        )
    }
}
