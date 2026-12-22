package com.mzarmehi1390.darsyar.core.common

/**
 * Bounds and default for the learner's weekly study-minutes goal.
 *
 * Shared by preferences and reporting so the stored value, editor validation
 * and dashboard summary never drift apart.
 */
object WeeklyStudyGoal {
    const val DEFAULT_MINUTES = 600
    const val MIN_MINUTES = 30
    const val MAX_MINUTES = 7 * 24 * 60

    fun isValid(minutes: Int): Boolean = minutes in MIN_MINUTES..MAX_MINUTES

    fun sanitize(minutes: Int): Int = if (isValid(minutes)) minutes else DEFAULT_MINUTES
}
