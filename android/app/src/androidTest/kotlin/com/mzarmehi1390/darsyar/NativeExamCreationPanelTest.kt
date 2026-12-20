package com.mzarmehi1390.darsyar

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsSelected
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
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.onAllNodesWithTag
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

        // Exercise the optional answer-key editor, select one option, and
        // dismiss without saving the draft before creating the exam.
        composeRule.onNode(hasContentDescription("darsyar_exam_answer_key_entry"))
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithText("کلید پاسخ")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodesWithTag("darsyar_answer_key_dialog").assertCountEquals(1)
        val firstAnswerOption = composeRule.onNode(hasContentDescription("سؤال ۱، گزینه الف"))
        firstAnswerOption.performClick()
        firstAnswerOption.assertIsSelected()
        val clipboard = composeRule.activity
            .getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("answer-key", "۲-ب ۳-ج"))
        composeRule.onNode(hasContentDescription("darsyar_answer_key_paste")).performClick()
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithText("۲ سؤال از کلید پر شد.")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNode(hasContentDescription("سؤال ۲، گزینه ب")).assertIsSelected()
        composeRule.onAllNodesWithText("۳ از ۲۰ سؤال دارای کلید پاسخ است.").assertCountEquals(1)
        firstAnswerOption.assertIsSelected()
        composeRule.onNode(hasText("انصراف") and hasClickAction()).performClick()
        composeRule.onNode(hasContentDescription("darsyar_exam_save"))
            .performSemanticsAction(SemanticsActions.OnClick)

        // The list keeps its previous scroll position across the section
        // switch, so the saved-section title may sit outside the viewport.
        // The creation form is composed right now and only leaves the tree
        // once the ViewModel reported a successful save and the screen
        // switched to «آزمون‌های من».
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithContentDescription("darsyar_exam_creation_form")
                .fetchSemanticsNodes()
                .isEmpty()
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

    private companion object {
        const val UI_TIMEOUT_MILLIS = 15_000L
    }
}
