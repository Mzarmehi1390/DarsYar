package com.mzarmehi1390.darsyar

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NativeNavigationSmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun allPrimaryDestinationsCanBeSelected() {
        val destinations = listOf(
            "خانه" to "درس‌یار",
            "برنامه‌ریزی" to "برنامه‌ریزی درسی",
            "پاسخ‌برگ" to "پاسخ‌برگ آزمون",
        )

        waitForNavigation()
        composeRule.onAllNodesWithTag("darsyar_bottom_navigation").assertCountEquals(1)

        destinations.forEach { (label, screenTitle) ->
            val navigationItem = composeRule.onNode(hasText(label) and hasClickAction())
            navigationItem.performClick()
            navigationItem.assertIsSelected()
            composeRule.onAllNodesWithText(screenTitle).assertCountEquals(
                expectedSize = if (label == screenTitle) 2 else 1,
            )
        }
    }

    @Test
    fun settingsOpensFromThePageHeaderInsteadOfTheBottomNavigation() {
        waitForNavigation()

        // The settings action is an accessible header button, not a fourth tab.
        composeRule.onAllNodesWithText("تنظیمات").assertCountEquals(0)
        composeRule.onNode(hasContentDescription("تنظیمات")).performClick()
        composeRule.onAllNodesWithText("تنظیمات").assertCountEquals(1)
    }

    @Test
    fun dashboardQuickActionsOpenPlannerAndExams() {
        waitForNavigation()

        composeRule.onNodeWithTag("darsyar_dashboard_scroll_container")
            .performScrollToNode(hasText("برنامه‌ریزی درسی"))
        composeRule.onNode(hasText("برنامه‌ریزی درسی") and hasClickAction()).performClick()
        composeRule.onAllNodesWithText("برنامه‌ریزی درسی").assertCountEquals(1)

        composeRule.onNode(hasText("خانه") and hasClickAction()).performClick()
        composeRule.onNodeWithTag("darsyar_dashboard_scroll_container")
            .performScrollToNode(hasText("پاسخ‌برگ آزمون"))
        composeRule.onNode(hasText("پاسخ‌برگ آزمون") and hasClickAction()).performClick()
        composeRule.onAllNodesWithText("پاسخ‌برگ آزمون").assertCountEquals(1)
    }

    @Test
    fun dashboardViewportEndsAboveTheBottomDock() {
        waitForNavigation()

        val viewport = composeRule
            .onNodeWithTag("darsyar_dashboard_scroll_container")
            .fetchSemanticsNode()
        val bar = composeRule
            .onNodeWithTag("darsyar_bottom_navigation")
            .fetchSemanticsNode()

        assertTrue(
            "Dashboard scroll viewport must not extend underneath the bottom dock",
            viewport.boundsInRoot.bottom <= bar.boundsInRoot.top + 1f,
        )
    }

    @Test
    fun bottomBarSitsOnTheScreenEdgesAsOneSolidBar() {
        waitForNavigation()

        val bar = composeRule.onNodeWithTag("darsyar_bottom_navigation").fetchSemanticsNode()
        val root = composeRule.onRoot().fetchSemanticsNode()

        // Edge to edge: the bar covers the full width, so no page content shows
        // beside it, and it reaches the bottom edge, so nothing shows beneath it.
        assertEquals(root.size.width.toFloat(), bar.size.width.toFloat(), 1f)
        assertEquals(0f, bar.boundsInRoot.left, 1f)
        assertEquals(root.size.height.toFloat(), bar.boundsInRoot.bottom, 1f)
    }

    @Test
    fun insightsIncludesFlashcardMasteryCard() {
        waitForNavigation()

        composeRule.onNodeWithTag("darsyar_dashboard_scroll_container")
            .performScrollToNode(hasText("مشاهدهٔ بینش مطالعه"))
        composeRule.onNode(hasText("مشاهدهٔ بینش مطالعه") and hasClickAction()).performClick()
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithTag("darsyar_flashcard_mastery")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("darsyar_flashcard_mastery").assertExists()
    }

    private fun waitForNavigation() {
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodes(hasText("خانه") and hasClickAction())
                .fetchSemanticsNodes().isNotEmpty()
        }
    }
}
