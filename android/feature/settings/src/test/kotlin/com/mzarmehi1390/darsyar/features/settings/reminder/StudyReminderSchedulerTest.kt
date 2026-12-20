package com.mzarmehi1390.darsyar.features.settings.reminder

import com.mzarmehi1390.darsyar.core.common.DailyStudyReminder
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class StudyReminderSchedulerTest {
    private val utc: TimeZone = TimeZone.getTimeZone("UTC")

    private fun time(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int,
        second: Int = 0,
    ): Long = Calendar.getInstance(utc).apply {
        clear()
        set(year, month - 1, day, hour, minute, second)
    }.timeInMillis

    @Test
    fun nextTriggerStaysLaterTodayWhenTheChosenTimeIsStillAhead() {
        val now = time(2026, 11, 24, 9, 15)
        val expected = time(2026, 11, 24, 18, 0)

        assertEquals(
            expected,
            StudyReminderScheduler.nextTriggerAtMillis(18 * 60, now, utc),
        )
    }

    @Test
    fun nextTriggerMovesToTomorrowWhenTheChosenTimeHasPassedOrIsNow() {
        val past = time(2026, 11, 24, 19, 0)
        val exact = time(2026, 11, 24, 18, 0, 0)
        val expected = time(2026, 11, 25, 18, 0)

        assertEquals(
            expected,
            StudyReminderScheduler.nextTriggerAtMillis(18 * 60, past, utc),
        )
        assertEquals(
            expected,
            StudyReminderScheduler.nextTriggerAtMillis(18 * 60, exact, utc),
        )
    }

    @Test
    fun nextTriggerHandlesMidnightAndUsesTheProvidedLocalTimeZone() {
        val now = time(2026, 11, 24, 23, 30)
        val expected = time(2026, 11, 25, 0, 0)

        assertEquals(
            expected,
            StudyReminderScheduler.nextTriggerAtMillis(0, now, utc),
        )

        val tehran = TimeZone.getTimeZone("GMT+03:30")
        val expectedLocal = Calendar.getInstance(tehran).apply {
            timeInMillis = time(2026, 11, 24, 0, 0)
            set(Calendar.HOUR_OF_DAY, 7)
            set(Calendar.MINUTE, 45)
        }.timeInMillis
        val trigger = StudyReminderScheduler.nextTriggerAtMillis(
            minuteOfDay = 7 * 60 + 45,
            nowMillis = time(2026, 11, 23, 20, 0),
            timeZone = tehran,
        )
        assertEquals(expectedLocal, trigger)
    }

    @Test
    fun nextTriggerSanitizesInvalidStoredMinutesToTheCalmDefault() {
        val now = time(2026, 11, 24, 9, 0)
        val expected = time(
            2026,
            11,
            24,
            DailyStudyReminder.DEFAULT_MINUTE_OF_DAY / 60,
            DailyStudyReminder.DEFAULT_MINUTE_OF_DAY % 60,
        )

        assertEquals(
            expected,
            StudyReminderScheduler.nextTriggerAtMillis(24 * 60 + 99, now, utc),
        )
    }
}
