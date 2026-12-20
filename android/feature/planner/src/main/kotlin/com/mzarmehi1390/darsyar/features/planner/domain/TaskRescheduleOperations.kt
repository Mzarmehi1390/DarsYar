package com.mzarmehi1390.darsyar.features.planner.domain

import com.mzarmehi1390.darsyar.core.common.TaskReminder
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTask
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class TaskRescheduleTarget(val label: String) {
    Tomorrow("فردا"),
    NextWeek("هفتهٔ بعد"),
}

object TaskRescheduleOperations {
    /** Moves the due date and keeps any reminder valid for the new date. */
    fun reschedule(
        task: StudyTask,
        target: TaskRescheduleTarget,
        today: LocalDate,
    ): StudyTask {
        val newDueDate = when (target) {
            TaskRescheduleTarget.Tomorrow -> today.plusDays(1)
            TaskRescheduleTarget.NextWeek -> today.plusDays(7)
        }
        val adjustedReminder = task.reminderDaysBefore?.let { daysBefore ->
            val daysUntilDue = ChronoUnit.DAYS.between(today, newDueDate)
                .toInt()
                .coerceAtLeast(TaskReminder.MIN_DAYS_BEFORE)
            daysBefore
                .coerceAtMost(daysUntilDue)
                .coerceAtLeast(TaskReminder.MIN_DAYS_BEFORE)
        }
        return task.copy(
            dueDate = PlannerCalendar.dateKey(newDueDate),
            reminderDaysBefore = adjustedReminder,
        )
    }
}
