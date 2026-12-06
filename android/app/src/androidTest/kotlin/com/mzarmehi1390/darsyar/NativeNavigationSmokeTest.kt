package com.mzarmehi1390.darsyar

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNode
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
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
            composeRule.onNodeWithText(screenTitle).assertIsDisplayed()
        }
    }

    @Test
    fun dashboardQuickActionsOpenPlannerAndExams() {
        waitForNavigation()

        composeRule.onNodeWithText("رفتن به برنامه‌ریز ←")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithText("برنامه‌ریز").assertIsDisplayed()

        composeRule.onNode(hasText("خانه") and hasClickAction()).performClick()
        composeRule.onNodeWithText("رفتن به آزمون‌ها ←")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithText("آزمون‌ها").assertIsDisplayed()
    }

    private fun waitForNavigation() {
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodes(hasText("خانه") and hasClickAction())
                .fetchSemanticsNodes().isNotEmpty()
        }
    }
}
