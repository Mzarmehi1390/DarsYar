package com.mzarmehi1390.darsyar.features.planner.domain

import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyRecord
import java.time.Instant
import java.time.ZoneId

/** Pure validation/calculation for persisted real study intervals. */
object StudyRecordOperations {
    fun create(
        id: String,
        subject: String,
        startedAtEpochMillis: Long,
        endedAtEpochMillis: Long,
        linkedScheduledSessionId: String? = null,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): StudyRecord {
        require(id.isNotBlank()) { "شناسهٔ سابقهٔ مطالعه معتبر نیست" }
        val normalizedSubject = subject.trim().take(120)
        require(normalizedSubject.isNotBlank()) { "موضوع مطالعه نمی‌تواند خالی باشد" }
        require(startedAtEpochMillis >= 0L) { "زمان شروع معتبر نیست" }
        require(endedAtEpochMillis > startedAtEpochMillis) { "زمان پایان باید بعد از شروع باشد" }
        val elapsedSeconds = ((endedAtEpochMillis - startedAtEpochMillis) / 1_000L)
            .coerceAtLeast(1L)
            .coerceAtMost(Int.MAX_VALUE.toLong())
            .toInt()
        val dateKey = Instant.ofEpochMilli(startedAtEpochMillis)
            .atZone(zoneId)
            .toLocalDate()
            .toString()
        return StudyRecord(
            id = id,
            subject = normalizedSubject,
            startedAtEpochMillis = startedAtEpochMillis,
            endedAtEpochMillis = endedAtEpochMillis,
            durationSeconds = elapsedSeconds,
            dateKey = dateKey,
            linkedScheduledSessionId = linkedScheduledSessionId?.takeIf(String::isNotBlank),
        )
    }

    /**
     * Creates a real timer record when pauses have already been excluded by the
     * countdown state. Wall-clock interval and active study duration are distinct.
     */
    fun createWithDuration(
        id: String,
        subject: String,
        startedAtEpochMillis: Long,
        endedAtEpochMillis: Long,
        durationSeconds: Int,
        linkedScheduledSessionId: String? = null,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): StudyRecord {
        require(id.isNotBlank()) { "شناسهٔ سابقهٔ مطالعه معتبر نیست" }
        val normalizedSubject = subject.trim().take(120)
        require(normalizedSubject.isNotBlank()) { "موضوع مطالعه نمی‌تواند خالی باشد" }
        require(startedAtEpochMillis >= 0L) { "زمان شروع معتبر نیست" }
        require(endedAtEpochMillis > startedAtEpochMillis) { "زمان پایان باید بعد از شروع باشد" }
        require(durationSeconds > 0) { "مدت مطالعه باید بیشتر از صفر باشد" }
        val wallSeconds = (endedAtEpochMillis - startedAtEpochMillis) / 1_000L
        require(durationSeconds.toLong() <= wallSeconds) {
            "مدت مطالعه نمی‌تواند از بازهٔ زمانی جلسه بیشتر باشد"
        }
        val dateKey = Instant.ofEpochMilli(startedAtEpochMillis)
            .atZone(zoneId)
            .toLocalDate()
            .toString()
        return StudyRecord(
            id = id,
            subject = normalizedSubject,
            startedAtEpochMillis = startedAtEpochMillis,
            endedAtEpochMillis = endedAtEpochMillis,
            durationSeconds = durationSeconds,
            dateKey = dateKey,
            linkedScheduledSessionId = linkedScheduledSessionId?.takeIf(String::isNotBlank),
        )
    }

    fun elapsedSeconds(startedAtEpochMillis: Long, endedAtEpochMillis: Long): Int {
        require(startedAtEpochMillis >= 0L)
        require(endedAtEpochMillis >= startedAtEpochMillis)
        return ((endedAtEpochMillis - startedAtEpochMillis) / 1_000L)
            .coerceAtMost(Int.MAX_VALUE.toLong())
            .toInt()
    }
}
