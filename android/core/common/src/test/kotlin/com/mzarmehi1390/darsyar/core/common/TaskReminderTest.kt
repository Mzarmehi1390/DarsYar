package com.mzarmehi1390.darsyar.core.common

import java.time.Instant
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskReminderTest {
    @Test
    fun triggerDefaultsToNineAmAndRespectsLocalTimeZone() {
        val dueDate = "2026-11-25"

        assertEquals(
            Instant.parse("2026-11-24T09:00:00Z").toEpochMilli(),
            TaskReminder.triggerAtMillis(dueDate, 1, ZoneOffset.UTC),
        )
        assertEquals(
            Instant.parse("2026-11-22T09:00:00Z").toEpochMilli(),
            TaskReminder.triggerAtMillis(dueDate, 3, ZoneOffset.UTC),
        )
        assertEquals(
            Instant.parse("2026-11-18T09:00:00Z").toEpochMilli(),
            TaskReminder.triggerAtMillis(dueDate, 7, ZoneOffset.UTC),
        )
        assertEquals(
            Instant.parse("2026-11-24T06:00:00Z").toEpochMilli(),
            TaskReminder.triggerAtMillis(dueDate, 1, ZoneOffset.ofHours(3)),
        )
    }

    @Test
    fun triggerUsesEachTaskTimeAndRejectsInvalidTimes() {
        assertEquals(
            Instant.parse("2026-11-24T07:45:00Z").toEpochMilli(),
            TaskReminder.triggerAtMillis("2026-11-25", 1, 7 * 60 + 45, ZoneOffset.UTC),
        )
        assertEquals(
            Instant.parse("2026-11-24T04:45:00Z").toEpochMilli(),
            TaskReminder.triggerAtMillis("2026-11-25", 1, 7 * 60 + 45, ZoneOffset.ofHours(3)),
        )
        assertNull(TaskReminder.triggerAtMillis("2026-11-25", 1, -1, ZoneOffset.UTC))
        assertNull(TaskReminder.triggerAtMillis("2026-11-25", 1, 24 * 60, ZoneOffset.UTC))
    }

    @Test
    fun triggerRequiresAValidDateAndReminderDayChoice() {
        assertNull(TaskReminder.triggerAtMillis("2026-11-25", null, ZoneOffset.UTC))
        assertNull(TaskReminder.triggerAtMillis(null, 1, ZoneOffset.UTC))
        assertNull(TaskReminder.triggerAtMillis("not-a-date", 1, ZoneOffset.UTC))
        assertNull(TaskReminder.triggerAtMillis("2026-11-25", 0, ZoneOffset.UTC))
        assertNull(TaskReminder.triggerAtMillis("2026-11-25", 31, ZoneOffset.UTC))
    }

    @Test
    fun choicesAndPersianLabelsStayWithinSupportedValues() {
        assertTrue(TaskReminder.isValidDaysBefore(null))
        assertTrue(TaskReminder.isValidDaysBefore(1))
        assertTrue(TaskReminder.isValidDaysBefore(30))
        assertFalse(TaskReminder.isValidDaysBefore(0))
        assertFalse(TaskReminder.isValidDaysBefore(31))
        assertEquals(listOf(1, 3, 7), TaskReminder.leadDayChoices)
        assertTrue(TaskReminder.isValidChoice(null))
        assertTrue(TaskReminder.isValidChoice(7))
        assertFalse(TaskReminder.isValidChoice(2))
        assertEquals("بدون یادآور", TaskReminder.label(null))
        assertEquals("۱ روز قبل", TaskReminder.label(1))
        assertEquals("۳ روز قبل", TaskReminder.label(3))
        assertEquals("۷ روز قبل", TaskReminder.label(7))
        assertEquals("۰۹:۰۰", TaskReminder.timeLabel())
        assertEquals("۱۴:۰۵", TaskReminder.timeLabel(14 * 60 + 5))
        assertTrue(TaskReminder.isValidMinuteOfDay(0))
        assertTrue(TaskReminder.isValidMinuteOfDay(24 * 60 - 1))
        assertFalse(TaskReminder.isValidMinuteOfDay(-1))
        assertFalse(TaskReminder.isValidMinuteOfDay(24 * 60))
        assertEquals(TaskReminder.DEFAULT_MINUTE_OF_DAY, TaskReminder.sanitizeMinuteOfDay(24 * 60))
    }
}
