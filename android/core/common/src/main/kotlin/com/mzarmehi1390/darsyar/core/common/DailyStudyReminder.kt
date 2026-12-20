package com.mzarmehi1390.darsyar.core.common

/**
 * Bounds and default for the learner's optional daily study reminder.
 *
 * Stored as minutes since midnight so preferences, the settings card and the
 * alarm scheduler agree on valid times without parsing display strings.
 */
object DailyStudyReminder {
    const val DEFAULT_MINUTE_OF_DAY = 18 * 60
    const val MIN_MINUTE_OF_DAY = 0
    const val MAX_MINUTE_OF_DAY = 24 * 60 - 1

    fun isValid(minuteOfDay: Int): Boolean = minuteOfDay in MIN_MINUTE_OF_DAY..MAX_MINUTE_OF_DAY

    fun sanitize(minuteOfDay: Int): Int =
        if (isValid(minuteOfDay)) minuteOfDay else DEFAULT_MINUTE_OF_DAY
}
