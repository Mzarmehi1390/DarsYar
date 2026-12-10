package com.mzarmehi1390.darsyar

import android.content.Intent
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Covers the inline exam-taking screen and its durable paused snapshot inside
 * the app process: returning to the answer sheet keeps the remaining time, and
 * recreating the Activity renders that same timer again.
 *
 * The exam is seeded through the debug-only EmulatorStateSeedReceiver because
 * form-entry behavior is outside this timer-persistence test.
 */
@RunWith(AndroidJUnit4::class)
class NativeExamSessionRecoveryTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun pausedExamKeepsItsRemainingTimeAfterReturningAndRecreation() {
        openExams()
        val examName = "Session-${System.currentTimeMillis()}"
        seedPausedExam(name = examName, remainingSeconds = 20 * 60)

        // The sheet is the receiver's last write, so seeing it proves the
        // selection and its paused timer are already durable.
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithText(examName).fetchSemanticsNodes().isNotEmpty()
        }
        openActiveExam()
        assertTimerShowsPersistedRemainingTime()

        composeRule.onNode(hasContentDescription("بازگشت به پاسخ‌برگ")).performClick()
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithContentDescription("darsyar_exam_timer")
                .fetchSemanticsNodes().isEmpty()
        }

        // The back action pauses the timer and preserves the exam in Room.
        // Recreating the Activity rebuilds the ViewModel from persisted state.
        composeRule.activityRule.scenario.recreate()

        openExams()
        waitForDescription("darsyar_active_exam_card")
        openActiveExam()
        assertTimerShowsPersistedRemainingTime()
    }

    private fun openActiveExam() {
        composeRule.onNode(hasContentDescription("darsyar_active_exam_resume")).performClick()
        waitForDescription("darsyar_exam_timer")
    }

    private fun assertTimerShowsPersistedRemainingTime() {
        val timerText = composeRule.onNode(hasContentDescription("darsyar_exam_timer"))
            .fetchSemanticsNode()
            .config
            .getOrNull(SemanticsProperties.Text)
            ?.joinToString(" ") { it.text }
        checkNotNull(timerText) { "The active-exam timer did not expose any text." }
        check(timerText.contains(EXPECTED_REMAINING_TIME)) {
            "The active-exam timer showed \"$timerText\" instead of the persisted " +
                "$EXPECTED_REMAINING_TIME."
        }
    }

    private fun seedPausedExam(name: String, remainingSeconds: Int) {
        // The receiver stores the selection and its paused timer in one app-state
        // row, so the active-exam card only appears once the timer is durable.
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.sendBroadcast(
            Intent(SEED_ACTION)
                .setClassName(context.packageName, SEED_RECEIVER)
                .putExtra(SEED_EXTRA_NAME, name)
                .putExtra(SEED_EXTRA_REMAINING, remainingSeconds),
        )
    }

    private fun openExams() {
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodes(hasText("پاسخ‌برگ") and hasClickAction())
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNode(hasText("پاسخ‌برگ") and hasClickAction()).performClick()
        // The list is present on every section, so it is the reliable ready
        // signal when an active exam sits above the creation card.
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithTag("darsyar_exams_list").fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun waitForDescription(value: String) {
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithContentDescription(value).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private companion object {
        const val SEED_ACTION = "com.mzarmehi1390.darsyar.action.SEED_ACTIVE_EXAM"
        const val SEED_RECEIVER = "com.mzarmehi1390.darsyar.debug.EmulatorStateSeedReceiver"
        const val SEED_EXTRA_NAME = "exam_name"
        const val SEED_EXTRA_REMAINING = "remaining_seconds"
        const val EXPECTED_REMAINING_TIME = "20:00"
        const val UI_TIMEOUT_MILLIS = 15_000L
    }
}
