package com.mzarmehi1390.darsyar.features.statistics.domain

import com.mzarmehi1390.darsyar.core.common.calendar.PlannerCalendar
import com.mzarmehi1390.darsyar.core.common.models.StudySession
import com.mzarmehi1390.darsyar.core.common.models.StudyTask
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class StudyRecordSummary(val dateKey: String, val subject: String, val durationSeconds: Int, val id: String = "", val startedAtEpochMillis: Long = 0L)
data class DailyStudyTotal(val date: LocalDate, val plannedMinutes: Int, val completedMinutes: Int, val actualMinutes: Int = 0, val actualSeconds: Long = 0L)

data class StudyStatistics(
    val weekStart: LocalDate,
    val dailyTotals: List<DailyStudyTotal>,
    val totalPlannedMinutes: Int,
    val totalCompletedMinutes: Int,
    val totalActualStudyMinutes: Int,
    val totalActualStudySeconds: Long = 0L,
    val subjectStudyMinutes: Map<String, Int>,
    val subjectStudySeconds: Map<String, Long> = emptyMap(),
    val completedTaskCount: Int,
    val totalTaskCount: Int,
) {
    val completion: Double
        get() = if (totalPlannedMinutes == 0) 0.0 else totalCompletedMinutes.toDouble() / totalPlannedMinutes
    val taskCompletion: Double
        get() = if (totalTaskCount == 0) 0.0 else completedTaskCount.toDouble() / totalTaskCount

    companion object {
        fun calculate(
            sessions: Iterable<StudySession>,
            tasks: Iterable<StudyTask>,
            anchorDate: LocalDate,
            records: Iterable<StudyRecordSummary> = emptyList(),
        ): StudyStatistics {
            val start = PlannerCalendar.startOfWeek(anchorDate)
            val totals = PlannerCalendar.days(start).map { DailyStudyTotal(it, 0, 0) }.toMutableList()
            sessions.forEach { session ->
                val date = if (session.scheduledDate == null) {
                    runCatching { PlannerCalendar.dateForWeekday(start, session.weekday) }.getOrNull()
                } else PlannerCalendar.parseDateKey(session.scheduledDate)
                val occurrenceDate = date ?: return@forEach
                if (!PlannerCalendar.isInWeek(occurrenceDate, start)) return@forEach
                val index = ChronoUnit.DAYS.between(start, occurrenceDate).toInt()
                val current = totals[index]
                totals[index] = current.copy(
                    plannedMinutes = current.plannedMinutes + session.durationMinutes,
                    completedMinutes = current.completedMinutes + if (session.completed) session.durationMinutes else 0,
                )
            }
            val subjectSeconds = linkedMapOf<String, Long>()
            val dailySeconds = LongArray(7)
            records.forEach { record ->
                val date = PlannerCalendar.parseDateKey(record.dateKey) ?: return@forEach
                if (!PlannerCalendar.isInWeek(date, start) || record.durationSeconds <= 0) return@forEach
                val index = ChronoUnit.DAYS.between(start, date).toInt()
                dailySeconds[index] += record.durationSeconds
                val subject = record.subject.trim().ifBlank { "عمومی" }
                subjectSeconds[subject] = (subjectSeconds[subject] ?: 0L) + record.durationSeconds.toLong()
            }
            dailySeconds.forEachIndexed { index, seconds ->
                totals[index] = totals[index].copy(actualMinutes = seconds.toDisplayMinutes(), actualSeconds = seconds)
            }
            val taskList = tasks.toList()
            return StudyStatistics(
                weekStart = start,
                dailyTotals = totals.toList(),
                totalPlannedMinutes = totals.sumOf(DailyStudyTotal::plannedMinutes),
                totalCompletedMinutes = totals.sumOf(DailyStudyTotal::completedMinutes),
                totalActualStudyMinutes = subjectSeconds.values.sum().toDisplayMinutes(),
                totalActualStudySeconds = subjectSeconds.values.sum(),
                subjectStudyMinutes = subjectSeconds.mapValues { it.value.toDisplayMinutes() }.filterValues { it > 0 },
                subjectStudySeconds = subjectSeconds.toMap(),
                completedTaskCount = taskList.count(StudyTask::done),
                totalTaskCount = taskList.size,
            )
        }
    }
}

private fun Long.toDisplayMinutes(): Int = (this / 60L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
