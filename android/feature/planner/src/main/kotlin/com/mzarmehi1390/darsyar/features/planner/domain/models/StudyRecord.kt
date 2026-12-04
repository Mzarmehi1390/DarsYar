package com.mzarmehi1390.darsyar.features.planner.domain.models

/** Persisted evidence of time actually spent studying, not a planned calendar slot. */
data class StudyRecord(
    val id: String,
    val subject: String,
    val startedAtEpochMillis: Long,
    val endedAtEpochMillis: Long,
    val durationSeconds: Int,
    val dateKey: String,
    val linkedScheduledSessionId: String? = null,
)
