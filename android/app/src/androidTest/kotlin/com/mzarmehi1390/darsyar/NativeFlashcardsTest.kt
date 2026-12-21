package com.mzarmehi1390.darsyar

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NativeFlashcardsTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun createDeckAddCardRevealAndMarkKnownUpdatesDeckProgress() {
        val subject = "فلش ${System.currentTimeMillis() % 100_000}"
        waitForNavigation()
        composeRule.onNodeWithTag("darsyar_dashboard_scroll_container")
            .performScrollToNode(hasText("فلش‌کارت‌ها"))
        composeRule.onNode(hasText("فلش‌کارت‌ها") and hasClickAction()).performClick()
        waitForTag("darsyar_flashcards_screen")

        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            val empty = composeRule.onAllNodesWithTag("darsyar_flashcards_empty")
                .fetchSemanticsNodes().isNotEmpty()
            val list = composeRule.onAllNodesWithTag("darsyar_flashcard_decks")
                .fetchSemanticsNodes().isNotEmpty()
            empty || list
        }
        val createDescription = if (
            composeRule.onAllNodesWithTag("darsyar_flashcards_empty")
                .fetchSemanticsNodes().isNotEmpty()
        ) {
            "darsyar_flashcard_create_first_deck"
        } else {
            "darsyar_flashcard_new_deck"
        }
        composeRule.onNode(hasContentDescription(createDescription)).performClick()
        waitForTag("darsyar_flashcard_new_deck_dialog")
        composeRule.onNode(hasContentDescription("darsyar_flashcard_deck_subject"))
            .performTextInput(subject)
        composeRule.onNode(hasContentDescription("darsyar_flashcard_save_deck")).performClick()
        waitForTagGone("darsyar_flashcard_new_deck_dialog")
        waitForContentDescription("دستهٔ $subject")

        composeRule.onNode(hasContentDescription("دستهٔ $subject")).performClick()
        waitForTag("darsyar_flashcard_review")
        waitForTag("darsyar_flashcard_deck_empty")
        composeRule.onNode(hasContentDescription("darsyar_flashcard_add_card")).performClick()
        waitForTag("darsyar_flashcard_add_card_dialog")
        composeRule.onNode(hasContentDescription("darsyar_flashcard_question"))
            .performTextInput("پایتخت ایران؟")
        composeRule.onNode(hasContentDescription("darsyar_flashcard_answer"))
            .performTextInput("تهران")
        composeRule.onNode(hasContentDescription("darsyar_flashcard_save_card")).performClick()
        waitForTagGone("darsyar_flashcard_add_card_dialog")
        waitForText("پایتخت ایران؟")

        composeRule.onNode(hasContentDescription("darsyar_flashcard_reveal")).performClick()
        waitForText("تهران")
        composeRule.onNode(hasText("بلدم") and hasClickAction()).performClick()
        waitForText("مرور این دسته تمام شد")

        composeRule.onNodeWithTag("darsyar_flashcard_review")
            .performScrollToNode(hasContentDescription("darsyar_flashcard_back_to_decks"))
        composeRule.onNode(hasContentDescription("darsyar_flashcard_back_to_decks")).performClick()
        waitForTag("darsyar_flashcard_decks")
        composeRule.onAllNodesWithContentDescription("دستهٔ $subject", useUnmergedTree = true)
            .assertCountEquals(1)
    }

    @Test
    fun bulkEntryPreviewsRemovesOneCardAndSavesRemainingDuplicatesInOrder() {
        val subject = "گروهی ${System.currentTimeMillis() % 100_000}"
        waitForNavigation()
        composeRule.onNodeWithTag("darsyar_dashboard_scroll_container")
            .performScrollToNode(hasText("فلش‌کارت‌ها"))
        composeRule.onNode(hasText("فلش‌کارت‌ها") and hasClickAction()).performClick()
        waitForTag("darsyar_flashcards_screen")
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithTag("darsyar_flashcards_empty")
                .fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithTag("darsyar_flashcard_decks")
                    .fetchSemanticsNodes().isNotEmpty()
        }
        val createDescription = if (
            composeRule.onAllNodesWithTag("darsyar_flashcards_empty")
                .fetchSemanticsNodes().isNotEmpty()
        ) {
            "darsyar_flashcard_create_first_deck"
        } else {
            "darsyar_flashcard_new_deck"
        }
        composeRule.onNode(hasContentDescription(createDescription)).performClick()
        waitForTag("darsyar_flashcard_new_deck_dialog")
        composeRule.onNode(hasContentDescription("darsyar_flashcard_deck_subject"))
            .performTextInput(subject)
        composeRule.onNode(hasContentDescription("darsyar_flashcard_save_deck")).performClick()
        waitForTagGone("darsyar_flashcard_new_deck_dialog")
        waitForContentDescription("دستهٔ $subject")
        composeRule.onNode(hasContentDescription("دستهٔ $subject")).performClick()
        waitForTag("darsyar_flashcard_review")
        waitForTag("darsyar_flashcard_deck_empty")

        composeRule.onNode(hasContentDescription("darsyar_flashcard_bulk_add_cards")).performClick()
        waitForTag("darsyar_flashcard_bulk_add_dialog")
        composeRule.onNode(hasContentDescription("darsyar_flashcard_bulk_input")).performTextInput(
            "اول | پاسخ اول\nنامعتبر\nدوم — پاسخ دوم\nتکراری | جواب\n" +
                "تکراری | جواب\n | خالی\nپرسش | ",
        )
        composeRule.onNode(hasContentDescription("darsyar_flashcard_bulk_preview_button")).performClick()
        waitForTag("darsyar_flashcard_bulk_preview")
        val preview = composeRule.onNodeWithTag("darsyar_flashcard_bulk_preview")
        preview.performScrollToNode(hasText("خط ۴"))
        composeRule.onAllNodesWithTag("darsyar_flashcard_bulk_remove_line_4")
            .assertCountEquals(1)
        waitForText("پرسش: تکراری")
        preview.performScrollToNode(hasText("خط ۵"))
        composeRule.onAllNodesWithTag("darsyar_flashcard_bulk_remove_line_5")
            .assertCountEquals(1)
        waitForText("پرسش: تکراری")
        preview.performScrollToNode(hasText("خط ۳"))
        composeRule.onNodeWithTag("darsyar_flashcard_bulk_remove_line_3").performClick()
        preview.performScrollToNode(hasText("خط ۵"))
        composeRule.onAllNodesWithTag("darsyar_flashcard_bulk_remove_line_5")
            .assertCountEquals(1)

        composeRule.onNode(hasContentDescription("darsyar_flashcard_bulk_save")).performClick()
        waitForTagGone("darsyar_flashcard_bulk_add_dialog")
        waitForText("اول")
        composeRule.onNode(hasContentDescription("darsyar_flashcard_reveal")).performClick()
        waitForText("پاسخ اول")
        composeRule.onNode(hasText("دوباره") and hasClickAction()).performClick()
        waitForText("کارت ۲ از ۳")
        waitForText("تکراری")
        composeRule.onNode(hasContentDescription("darsyar_flashcard_reveal")).performClick()
        waitForText("جواب")
        composeRule.onNode(hasText("دوباره") and hasClickAction()).performClick()
        waitForText("کارت ۳ از ۳")
        waitForText("تکراری")
    }

    @Test
    fun renameScheduleDeckAndEditDeleteCards() {
        val stamp = System.currentTimeMillis() % 100_000
        val subject = "مدیریت $stamp"
        val renamed = "مدیریت جدید $stamp"
        waitForNavigation()
        composeRule.onNodeWithTag("darsyar_dashboard_scroll_container")
            .performScrollToNode(hasText("فلش‌کارت‌ها"))
        composeRule.onNode(hasText("فلش‌کارت‌ها") and hasClickAction()).performClick()
        waitForTag("darsyar_flashcards_screen")
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            val empty = composeRule.onAllNodesWithTag("darsyar_flashcards_empty")
                .fetchSemanticsNodes().isNotEmpty()
            val list = composeRule.onAllNodesWithTag("darsyar_flashcard_decks")
                .fetchSemanticsNodes().isNotEmpty()
            empty || list
        }
        val createDescription = if (
            composeRule.onAllNodesWithTag("darsyar_flashcards_empty")
                .fetchSemanticsNodes().isNotEmpty()
        ) {
            "darsyar_flashcard_create_first_deck"
        } else {
            "darsyar_flashcard_new_deck"
        }
        composeRule.onNode(hasContentDescription(createDescription)).performClick()
        waitForTag("darsyar_flashcard_new_deck_dialog")
        composeRule.onNode(hasContentDescription("darsyar_flashcard_deck_subject"))
            .performTextInput(subject)
        composeRule.onNode(hasContentDescription("darsyar_flashcard_save_deck")).performClick()
        waitForTagGone("darsyar_flashcard_new_deck_dialog")
        waitForContentDescription("دستهٔ $subject")

        composeRule.onNode(hasContentDescription("تغییر نام دستهٔ $subject")).performClick()
        waitForTag("darsyar_flashcard_rename_deck_dialog")
        composeRule.onNode(hasContentDescription("darsyar_flashcard_rename_deck_subject"))
            .performTextReplacement(renamed)
        composeRule.onNode(hasContentDescription("darsyar_flashcard_save_deck_rename")).performClick()
        waitForTagGone("darsyar_flashcard_rename_deck_dialog")
        waitForContentDescription("دستهٔ $renamed")

        composeRule.onNode(hasContentDescription("زمان‌بندی مرور دستهٔ $renamed")).performClick()
        waitForTag("darsyar_flashcard_schedule_dialog")
        composeRule.onNode(hasText("امروز") and hasClickAction()).performClick()
        waitForTagGone("darsyar_flashcard_schedule_dialog")
        waitForText("نوبت مرور امروز")

        composeRule.onNode(hasContentDescription("دستهٔ $renamed")).performClick()
        waitForTag("darsyar_flashcard_review")
        waitForTag("darsyar_flashcard_deck_empty")
        composeRule.onNode(hasContentDescription("darsyar_flashcard_add_card")).performClick()
        waitForTag("darsyar_flashcard_add_card_dialog")
        composeRule.onNode(hasContentDescription("darsyar_flashcard_question"))
            .performTextInput("پرسش اول")
        composeRule.onNode(hasContentDescription("darsyar_flashcard_answer"))
            .performTextInput("پاسخ اول")
        composeRule.onNode(hasContentDescription("darsyar_flashcard_save_card")).performClick()
        waitForTagGone("darsyar_flashcard_add_card_dialog")
        waitForText("پرسش اول")

        composeRule.onNode(hasContentDescription("ویرایش کارت ۱")).performClick()
        waitForTag("darsyar_flashcard_edit_card_dialog")
        composeRule.onNode(hasContentDescription("darsyar_flashcard_edit_question"))
            .performTextReplacement("پرسش ویرایش‌شده")
        composeRule.onNode(hasContentDescription("darsyar_flashcard_edit_answer"))
            .performTextReplacement("پاسخ ویرایش‌شده")
        composeRule.onNode(hasContentDescription("darsyar_flashcard_save_edit_card")).performClick()
        waitForTagGone("darsyar_flashcard_edit_card_dialog")
        waitForText("پرسش ویرایش‌شده")

        composeRule.onNode(hasContentDescription("حذف کارت ۱")).performClick()
        waitForTag("darsyar_flashcard_delete_card_dialog")
        composeRule.onNode(hasContentDescription("darsyar_flashcard_confirm_delete_card")).performClick()
        waitForTagGone("darsyar_flashcard_delete_card_dialog")
        waitForTag("darsyar_flashcard_deck_empty")

        composeRule.onNode(hasContentDescription("darsyar_flashcard_empty_back")).performClick()
        waitForTag("darsyar_flashcard_decks")
        composeRule.onNode(hasContentDescription("حذف دستهٔ $renamed")).performClick()
        waitForTag("darsyar_flashcard_delete_deck_dialog")
        composeRule.onNode(hasContentDescription("darsyar_flashcard_confirm_delete_deck")).performClick()
        waitForTagGone("darsyar_flashcard_delete_deck_dialog")
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithContentDescription("دستهٔ $renamed", useUnmergedTree = true)
                .fetchSemanticsNodes().isEmpty()
        }
    }

    private fun waitForNavigation() {
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodes(hasText("خانه") and hasClickAction())
                .fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun waitForTag(tag: String) {
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun waitForTagGone(tag: String) {
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isEmpty()
        }
    }

    private fun waitForText(text: String) {
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun waitForContentDescription(description: String) {
        composeRule.waitUntil(timeoutMillis = UI_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithContentDescription(description)
                .fetchSemanticsNodes().isNotEmpty()
        }
    }

    private companion object {
        const val UI_TIMEOUT_MILLIS = 15_000L
    }
}
