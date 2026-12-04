package com.mzarmehi1390.darsyar.features.dashboard.domain

import com.mzarmehi1390.darsyar.core.common.models.StudySession
import com.mzarmehi1390.darsyar.core.common.models.StudyTask
import java.time.LocalDate

/** Today's due tasks and planned sessions, with concrete dates taking precedence over weekly recurrence. */
data class DashboardTodaySummary(
    val dueTasks: List<StudyTask>,
    val sessions: List<StudySession>,
) {
    companion object {
        fun from(tasks: Iterable<StudyTask>, sessions: Iterable<StudySession>, date: LocalDate): DashboardTodaySummary {
            val dateKey = date.toString()
            val weekday = date.dayOfWeek.value % 7 // Sunday = 0, matching persisted planner values.
            val dueTasks = tasks.filter { it.dueDate == dateKey }
                .sortedWith(compareBy<StudyTask>({ it.done }, { it.title.lowercase() }))
            val todaySessions = sessions.filter { session ->
                when {
                    session.scheduledDate != null -> session.scheduledDate == dateKey
                    else -> session.weekday == weekday
                }
            }.sortedWith(compareBy<StudySession>({ it.startMinutes }, { it.title.lowercase() }))
            return DashboardTodaySummary(dueTasks, todaySessions)
        }
    }
}
