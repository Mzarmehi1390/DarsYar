package com.mzarmehi1390.darsyar.core.common.models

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
)
