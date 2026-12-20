package com.mzarmehi1390.darsyar.features.planner.domain

import com.mzarmehi1390.darsyar.core.common.JalaliDate
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudySession
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

data class StudyWeekIcsExport(
    val fileName: String,
    val content: String,
    val eventCount: Int,
)

/**
 * Builds a standard iCalendar (RFC 5545) file for the planner's visible week.
 *
 * The app stores wall-clock times without a timezone, and exporting must not
 * touch the network. Dates and times are therefore interpreted in a fixed UTC+1
 * fallback offset and written as UTC instants in DTSTART/DTEND. Every property
 * value is escaped, lines are folded at 75 UTF-8 octets and the payload uses
 * CRLF endings so calendar apps import it reliably.
 */
object StudyWeekIcsExporter {
    val FallbackTimeZone: ZoneOffset = ZoneOffset.ofHours(1)

    private val utcTimestamp = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'", Locale.ROOT)
        .withZone(ZoneOffset.UTC)
    private val lineBreak = "\r\n"

    fun fileName(weekStart: LocalDate): String =
        "darsyar-week-${PlannerCalendar.dateKey(PlannerCalendar.startOfWeek(weekStart))}.ics"

    fun export(
        weekStart: LocalDate,
        sessions: Iterable<StudySession>,
        generatedAt: Instant = Instant.now(),
    ): StudyWeekIcsExport {
        val events = eventsForWeek(weekStart, sessions)
        val lines = buildList {
            add("BEGIN:VCALENDAR")
            add("VERSION:2.0")
            add("PRODID:-//DarsYar//Study Planner//FA")
            add("CALSCALE:GREGORIAN")
            add("METHOD:PUBLISH")
            add("X-WR-CALNAME:${escapeText("برنامهٔ مطالعهٔ درس‌یار")}")
            events.forEachIndexed { index, event ->
                val session = event.session
                val title = session.title.trim().ifBlank { "جلسهٔ مطالعه" }
                val subject = session.subject.trim().ifBlank { "عمومی" }
                val startInstant = event.date
                    .atStartOfDay(FallbackTimeZone)
                    .plusMinutes(session.startMinutes.toLong())
                    .toInstant()
                val endInstant = startInstant.plusSeconds(session.durationMinutes * 60L)
                val jalali = JalaliDate.fromGregorian(event.date).toDisplayString()
                val gregorian = PlannerCalendar.dateKey(event.date)
                val localStart = String.format(
                    Locale.ROOT,
                    "%02d:%02d",
                    session.startMinutes / 60,
                    session.startMinutes % 60,
                )
                val description = buildString {
                    append("درس: ")
                    append(subject)
                    append('\n')
                    append("تاریخ شمسی: ")
                    append(PersianDigits.toPersianDigits(jalali))
                    append('\n')
                    append("تاریخ میلادی: ")
                    append(PersianDigits.toPersianDigits(gregorian))
                    append('\n')
                    append("زمان شروع: ")
                    append(PersianDigits.toPersianDigits(localStart))
                    append('\n')
                    append("مدت: ")
                    append(PersianDigits.format(session.durationMinutes))
                    append(" دقیقه")
                }
                add("BEGIN:VEVENT")
                add("UID:${escapeText(uid(session, index))}")
                add("DTSTAMP:${utcTimestamp.format(generatedAt)}")
                add("DTSTART:${utcTimestamp.format(startInstant)}")
                add("DTEND:${utcTimestamp.format(endInstant)}")
                add("SUMMARY:${escapeText(title)}")
                add("CATEGORIES:${escapeText(subject)}")
                add("DESCRIPTION:${escapeText(description)}")
                add("END:VEVENT")
            }
            add("END:VCALENDAR")
        }
        val content = lines
            .flatMap(::foldLine)
            .joinToString(separator = lineBreak, postfix = lineBreak)
        return StudyWeekIcsExport(
            fileName = fileName(weekStart),
            content = content,
            eventCount = events.size,
        )
    }

    private data class WeekEvent(
        val session: StudySession,
        val date: LocalDate,
    )

    private fun eventsForWeek(
        weekStart: LocalDate,
        sessions: Iterable<StudySession>,
    ): List<WeekEvent> {
        val normalizedWeekStart = PlannerCalendar.startOfWeek(weekStart)
        val dateByWeekday = PlannerCalendar.days(normalizedWeekStart)
            .associateBy(PlannerCalendar::weekdayForDate)
        return sessions.mapNotNull { session ->
            val scheduledDate = session.scheduledDate
            val date = if (scheduledDate == null) {
                dateByWeekday[session.weekday]
            } else {
                PlannerCalendar.parseDateKey(scheduledDate)
                    ?.takeIf { PlannerCalendar.isInWeek(it, normalizedWeekStart) }
            } ?: return@mapNotNull null
            if (!hasValidTimeRange(session)) return@mapNotNull null
            WeekEvent(session, date)
        }.sortedWith(
            compareBy<WeekEvent> { it.date }
                .thenBy { it.session.startMinutes }
                .thenBy { it.session.id },
        )
    }

    private fun hasValidTimeRange(session: StudySession): Boolean =
        session.startMinutes in 0 until 24 * 60 &&
            session.durationMinutes > 0 &&
            session.durationMinutes <= 24 * 60 - session.startMinutes

    private fun uid(session: StudySession, index: Int): String {
        val raw = session.id.trim().ifBlank { "session-$index" }
        return "$raw@darsyar"
    }

    private fun escapeText(value: String): String = buildString(value.length) {
        value.forEach { char ->
            when (char) {
                '\\' -> append("\\\\")
                ';' -> append("\\;")
                ',' -> append("\\,")
                '\n' -> append("\\n")
                '\r' -> Unit
                else -> append(char)
            }
        }
    }

    private fun foldLine(line: String): List<String> {
        if (line.toByteArray(Charsets.UTF_8).size <= 75) return listOf(line)
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var bytes = 0
        var index = 0
        while (index < line.length) {
            val codePoint = line.codePointAt(index)
            val chunk = String(Character.toChars(codePoint))
            val chunkBytes = chunk.toByteArray(Charsets.UTF_8).size
            if (bytes + chunkBytes > 75 && current.isNotEmpty()) {
                result += current.toString()
                current.clear()
                current.append(' ')
                bytes = 1
            }
            current.append(chunk)
            bytes += chunkBytes
            index += Character.charCount(codePoint)
        }
        if (current.isNotEmpty()) result += current.toString()
        return result
    }
}
