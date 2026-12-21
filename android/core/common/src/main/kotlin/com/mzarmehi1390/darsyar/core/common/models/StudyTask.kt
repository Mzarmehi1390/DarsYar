package com.mzarmehi1390.darsyar.core.common.models

import com.mzarmehi1390.darsyar.core.common.TaskPriority
import com.mzarmehi1390.darsyar.core.common.TaskReminder

/** Immutable study task contract shared across application features. */
data class StudyTask(
    val id: String,
    val title: String,
    val subject: String,
    val done: Boolean = false,
    /** ISO local calendar date (yyyy-MM-dd), null when unscheduled. */
    val dueDate: String? = null,
    /** Days before [dueDate] to remind the learner, null when reminders are off. */
    val reminderDaysBefore: Int? = null,
    val priority: TaskPriority = TaskPriority.Normal,
    /** Optional short labels used to filter tasks in the planner. */
    val tags: List<String> = emptyList(),
    /** Local minute of day for the optional reminder; defaults to 09:00. */
    val reminderMinuteOfDay: Int = TaskReminder.DEFAULT_MINUTE_OF_DAY,
)
