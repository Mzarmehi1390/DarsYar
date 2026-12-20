package com.mzarmehi1390.darsyar.features.planner.domain

/**
 * Durable focus-timer snapshot. A running timer is represented by an absolute
 * deadline, so process death and device sleep do not pause its clock.
 */
enum class StudyTimerPhase {
    Focus,
    Break,
}

data class FocusBreakSettings(
    val enabled: Boolean = false,
    val breakMinutes: Int = DEFAULT_BREAK_MINUTES,
) {
    companion object {
        const val DEFAULT_BREAK_MINUTES = 5
        const val MIN_BREAK_MINUTES = 1
        const val MAX_BREAK_MINUTES = 30
        val breakMinuteChoices: List<Int> = listOf(5, 10, 15)

        fun sanitize(minutes: Int): Int =
            if (minutes in MIN_BREAK_MINUTES..MAX_BREAK_MINUTES) {
                minutes
            } else {
                DEFAULT_BREAK_MINUTES
            }
    }
}

data class StudyTimerState(
    val durationSeconds: Int = DEFAULT_DURATION_SECONDS,
    val remainingSeconds: Int = DEFAULT_DURATION_SECONDS,
    val deadlineEpochMillis: Long? = null,
    val isRunning: Boolean = false,
    /** True after start until the timer is explicitly reset or its record is finalized. */
    val hasStarted: Boolean = false,
    val phase: StudyTimerPhase = StudyTimerPhase.Focus,
) {
    val elapsedSeconds: Int
        get() = (durationSeconds - remainingSeconds).coerceAtLeast(0)

    val isComplete: Boolean
        get() = remainingSeconds == 0

    val isBreak: Boolean
        get() = phase == StudyTimerPhase.Break

    companion object {
        const val DEFAULT_DURATION_SECONDS = 25 * 60
        const val MIN_DURATION_SECONDS = 60
        const val MAX_DURATION_SECONDS = 8 * 60 * 60
    }
}

/** Pure timer transitions; callers persist each returned snapshot. */
object StudyTimerOperations {
    fun start(durationSeconds: Int, nowEpochMillis: Long): StudyTimerState {
        require(durationSeconds in StudyTimerState.MIN_DURATION_SECONDS..StudyTimerState.MAX_DURATION_SECONDS) {
            "مدت تایمر باید بین ۱ دقیقه تا ۸ ساعت باشد"
        }
        require(nowEpochMillis >= 0) { "زمان شروع معتبر نیست" }
        return StudyTimerState(
            durationSeconds = durationSeconds,
            remainingSeconds = durationSeconds,
            deadlineEpochMillis = nowEpochMillis + durationSeconds * 1_000L,
            isRunning = true,
            hasStarted = true,
        )
    }

    fun startBreak(breakMinutes: Int, nowEpochMillis: Long): StudyTimerState {
        require(breakMinutes in FocusBreakSettings.MIN_BREAK_MINUTES..FocusBreakSettings.MAX_BREAK_MINUTES) {
            "مدت استراحت باید بین ۱ تا ۳۰ دقیقه باشد"
        }
        return start(breakMinutes * 60, nowEpochMillis).copy(phase = StudyTimerPhase.Break)
    }

    /** Reconciles a running snapshot against wall-clock time after app resume. */
    fun refresh(state: StudyTimerState, nowEpochMillis: Long): StudyTimerState {
        if (!state.isRunning) return state
        val deadline = requireNotNull(state.deadlineEpochMillis) {
            "تایمر فعال باید زمان پایان داشته باشد"
        }
        val remaining = ((deadline - nowEpochMillis).coerceAtLeast(0L) + 999L)
            .div(1_000L)
            .toInt()
            .coerceAtMost(state.durationSeconds)
        return state.copy(
            remainingSeconds = remaining,
            deadlineEpochMillis = if (remaining == 0) null else deadline,
            isRunning = remaining > 0,
        )
    }

    fun pause(state: StudyTimerState, nowEpochMillis: Long): StudyTimerState {
        val current = refresh(state, nowEpochMillis)
        if (!current.isRunning) return current
        return current.copy(deadlineEpochMillis = null, isRunning = false)
    }

    fun resume(state: StudyTimerState, nowEpochMillis: Long): StudyTimerState {
        require(nowEpochMillis >= 0) { "زمان شروع معتبر نیست" }
        val current = refresh(state, nowEpochMillis)
        if (current.isRunning || current.isComplete) return current
        return current.copy(
            deadlineEpochMillis = nowEpochMillis + current.remainingSeconds * 1_000L,
            isRunning = true,
        )
    }

    fun reset(): StudyTimerState = StudyTimerState()
}
