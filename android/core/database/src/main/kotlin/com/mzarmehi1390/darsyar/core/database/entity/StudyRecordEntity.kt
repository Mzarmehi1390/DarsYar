package com.mzarmehi1390.darsyar.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** A completed, real study interval. Planned calendar entries live in study_sessions. */
@Entity(
    tableName = "study_records",
    indices = [
        Index(value = ["startedAtEpochMillis"]),
        Index(value = ["dateKey"]),
        Index(value = ["subject", "startedAtEpochMillis"]),
    ],
)
data class StudyRecordEntity(
    @PrimaryKey val id: String,
    val subject: String,
    val startedAtEpochMillis: Long,
    val endedAtEpochMillis: Long,
    val durationSeconds: Int,
    /** Local ISO date (yyyy-MM-dd) at the start of the recorded interval. */
    val dateKey: String,
    val linkedScheduledSessionId: String?,
)
