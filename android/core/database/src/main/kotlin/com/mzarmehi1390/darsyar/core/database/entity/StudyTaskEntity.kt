package com.mzarmehi1390.darsyar.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_tasks")
data class StudyTaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subject: String,
    val isDone: Boolean,
    /** ISO-8601 local calendar date (yyyy-MM-dd), null for unscheduled tasks. */
    val dueDate: String?,
    @ColumnInfo(defaultValue = "NULL")
    val reminderDaysBefore: Int? = null,
    @ColumnInfo(defaultValue = "'normal'")
    val priority: String = "normal",
    @ColumnInfo(defaultValue = "''")
    val tags: String = "",
    @ColumnInfo(defaultValue = "540")
    val reminderMinuteOfDay: Int = 540,
)
