package com.mzarmehi1390.darsyar

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertCountEquals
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

        // This scenario validates saving, not the answer-key handoff, so switch
        // that optional follow-up off first.
        composeRule.onNode(hasContentDescription("darsyar_exam_configure_answer_key"))
            .performScrollTo()
            .performClick()
        composeRule.onNode(hasContentDescription("darsyar_exam_save"))
            .performScrollTo()
            .performClick()

        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithContentDescription("darsyar_exam_section_1")
                .fetchSemanticsNodes()
                .singleOrNull()
                ?.config
                ?.getOrNull(SemanticsProperties.Selected) == true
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
        composeRule.onNodeWithTag("darsyar_exams_list", useUnmergedTree = true).performScrollToNode(
            hasContentDescription("darsyar_exam_creation_form"),
        )
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithContentDescription("darsyar_exam_creation_form")
                .fetchSemanticsNodes().isNotEmpty()
        }
    }

    private companion object {
        const val UI_TIMEOUT_MILLIS = 15_000L
    }
}
