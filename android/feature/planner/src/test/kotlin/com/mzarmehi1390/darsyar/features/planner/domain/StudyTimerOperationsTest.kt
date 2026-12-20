package com.mzarmehi1390.darsyar.features.planner.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyTimerOperationsTest {
    @Test
    fun startsWithDeadlineAndFullDuration() {
        val state = StudyTimerOperations.start(1_500, 10_000L)
        assertEquals(1_500, state.remainingSeconds)
        assertEquals(1_510_000L, state.deadlineEpochMillis)
        assertTrue(state.isRunning)
    }

    @Test
    fun refreshUsesDeadlineAndRoundsPartialSecondUp() {
        val state = StudyTimerOperations.start(60, 10_000L)
        assertEquals(60, StudyTimerOperations.refresh(state, 10_001L).remainingSeconds)
        assertEquals(59, StudyTimerOperations.refresh(state, 11_001L).remainingSeconds)
    }

    @Test
    fun refreshCompletesAndClearsDeadline() {
        val state = StudyTimerOperations.start(60, 10_000L)
        val complete = StudyTimerOperations.refresh(state, 70_000L)
        assertEquals(0, complete.remainingSeconds)
        assertNull(complete.deadlineEpochMillis)
        assertFalse(complete.isRunning)
        assertTrue(complete.isComplete)
    }

    @Test
    fun pauseFreezesRemainingTimeAndResumeCreatesNewDeadline() {
        val running = StudyTimerOperations.start(120, 10_000L)
        val paused = StudyTimerOperations.pause(running, 40_000L)
        assertEquals(90, paused.remainingSeconds)
        assertNull(paused.deadlineEpochMillis)
        assertFalse(paused.isRunning)

        val resumed = StudyTimerOperations.resume(paused, 100_000L)
        assertEquals(190_000L, resumed.deadlineEpochMillis)
        assertTrue(resumed.isRunning)
    }

    @Test
    fun pausingImmediatelyKeepsTheSessionResumableAndLocksItsSettings() {
        val started = StudyTimerOperations.start(1_500, 10_000L)
        val paused = StudyTimerOperations.pause(started, 10_000L)

        assertTrue(paused.hasStarted)
        assertFalse(paused.isRunning)
        assertEquals(1_500, paused.remainingSeconds)

        val resumed = StudyTimerOperations.resume(paused, 20_000L)
        assertTrue(resumed.hasStarted)
        assertTrue(resumed.isRunning)
        assertEquals(1_520_000L, resumed.deadlineEpochMillis)
    }

    @Test
    fun resettingTimerClearsStartedState() {
        assertFalse(StudyTimerOperations.reset().hasStarted)
    }

    @Test
    fun refreshingPausedTimerDoesNotChangeIt() {
        val paused = StudyTimerState(durationSeconds = 600, remainingSeconds = 240)
        assertEquals(paused, StudyTimerOperations.refresh(paused, 9_999_999L))
    }

    @Test
    fun cannotResumeCompletedTimer() {
        val complete = StudyTimerOperations.refresh(
            StudyTimerOperations.start(60, 0L),
            60_000L,
        )
        assertEquals(complete, StudyTimerOperations.resume(complete, 90_000L))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDurationBelowOneMinute() {
        StudyTimerOperations.start(59, 0L)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDurationAboveEightHours() {
        StudyTimerOperations.start(StudyTimerState.MAX_DURATION_SECONDS + 1, 0L)
    }

    @Test
    fun focusTimerStartsInFocusPhase() {
        val state = StudyTimerOperations.start(60, 10_000L)
        assertEquals(StudyTimerPhase.Focus, state.phase)
        assertFalse(state.isBreak)
        assertTrue(state.hasStarted)
    }

    @Test
    fun startingBreakUsesBreakMinutesAndMarksBreakPhase() {
        val state = StudyTimerOperations.startBreak(5, 10_000L)
        assertEquals(300, state.durationSeconds)
        assertEquals(300, state.remainingSeconds)
        assertEquals(310_000L, state.deadlineEpochMillis)
        assertEquals(StudyTimerPhase.Break, state.phase)
        assertTrue(state.isBreak)
        assertTrue(state.isRunning)
        assertTrue(state.hasStarted)
    }

    @Test
    fun breakSettingsSanitizeKeepsValidMinutesAndFallsBackToDefault() {
        assertEquals(15, FocusBreakSettings.sanitize(15))
        assertEquals(FocusBreakSettings.DEFAULT_BREAK_MINUTES, FocusBreakSettings.sanitize(0))
        assertEquals(FocusBreakSettings.DEFAULT_BREAK_MINUTES, FocusBreakSettings.sanitize(31))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsBreakAboveThirtyMinutes() {
        StudyTimerOperations.startBreak(FocusBreakSettings.MAX_BREAK_MINUTES + 1, 0L)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsBreakBelowOneMinute() {
        StudyTimerOperations.startBreak(0, 0L)
    }
}
