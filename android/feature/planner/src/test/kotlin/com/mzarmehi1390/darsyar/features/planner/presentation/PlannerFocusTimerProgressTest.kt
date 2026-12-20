package com.mzarmehi1390.darsyar.features.planner.presentation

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
}
