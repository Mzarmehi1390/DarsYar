package com.mzarmehi1390.darsyar

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.provider.Settings
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NativeDisplayCompatibilityTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun compactDarkLargeTextAndReducedMotionKeepRtlNavigationUsable() {
        val configuration = composeRule.activity.resources.configuration
        assertTrue(
            "Compatibility run must use a compact viewport; received ${configuration.screenWidthDp}dp",
            configuration.screenWidthDp in 280..360,
        )
        assertTrue("Compatibility run must use enlarged text", configuration.fontScale >= 1.45f)
        assertEquals(
            Configuration.UI_MODE_NIGHT_YES,
            configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK,
        )
        assertEquals(
            0f,
            Settings.Global.getFloat(
                composeRule.activity.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ),
            0f,
        )

        waitForNavigation()
        val homeX = composeRule.onNode(hasText("خانه") and hasClickAction())
            .fetchSemanticsNode().boundsInRoot.center.x
        val plannerX = composeRule.onNode(hasText("برنامه‌ریزی") and hasClickAction())
            .fetchSemanticsNode().boundsInRoot.center.x
        val examsX = composeRule.onNode(hasText("پاسخ‌برگ") and hasClickAction())
            .fetchSemanticsNode().boundsInRoot.center.x
        assertTrue("Primary navigation should follow RTL order", homeX > plannerX && plannerX > examsX)

        composeRule.onNode(hasContentDescription("تنظیمات")).performClick()
        val systemTheme = composeRule.onNodeWithContentDescription("مطابق دستگاه")
        val lightTheme = composeRule.onNodeWithContentDescription("پوسته روشن")
        val darkTheme = composeRule.onNodeWithContentDescription("پوسته تیره")

        lightTheme.performClick()
        composeRule.waitUntil(timeoutMillis = 15_000) { themeIsSelected("پوسته روشن") }
        lightTheme.assertIsSelected()
        darkTheme.performClick()
        composeRule.waitUntil(timeoutMillis = 15_000) { themeIsSelected("پوسته تیره") }
        darkTheme.assertIsSelected()
        systemTheme.performClick()
        composeRule.waitUntil(timeoutMillis = 15_000) { themeIsSelected("مطابق دستگاه") }
        systemTheme.assertIsSelected()

        val animations = composeRule.onNodeWithContentDescription("انیمیشن‌های برنامه")
            .performScrollTo()
        animations.assertIsOn()
        animations.performClick()
        animations.assertIsOff()
        animations.performClick()
        animations.assertIsOn()
    }

    @Test
    fun notificationPermissionAllowsDailyReminderToBeScheduledAndDisabled() {
        val activity = composeRule.activity
        if (activity.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            InstrumentationRegistry.getInstrumentation().uiAutomation.grantRuntimePermission(
                activity.packageName,
                Manifest.permission.POST_NOTIFICATIONS,
            )
        }
        assertEquals(
            PackageManager.PERMISSION_GRANTED,
            activity.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS),
        )
        waitForNavigation()

        composeRule.onNode(hasContentDescription("تنظیمات")).performClick()
        val reminder = composeRule.onNodeWithContentDescription("یادآور مطالعهٔ روزانه")
            .performScrollTo()
        reminder.assertIsOff()
        reminder.performClick()
        composeRule.waitUntil(timeoutMillis = 15_000) { reminderIsEnabled() }
        reminder.assertIsOn()

        reminder.performClick()
        composeRule.waitUntil(timeoutMillis = 15_000) { !reminderIsEnabled() }
        reminder.assertIsOff()
    }

    private fun themeIsSelected(description: String): Boolean = runCatching {
        composeRule.onNodeWithContentDescription(description)
            .fetchSemanticsNode().config[SemanticsProperties.Selected]
    }.getOrDefault(false)

    private fun reminderIsEnabled(): Boolean = runCatching {
        composeRule.onNodeWithContentDescription("یادآور مطالعهٔ روزانه")
            .fetchSemanticsNode().config[SemanticsProperties.ToggleableState] == ToggleableState.On
    }.getOrDefault(false)

    private fun waitForNavigation() {
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodes(hasText("خانه") and hasClickAction())
                .fetchSemanticsNodes().isNotEmpty()
        }
    }
}
