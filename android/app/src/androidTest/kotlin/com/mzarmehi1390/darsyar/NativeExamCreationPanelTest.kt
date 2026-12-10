package com.mzarmehi1390.darsyar

import android.content.Context
import android.view.inputmethod.InputMethodManager
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.compose.ui.test.onAllNodesWithTag
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Covers validation and durable creation through the inline exam setup panel. */
@RunWith(AndroidJUnit4::class)
class NativeExamCreationPanelTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun creationPanelValidatesAndPersistsTheSheet() {
        val examName = "Panel-${System.currentTimeMillis()}"
        openExams()

        composeRule.onNode(hasContentDescription("darsyar_exam_save")).assertIsNotEnabled()
        composeRule.onNode(hasContentDescription("darsyar_exam_name")).performTextInput(examName)
        composeRule.onNode(hasContentDescription("darsyar_exam_save")).assertIsEnabled()

        // The soft keyboard stays open after typing and sits over the bottom of
        // the form, so any click near the save button would be delivered to the
        // IME window instead. Dismiss it before touching the lower fields.
        hideKeyboard()

        // This scenario validates saving, not the answer-key handoff, so switch
        // that optional follow-up off first.
        composeRule.onNode(hasContentDescription("darsyar_exam_configure_answer_key"))
            .performScrollTo()
            .performClick()
        composeRule.onNode(hasContentDescription("darsyar_exam_save"))
            .performScrollTo()
            .performClick()

        // The saved-section title only exists once the ViewModel reported a
        // successful save and the screen switched to «آزمون‌های من».
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithText("پاسخ‌برگ‌های ذخیره‌شده")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithTag("darsyar_exams_list", useUnmergedTree = true).performScrollToNode(
            hasContentDescription("darsyar_exam_saved_sheet_$examName"),
        )
        composeRule.onAllNodesWithContentDescription(
            "darsyar_exam_saved_sheet_$examName",
            useUnmergedTree = true,
        ).assertCountEquals(1)
    }

    private fun openExams() {
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodes(hasText("پاسخ‌برگ") and hasClickAction())
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNode(hasText("پاسخ‌برگ") and hasClickAction()).performClick()
        // The screen still shows its loading spinner right after the click, so
        // the list can lag one frame behind; wait for it before scrolling.
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithTag("darsyar_exams_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("darsyar_exams_list", useUnmergedTree = true).performScrollToNode(
            hasContentDescription("darsyar_exam_creation_form"),
        )
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithContentDescription("darsyar_exam_creation_form")
                .fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun hideKeyboard() {
        composeRule.runOnUiThread {
            val window = composeRule.activity.window
            val imm =
                window.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(window.decorView.windowToken, 0)
        }
        composeRule.waitForIdle()
    }

    private companion object {
        const val UI_TIMEOUT_MILLIS = 15_000L
    }
}
