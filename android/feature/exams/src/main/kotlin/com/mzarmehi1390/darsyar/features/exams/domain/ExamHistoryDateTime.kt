package com.mzarmehi1390.darsyar.features.exams.domain

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId

/** Parses timestamps accepted by Flutter's DateTime.parse, including offsets and local ISO values. */
object ExamHistoryDateTime {
    fun parseInstant(
        value: String,
        localZone: ZoneId = ZoneId.systemDefault(),
    ): Instant? {
        if (value.isBlank()) return null
        return runCatching { Instant.parse(value) }.getOrNull()
            ?: runCatching { OffsetDateTime.parse(value).toInstant() }.getOrNull()
            ?: runCatching { LocalDateTime.parse(value).atZone(localZone).toInstant() }.getOrNull()
            ?: runCatching { LocalDate.parse(value).atStartOfDay(localZone).toInstant() }.getOrNull()
    }
}
