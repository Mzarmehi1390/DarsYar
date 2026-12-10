package com.mzarmehi1390.darsyar.macrobenchmark

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Proves that an exam which is active when the process dies is restored from
 * durable Room state on the next cold start, including its paused timer.
 *
 * The exam is seeded through the debug-only EmulatorStateSeedReceiver with the
 * same snapshot the app writes when a user pauses a running exam. Driving form
 * entry here would couple recovery validation to UI input instead of durable state;
 * the inline setup panel is covered by NativeExamCreationPanelTest.
 */
@RunWith(AndroidJUnit4::class)
class ExamProcessRecoveryTest {
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun pausedExamTimer_isRestoredAfterColdProcessRestart() {
        val examName = "Recovery-Exam"
        val remainingSeconds = SEEDED_REMAINING_SECONDS

        benchmarkRule.measureRepeated(
            packageName = TARGET_PACKAGE,
            metrics = listOf(StartupTimingMetric()),
            iterations = 1,
            startupMode = StartupMode.COLD,
            setupBlock = {
                // Isolate this scenario from previous emulator runs.
                device.executeShellCommand("pm clear $TARGET_PACKAGE")
                // Launch the app's exported activity explicitly. Going through
                // the Pixel Launcher here made the check depend on launcher
                // responsiveness.
                device.executeShellCommand("am start -W -n $TARGET_PACKAGE/.MainActivity")
                // Wait for the first screen before seeding so the write cannot race
                // the startup migration, which decides whether to import legacy data.
                waitForText("پاسخ‌برگ")
                openExams()
                seedPausedExam(examName, remainingSeconds)
                // The sheet is the receiver's last write, so its title on the
                // active-exam card proves the selection and timer are durable.
                waitForText(examName)
                waitForDescription("darsyar_active_exam_card")
                // Opening the card proves the seeded paused snapshot round-trips
                // through the repository before the process is killed.
                clickDescription("darsyar_active_exam_resume")
                waitForDescription("darsyar_exam_timer")
            },
            measureBlock = {
                // StartupMode.COLD terminates the target process after setupBlock,
                // so a fresh MainActivity/ExamViewModel must reload the exam sheet
                // and its paused session snapshot from Room.
                startActivityAndWait()
                openExams()
                waitForText(examName)
                waitForDescription("darsyar_active_exam_card")
                clickDescription("darsyar_active_exam_resume")
                waitForDescription("darsyar_exam_timer")
                check(device.wait(Until.hasObject(By.textContains(EXPECTED_TIMER)), UI_TIMEOUT_MILLIS)) {
                    "The restored exam timer did not show the persisted remaining time " +
                        "($EXPECTED_TIMER). Visible text: ${visibleTexts()}"
                }
            },
        )
    }

    /**
     * Writes one exam sheet plus a paused session snapshot through the app's own
     * repository API, so only the restart step differs from a user-paused exam.
     */
    private fun MacrobenchmarkScope.seedPausedExam(name: String, remainingSeconds: Int) {
        val output = device.executeShellCommand(
            "am broadcast -a $SEED_ACTION -n $TARGET_PACKAGE/$SEED_RECEIVER " +
                "--es $SEED_EXTRA_NAME $name --ei $SEED_EXTRA_REMAINING $remainingSeconds",
        )
        check(output.contains("Broadcast completed")) {
            "The debug seeding broadcast did not complete: $output"
        }
    }

    private fun MacrobenchmarkScope.openExams() {
        // The bottom navigation exposes its localized label as the accessible
        // text; it does not publish an internal darsyar_nav_* description.
        clickText("پاسخ‌برگ")
        // The page heading is the stable ready signal: creation now lives inside
        // the page and may need scrolling when an exam is already active.
        waitForText("پاسخ‌برگ آزمون")
    }

    private fun MacrobenchmarkScope.visibleTexts(): List<String> =
        device.findObjects(By.clazz("android.widget.TextView"))
            .mapNotNull { it.text }
            .distinct()

    private fun MacrobenchmarkScope.waitForDescription(value: String) {
        check(device.wait(Until.hasObject(By.desc(value)), UI_TIMEOUT_MILLIS)) {
            "Timed out waiting for accessibility control: $value. " +
                "Visible text: ${visibleTexts()}"
        }
    }

    private fun MacrobenchmarkScope.clickDescription(value: String) {
        waitForDescription(value)
        checkNotNull(device.findObject(By.desc(value))) {
            "Accessibility control disappeared before click: $value"
        }.click()
    }

    private fun MacrobenchmarkScope.clickText(value: String) {
        waitForText(value)
        val target = device.findObject(By.text(value))
            ?: device.findObject(By.textContains(value.substringAfterLast(' ')))
        checkNotNull(target) { "UI text disappeared before click: $value" }.click()
    }

    private fun MacrobenchmarkScope.waitForText(value: String) {
        val exactMatch = device.wait(Until.hasObject(By.text(value)), UI_TIMEOUT_MILLIS)
        val fallbackMatch = !exactMatch && device.wait(
            Until.hasObject(By.textContains(value.substringAfterLast(' '))),
            UI_TIMEOUT_MILLIS,
        )
        check(exactMatch || fallbackMatch) {
            "Timed out waiting for UI text: $value. Visible text: ${visibleTexts()}"
        }
    }

    private companion object {
        const val TARGET_PACKAGE = "com.mzarmehi1390.darsyar"
        const val SEED_RECEIVER = "$TARGET_PACKAGE.debug.EmulatorStateSeedReceiver"
        const val SEED_ACTION = "$TARGET_PACKAGE.action.SEED_ACTIVE_EXAM"
        const val SEED_EXTRA_NAME = "exam_name"
        const val SEED_EXTRA_REMAINING = "remaining_seconds"
        const val SEEDED_REMAINING_SECONDS = 20 * 60
        const val EXPECTED_TIMER = "20:00"
        const val UI_TIMEOUT_MILLIS = 15_000L
    }
}
