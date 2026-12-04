package com.mzarmehi1390.darsyar.features.planner.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.ZoneId

class StudyRecordOperationsTest {
    private val utc = ZoneId.of("UTC")

    @Test
    fun createsRealRecordWithElapsedDurationAndLocalDate() {
        val record = StudyRecordOperations.create(
            id = "record-1",
            subject = "  ریاضی  ",
            startedAtEpochMillis = 1_795_824_000_000L,
            endedAtEpochMillis = 1_795_827_600_000L,
            linkedScheduledSessionId = "scheduled-1",
            zoneId = utc,
        )
        assertEquals("ریاضی", record.subject)
        assertEquals(3_600, record.durationSeconds)
        assertEquals("2026-11-28", record.dateKey)
        assertEquals("scheduled-1", record.linkedScheduledSessionId)
    }

    @Test
    fun trimsBlankOptionalScheduledSessionLinkToNull() {
        val record = StudyRecordOperations.create(
            "record-2", "علوم", 1_000L, 3_000L, "  ", utc,
        )
        assertNull(record.linkedScheduledSessionId)
        assertEquals(2, record.durationSeconds)
    }

    @Test
    fun createWithDuration_excludesPausedWallClockTime() {
        val record = StudyRecordOperations.createWithDuration(
            id = "focus-1",
            subject = " Math ",
            startedAtEpochMillis = 1_795_824_000_000L,
            endedAtEpochMillis = 1_795_827_600_000L,
            durationSeconds = 900,
            zoneId = utc,
        )

        assertEquals("Math", record.subject)
        assertEquals(900, record.durationSeconds)
        assertEquals(3_600, (record.endedAtEpochMillis - record.startedAtEpochMillis) / 1_000L)
        assertEquals("2026-11-28", record.dateKey)
    }

    @Test(expected = IllegalArgumentException::class)
    fun createWithDuration_rejectsActiveDurationLongerThanWallClockInterval() {
        StudyRecordOperations.createWithDuration(
            id = "focus-invalid",
            subject = "Math",
            startedAtEpochMillis = 1_000L,
            endedAtEpochMillis = 2_000L,
            durationSeconds = 2,
            zoneId = utc,
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNonPositiveInterval() {
        StudyRecordOperations.create("record-3", "علوم", 5_000L, 5_000L, zoneId = utc)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsBlankSubject() {
        StudyRecordOperations.create("record-4", "  ", 1_000L, 2_000L, zoneId = utc)
    }
}
