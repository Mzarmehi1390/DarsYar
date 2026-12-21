package com.mzarmehi1390.darsyar.features.planner.presentation

import com.mzarmehi1390.darsyar.features.planner.domain.StudyTimerState
import org.junit.Assert.assertEquals
import org.junit.Test

class PlannerFocusTimerProgressTest {
    @Test
    fun progressGrowsWithElapsedTimeAndStaysBounded() {
        assertEquals(0f, focusTimerProgress(1500, 1500), 0.0001f)
        assertEquals(0.5f, focusTimerProgress(1500, 750), 0.0001f)
        assertEquals(1f, focusTimerProgress(1500, 0), 0.0001f)
    }

    @Test
    fun progressStaysSafeForIdleOrOutOfRangeSnapshots() {
        assertEquals(0f, focusTimerProgress(0, 0), 0.0001f)
        assertEquals(0f, focusTimerProgress(1500, 2000), 0.0001f)
        assertEquals(1f, focusTimerProgress(1500, -10), 0.0001f)
    }

    @Test
    fun idleTimerImmediatelyShowsTheSelectedFocusDuration() {
        assertEquals("۹۰:۰۰", focusTimerText(StudyTimerState(), selectedFocusMinutes = 90))
    }

    @Test
    fun startedTimerShowsItsRemainingTimeInsteadOfTheSelectedDuration() {
        val timer = StudyTimerState(
            durationSeconds = 60 * 60,
            remainingSeconds = 17 * 60 + 9,
            deadlineEpochMillis = 60_000L,
            isRunning = true,
            hasStarted = true,
        )

        assertEquals("۱۷:۰۹", focusTimerText(timer, selectedFocusMinutes = 90))
    }
}
