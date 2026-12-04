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

    fun elapsedSeconds(startedAtEpochMillis: Long, endedAtEpochMillis: Long): Int {
        require(startedAtEpochMillis >= 0L)
        require(endedAtEpochMillis >= startedAtEpochMillis)
        return ((endedAtEpochMillis - startedAtEpochMillis) / 1_000L)
            .coerceAtMost(Int.MAX_VALUE.toLong())
            .toInt()
    }
}
