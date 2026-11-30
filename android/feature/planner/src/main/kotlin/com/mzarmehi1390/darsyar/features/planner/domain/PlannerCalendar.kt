package com.mzarmehi1390.darsyar.features.planner.domain

import java.time.LocalDate

/** Compatibility facade; the shared calendar contract lives in core:common. */
object PlannerCalendar {
    private val shared get() = com.mzarmehi1390.darsyar.core.common.calendar.PlannerCalendar
    fun startOfWeek(value: LocalDate): LocalDate = shared.startOfWeek(value)
    fun shiftWeek(currentWeekStart: LocalDate, offsetWeeks: Long): LocalDate = shared.shiftWeek(currentWeekStart, offsetWeeks)
    fun weekdayForDate(value: LocalDate): Int = shared.weekdayForDate(value)
    fun dateForWeekday(weekStart: LocalDate, weekday: Int): LocalDate = shared.dateForWeekday(weekStart, weekday)
    fun migrateLegacyDate(weekday: Int, reference: LocalDate): LocalDate = shared.migrateLegacyDate(weekday, reference)
    fun sameOccurrence(firstDateKey: String?, firstWeekday: Int, secondDateKey: String?, secondWeekday: Int): Boolean =
        shared.sameOccurrence(firstDateKey, firstWeekday, secondDateKey, secondWeekday)
    fun isInWeek(date: LocalDate, weekStart: LocalDate): Boolean = shared.isInWeek(date, weekStart)
    fun days(weekStart: LocalDate): List<LocalDate> = shared.days(weekStart)
    fun weekdayForDateOrFallback(dateKey: String?, fallbackDate: LocalDate): Int = shared.weekdayForDateOrFallback(dateKey, fallbackDate)
    fun dateKey(value: LocalDate): String = shared.dateKey(value)
    fun parseDateKey(value: String?): LocalDate? = shared.parseDateKey(value)
}
