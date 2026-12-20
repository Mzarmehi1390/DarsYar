package com.mzarmehi1390.darsyar.features.planner.domain

import com.mzarmehi1390.darsyar.core.common.JalaliDate
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudySession
import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyWeekIcsExporterTest {
    private val weekStart = LocalDate.of(2026, 11, 21)
    private val generatedAt = Instant.parse("2026-11-20T10:00:00Z")

    private fun session(
        id: String,
        title: String = "مطالعه",
        subject: String = "ریاضی",
        weekday: Int = 2,
        start: Int = 9 * 60,
        duration: Int = 60,
        date: String? = null,
    ) = StudySession(
        id = id,
        title = title,
        subject = subject,
        weekday = weekday,
        startMinutes = start,
        durationMinutes = duration,
        scheduledDate = date,
    )

    private fun String.unfoldedLines(): List<String> =
        replace("\r\n ", "").split("\r\n").dropLast(1)

    @Test
    fun exportsDatedSessionWithFixedOneHourFallbackTimezoneAndFullDetails() {
        val date = LocalDate.of(2026, 11, 24)
        val export = StudyWeekIcsExporter.export(
            weekStart = weekStart,
            sessions = listOf(
                session(
                    id = "math-1",
                    title = "مطالعه ریاضی",
                    subject = "ریاضی",
                    start = 9 * 60,
                    duration = 90,
                    date = "2026-11-24",
                ),
            ),
            generatedAt = generatedAt,
        )

        assertEquals(1, export.eventCount)
        assertEquals("darsyar-week-2026-11-21.ics", export.fileName)
        assertTrue(export.content.startsWith("BEGIN:VCALENDAR\r\n"))
        assertTrue(export.content.endsWith("END:VCALENDAR\r\n"))

        val lines = export.content.unfoldedLines()
        assertTrue(lines.contains("DTSTAMP:20261120T100000Z"))
        assertTrue(lines.contains("DTSTART:20261124T080000Z"))
        assertTrue(lines.contains("DTEND:20261124T093000Z"))
        assertTrue(lines.contains("SUMMARY:مطالعه ریاضی"))
        assertTrue(lines.contains("CATEGORIES:ریاضی"))
        assertTrue(lines.any { it.startsWith("UID:math-1@darsyar") })

        val description = "DESCRIPTION:" + buildString {
            append("درس: ریاضی\\n")
            append("تاریخ شمسی: ")
            append(PersianDigits.toPersianDigits(JalaliDate.fromGregorian(date).toDisplayString()))
            append("\\n")
            append("تاریخ میلادی: ")
            append(PersianDigits.toPersianDigits("2026-11-24"))
            append("\\n")
            append("زمان شروع: ۰۹:۰۰\\n")
            append("مدت: ۹۰ دقیقه")
        }
        assertTrue(lines.contains(description))
    }

    @Test
    fun exportsOnlyVisibleWeekOccurrencesIncludingLegacyWeekdaySessions() {
        val export = StudyWeekIcsExporter.export(
            weekStart = weekStart,
            sessions = listOf(
                session(
                    id = "selected-saturday",
                    title = "شنبه هفته",
                    weekday = 6,
                    start = 8 * 60,
                    date = "2026-11-21",
                ),
                session(
                    id = "selected-tuesday",
                    title = "سه‌شنبه هفته",
                    weekday = 2,
                    start = 10 * 60,
                    date = "2026-11-24",
                ),
                session(
                    id = "legacy-tuesday",
                    title = "جلسهٔ تکرارشونده",
                    weekday = 2,
                    start = 7 * 60,
                ),
                session(
                    id = "previous-week",
                    title = "هفتهٔ قبل",
                    weekday = 2,
                    start = 9 * 60,
                    date = "2026-11-17",
                ),
                session(
                    id = "malformed-date",
                    title = "تاریخ خراب",
                    weekday = 2,
                    date = "24/11/2026",
                ),
                session(
                    id = "invalid-time",
                    title = "زمان خراب",
                    weekday = 2,
                    start = 23 * 60 + 30,
                    duration = 60,
                    date = "2026-11-25",
                ),
            ),
            generatedAt = generatedAt,
        )

        assertEquals(3, export.eventCount)
        val lines = export.content.unfoldedLines()
        assertTrue(lines.contains("SUMMARY:شنبه هفته"))
        assertTrue(lines.contains("SUMMARY:سه‌شنبه هفته"))
        assertTrue(lines.contains("SUMMARY:جلسهٔ تکرارشونده"))
        assertFalse(export.content.contains("هفتهٔ قبل"))
        assertFalse(export.content.contains("تاریخ خراب"))
        assertFalse(export.content.contains("زمان خراب"))

        val summaries = lines.filter { it.startsWith("SUMMARY:") }
        assertEquals(
            listOf(
                "SUMMARY:شنبه هفته",
                "SUMMARY:جلسهٔ تکرارشونده",
                "SUMMARY:سه‌شنبه هفته",
            ),
            summaries,
        )
        assertTrue(lines.contains("DTSTART:20261124T060000Z"))
        assertTrue(lines.contains("DTSTART:20261124T090000Z"))
    }

    @Test
    fun escapesTextFoldsLongLinesAtUtf8OctetsAndUsesOnlyCrlf() {
        val export = StudyWeekIcsExporter.export(
            weekStart = weekStart,
            sessions = listOf(
                session(
                    id = "line-break",
                    title = "عنوان, تست; با\\خط\nجدید",
                    subject = "درس, ویژه; تست",
                    date = "2026-11-24",
                ),
            ),
            generatedAt = generatedAt,
        )

        val lines = export.content.unfoldedLines()
        assertTrue(lines.contains("SUMMARY:عنوان\\, تست\\; با\\\\خط\\nجدید"))
        assertTrue(lines.contains("CATEGORIES:درس\\, ویژه\\; تست"))
        assertTrue(
            export.content.split("\r\n").dropLast(1)
                .all { it.toByteArray(Charsets.UTF_8).size <= 75 },
        )
        assertTrue(export.content.contains("\r\n "))
        val withoutCrlf = export.content.replace("\r\n", "")
        assertFalse(withoutCrlf.contains('\r'))
        assertFalse(withoutCrlf.contains('\n'))
    }

    @Test
    fun emptyWeekStillProducesValidCalendarAndNormalizedFileName() {
        val export = StudyWeekIcsExporter.export(
            weekStart = LocalDate.of(2026, 11, 25),
            sessions = emptyList(),
            generatedAt = generatedAt,
        )

        assertEquals(0, export.eventCount)
        assertEquals("darsyar-week-2026-11-21.ics", export.fileName)
        assertTrue(export.content.startsWith("BEGIN:VCALENDAR\r\n"))
        assertTrue(export.content.endsWith("END:VCALENDAR\r\n"))
        assertFalse(export.content.contains("BEGIN:VEVENT"))
        assertTrue(export.content.unfoldedLines().contains("VERSION:2.0"))
        assertTrue(export.content.unfoldedLines().contains("PRODID:-//DarsYar//Study Planner//FA"))
    }
}
