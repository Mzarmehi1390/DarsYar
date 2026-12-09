package com.mzarmehi1390.darsyar

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Covers the active-exam dialog and its durable paused snapshot inside the app
 * process: the paused timer is shown, "save and exit" keeps the exam active with
 * its remaining time, and recreating the Activity renders the same timer again.
 *
 * The exam is seeded through the debug-only EmulatorStateSeedReceiver because
 * the creation dialog's IME and touch path is not what this test is about.
 */
@RunWith(AndroidJUnit4::class)
class NativeExamSessionRecoveryTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun pausedExamKeepsItsRemainingTimeAfterSaveAndExitAndRecreation() {
        openExams()
        seedPausedExam(name = "Session-${System.currentTimeMillis()}", remainingSeconds = 20 * 60)

        // The active-exam card, not an automatic dialog, is the entry point: the
        // app must not start a countdown before the user opens the exam.
        waitForDescription("darsyar_active_exam_card")
        openActiveExam()
        assertTimerShowsPersistedRemainingTime()

        composeRule.onNode(hasText("ذخیره و خروج") and hasClickAction()).performClick()
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithContentDescription("darsyar_exam_timer")
                .fetchSemanticsNodes().isEmpty()
        }

        // Recreating the Activity rebuilds the ViewModel from persisted Room state.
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
        // The seeding receiver finishes its Room writes asynchronously. An ordered
        // broadcast completes only after its pending result is finished, so the
        // test cannot open the exam while the paused snapshot is still missing.
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val output = instrumentation.uiAutomation.executeShellCommand(
            "am broadcast --ordered -a $SEED_ACTION -n $SEED_COMPONENT " +
                "--es $SEED_EXTRA_NAME $name --ei $SEED_EXTRA_REMAINING $remainingSeconds",
        ).use { descriptor ->
            java.io.FileInputStream(descriptor.fileDescriptor).bufferedReader().use { it.readText() }
        }
        check(output.contains("Broadcast completed")) {
            "The debug seeding broadcast did not complete: $output"
        }
    }

    private fun openExams() {
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodes(hasText("پاسخ‌برگ") and hasClickAction())
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNode(hasText("پاسخ‌برگ") and hasClickAction()).performClick()
        waitForDescription("darsyar_exam_create")
    }

    private fun waitForDescription(value: String) {
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithContentDescription(value).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private companion object {
        const val SEED_ACTION = "com.mzarmehi1390.darsyar.action.SEED_ACTIVE_EXAM"
        const val SEED_COMPONENT =
            "com.mzarmehi1390.darsyar/com.mzarmehi1390.darsyar.debug.EmulatorStateSeedReceiver"
        const val SEED_EXTRA_NAME = "exam_name"
        const val SEED_EXTRA_REMAINING = "remaining_seconds"
        const val EXPECTED_REMAINING_TIME = "20:00"
        const val UI_TIMEOUT_MILLIS = 15_000L
    }
}
