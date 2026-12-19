package com.mzarmehi1390.darsyar

import android.content.Intent
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Covers answer entry in the inline exam-taking screen: tapping the selected
 * option again clears that question's answer instead of leaving it stuck.
 *
 * The exam is seeded through the debug-only EmulatorStateSeedReceiver so the
 * check stays focused on entry and does not depend on form input.
 */
@RunWith(AndroidJUnit4::class)
class NativeExamAnswerToggleTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun tappingTheSelectedOptionAgainClearsTheAnswer() {
        openExams()
        val examName = "Answer-${System.currentTimeMillis()}"
        seedPausedExam(name = examName, remainingSeconds = 20 * 60)

        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithText(examName).fetchSemanticsNodes().isNotEmpty()
        }
        openActiveExam()

        val option = composeRule.onNode(
            hasContentDescription("سؤال ۱، گزینه ۱", substring = true),
        )
        option.performClick()
        option.assertIsSelected()

        option.performClick()
        option.assertIsNotSelected()
    }

    private fun seedPausedExam(name: String, remainingSeconds: Int) {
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

    private fun openActiveExam() {
        composeRule.onNode(hasContentDescription("darsyar_active_exam_resume")).performClick()
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodes(hasContentDescription("darsyar_exam_timer"))
                .fetchSemanticsNodes().isNotEmpty()
        }
    }

    private companion object {
        const val SEED_ACTION = "com.mzarmehi1390.darsyar.action.SEED_ACTIVE_EXAM"
        const val SEED_RECEIVER = "com.mzarmehi1390.darsyar.debug.EmulatorStateSeedReceiver"
        const val SEED_EXTRA_NAME = "exam_name"
        const val SEED_EXTRA_REMAINING = "remaining_seconds"
        const val UI_TIMEOUT_MILLIS = 15_000L
    }
}
