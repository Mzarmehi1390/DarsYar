package com.mzarmehi1390.darsyar

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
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
            "برنامه‌ریز" to "برنامه‌ریز",
            "آزمون‌ها" to "آزمون‌ها",
            "آمار" to "آمار مطالعه",
            "تنظیمات" to "تنظیمات",
        )

        waitForNavigation()

        destinations.forEach { (label, screenTitle) ->
            val navigationItem = composeRule.onNode(hasText(label) and hasClickAction())
            navigationItem.performClick()
            navigationItem.assertIsSelected()

            // Page titles matching their bottom-navigation labels produce two
            // semantic text nodes; the distinct dashboard/statistics titles produce one.
            composeRule.onAllNodesWithText(screenTitle).assertCountEquals(
                expectedSize = if (label == screenTitle) 2 else 1,
            )
        }
    }

    @Test
    fun dashboardQuickActionsOpenPlannerAndExams() {
        waitForNavigation()

        composeRule.onNode(hasText("رفتن به برنامه‌ریز ←", substring = true) and hasClickAction())
            .performScrollTo()
            .performClick()
        composeRule.onAllNodesWithText("برنامه‌ریز").assertCountEquals(2)

        composeRule.onNode(hasText("خانه") and hasClickAction()).performClick()
        composeRule.onNode(hasText("رفتن به آزمون‌ها ←", substring = true) and hasClickAction())
            .performScrollTo()
            .performClick()
        composeRule.onAllNodesWithText("آزمون‌ها").assertCountEquals(2)
    }

    private fun waitForNavigation() {
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodes(hasText("خانه") and hasClickAction())
                .fetchSemanticsNodes().isNotEmpty()
        }
    }
}
