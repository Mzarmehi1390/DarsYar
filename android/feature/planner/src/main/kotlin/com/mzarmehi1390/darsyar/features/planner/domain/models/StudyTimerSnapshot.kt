package com.mzarmehi1390.darsyar.features.planner.domain.models

/**
 * Persistable focus-timer snapshot. A running timer is represented by an
 * absolute deadline; remainingSeconds is the last durable checkpoint.
 */
data class StudyTimerSnapshot(
    val durationSeconds: Int = 1_500,
    val remainingSeconds: Int = 1_500,
    val deadlineEpochMillis: Long? = null,
    val startedAtEpochMillis: Long? = null,
    val subject: String = "",
    val isPaused: Boolean = true,
)
