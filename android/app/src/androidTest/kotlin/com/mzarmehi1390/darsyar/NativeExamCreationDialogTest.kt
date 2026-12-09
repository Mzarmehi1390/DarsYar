package com.mzarmehi1390.darsyar

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Covers the exam-creation dialog inside the app process: the validation gate
 * keeps Save disabled until the form is valid, activating it closes the dialog,
 * and the saved sheet is listed from durable state.
 */
@RunWith(AndroidJUnit4::class)
class NativeExamCreationDialogTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun creationDialogValidatesEnablesAndPersistsTheSheet() {
        val examName = "Dialog-${System.currentTimeMillis()}"
        openExams()

        composeRule.onNode(hasContentDescription("darsyar_exam_create")).performClick()
        waitForDescription("darsyar_exam_creation_dialog")

        // A blank name must not be submittable.
        composeRule.onNode(hasContentDescription("darsyar_exam_save")).assertIsNotEnabled()

        composeRule.onNode(hasContentDescription("darsyar_exam_name")).performTextInput(examName)
        composeRule.onNode(hasContentDescription("darsyar_exam_save")).assertIsEnabled()

        // This scenario validates saving, not the answer-key handoff, so the
        // optional answer-key step is switched off first.
        composeRule.onNode(hasContentDescription("darsyar_exam_configure_answer_key"))
            .performScrollTo()
            .performClick()
        composeRule.onNode(hasContentDescription("darsyar_exam_save")).performClick()

        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithContentDescription("darsyar_exam_creation_dialog")
                .fetchSemanticsNodes().isEmpty()
        }
        // The sheet must be listed from durable state, not from dialog state.
        composeRule.onNodeWithTag("darsyar_exams_list").performScrollToNode(
            hasContentDescription("darsyar_exam_saved_sheet_$examName"),
        )
        composeRule.onNode(hasContentDescription("darsyar_exam_saved_sheet_$examName"))
            .assertExists()
    }

    private fun openExams() {
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodes(hasText("پاسخ‌برگ") and hasClickAction())
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNode(hasText("پاسخ‌برگ") and hasClickAction()).performClick()
        // Creation lives inside the page, below the active-exam card.
        composeRule.onNodeWithTag("darsyar_exams_list").performScrollToNode(
            hasContentDescription("darsyar_exam_create"),
        )
        waitForDescription("darsyar_exam_create")
    }

    private fun waitForDescription(value: String) {
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithContentDescription(value).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private companion object {
        const val UI_TIMEOUT_MILLIS = 15_000L
    }
}
