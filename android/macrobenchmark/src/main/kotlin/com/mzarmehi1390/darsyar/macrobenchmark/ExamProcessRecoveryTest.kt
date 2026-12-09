package com.mzarmehi1390.darsyar.macrobenchmark

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExamProcessRecoveryTest {
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun activeExamAndTimer_areRestoredAfterColdProcessRestart() {
        val examName = "Recovery-Exam"

        benchmarkRule.measureRepeated(
            packageName = TARGET_PACKAGE,
            metrics = listOf(StartupTimingMetric()),
            iterations = 1,
            startupMode = StartupMode.COLD,
            setupBlock = {
                // Isolate this scenario from previous emulator runs.
                device.executeShellCommand("pm clear $TARGET_PACKAGE")
                // Launch the app's exported activity explicitly during setup. Going through
                // the Pixel Launcher here made the test depend on launcher responsiveness.
                device.executeShellCommand("am start -W -n $TARGET_PACKAGE/.MainActivity")
                waitForText("آزمون‌ها")

                openExams()
                // A previously active exam may be reopened as a modal immediately
                // after navigation. Use its explicit pause and save-and-exit actions:
                // this follows the same persisted user path without relying on the
                // Activity's platform Back dispatch while a Compose dialog is open.
                if (device.wait(Until.hasObject(By.text("توقف موقت")), 2_000L)) {
                    clickText("توقف موقت")
                    waitForText("ادامهٔ زمان")
                    clickText("ذخیره و خروج")
                    waitForText("برگه‌های ذخیره‌شده")
                }
                waitForDescription("darsyar_exam_create")
                clickDescription("darsyar_exam_create")
                waitForText("برگهٔ آزمون جدید")

                waitForDescription("darsyar_exam_name")
                val nameField = checkNotNull(device.findObject(By.desc("darsyar_exam_name"))) {
                    "Exam name field disappeared before text entry."
                }
                nameField.click()
                nameField.setText(examName)

                // Set the duration explicitly instead of relying on the dialog's initial
                // state. This keeps the recovery scenario independent of defaults and
                // verifies that a valid timer value is persisted with the exam.
                val durationMinutesField = checkNotNull(
                    device.findObject(By.desc("darsyar_exam_duration_minutes")),
                ) {
                    "Exam duration field disappeared before timer configuration."
                }
                durationMinutesField.click()
                durationMinutesField.setText("30")

                // Hide the IME, then scroll the bounded dialog body to its lower controls.
                // This recovery scenario does not need to open the answer-key editor.
                device.pressBack()
                scrollDialogToDescription(
                    dialogDescription = "darsyar_exam_creation_dialog",
                    targetDescription = "darsyar_exam_configure_answer_key",
                )
                val configureAnswerKey = checkNotNull(
                    device.findObject(By.desc("darsyar_exam_configure_answer_key")),
                )
                check(configureAnswerKey.isChecked) {
                    "Answer-key setup should be enabled by default before the test disables it."
                }
                configureAnswerKey.click()

                // Compose exposes the text-field semantics node separately from its editable
                // child, so UiAutomator's node.text is not a reliable value assertion here.
                // The save action's enabled state validates the complete form, including duration.
                val saveButton = checkNotNull(device.findObject(By.desc("darsyar_exam_save")))
                check(saveButton.isEnabled) {
                    "Save remained disabled after entering the exam name and dismissing the IME. " +
                        "The creation form is still invalid."
                }
                // Prefer the accessibility action first. On some Compose/Android versions,
                // the merged button node reports enabled but does not dispatch ACTION_CLICK;
                // fall back to a physical tap only if the dialog remains visible.
                val saveBounds = saveButton.visibleBounds
                saveButton.click()
                if (!device.wait(Until.gone(By.desc("darsyar_exam_creation_dialog")), 2_000L)) {
                    check(device.click(saveBounds.centerX(), saveBounds.centerY())) {
                        "Unable to tap the enabled save button at $saveBounds"
                    }
                }

                // Confirm the form actually closed before continuing with the saved exam.
                waitForDescriptionGone("darsyar_exam_creation_dialog")
                waitForDescription("darsyar_exam_saved_sheet_$examName")
                clickDescription("darsyar_exam_start")
                waitForDescription("darsyar_exam_timer")
                waitForTextStartsWith("زمان باقی‌مانده:")

                // Force a durable paused snapshot before the benchmark kills the process.
                clickText("توقف موقت")
                waitForText("ادامهٔ زمان")
                clickText("ذخیره و خروج")
                waitForText(examName)
            },
            measureBlock = {
                // StartupMode.COLD terminates the target process after setupBlock.
                // A fresh MainActivity/ExamViewModel must load the durable Room state.
                startActivityAndWait()
                openExams()
                waitForText("آزمون‌ها")
                waitForText(examName)
                waitForTextStartsWith("زمان باقی‌مانده:")
                assertTrue(
                    "The restored exam timer was not rendered after a cold process restart.",
                    device.hasObject(By.textStartsWith("زمان باقی‌مانده:")),
                )
            },
        )
    }

    private fun MacrobenchmarkScope.openExams() {
        // The bottom navigation exposes its localized label as the accessible text;
        // it does not publish an internal darsyar_nav_* content description.
        clickText("آزمون‌ها")
    }

    private fun MacrobenchmarkScope.scrollDialogToDescription(
        dialogDescription: String,
        targetDescription: String,
    ) {
        val dialog = checkNotNull(device.findObject(By.desc(dialogDescription))) {
            "Dialog disappeared before scrolling to $targetDescription."
        }
        repeat(4) {
            if (device.wait(Until.hasObject(By.desc(targetDescription)), 500L)) return
            val dialogBounds = dialog.visibleBounds
            val scrollableBody = device.findObjects(By.scrollable(true)).firstOrNull { candidate ->
                dialogBounds.contains(candidate.visibleBounds)
            }
            checkNotNull(scrollableBody) {
                "No scrollable body found inside dialog $dialogDescription."
            }.swipe(Direction.UP, 0.8f)
        }
        waitForDescription(targetDescription)
    }

    private fun MacrobenchmarkScope.waitForDescription(value: String) {
        check(device.wait(Until.hasObject(By.desc(value)), UI_TIMEOUT_MILLIS)) {
            val visibleTexts = device.findObjects(By.clazz("android.widget.TextView"))
                .mapNotNull { it.text }
                .distinct()
            "Timed out waiting for accessibility control: $value. Visible text: $visibleTexts"
        }
    }

    private fun MacrobenchmarkScope.waitForDescriptionGone(value: String) {
        check(device.wait(Until.gone(By.desc(value)), UI_TIMEOUT_MILLIS)) {
            val visibleTexts = device.findObjects(By.clazz("android.widget.TextView"))
                .mapNotNull { it.text }
                .distinct()
            val visibleDescriptions = device.findObjects(By.clazz("android.view.View"))
                .mapNotNull { it.contentDescription?.toString() }
                .distinct()
            "Accessibility control did not disappear: $value. " +
                "Visible text: $visibleTexts. Visible descriptions: $visibleDescriptions"
        }
    }

    private fun MacrobenchmarkScope.clickDescription(value: String) {
        check(device.wait(Until.hasObject(By.desc(value)), UI_TIMEOUT_MILLIS)) {
            val visibleTexts = device.findObjects(By.clazz("android.widget.TextView"))
                .mapNotNull { it.text }
                .distinct()
            val visibleDescriptions = device.findObjects(By.clazz("android.view.View"))
                .mapNotNull { it.contentDescription?.toString() }
                .distinct()
            "Timed out waiting for accessibility control: $value. " +
                "Visible text: $visibleTexts. Visible descriptions: $visibleDescriptions"
        }
        checkNotNull(device.findObject(By.desc(value))) {
            "Accessibility control disappeared before click: $value"
        }.click()
    }

    private fun MacrobenchmarkScope.clickText(value: String) {
        waitForText(value)
        val exact = device.findObject(By.text(value))
        val target = exact ?: device.findObject(By.textContains(value.substringAfterLast(' ')))
        checkNotNull(target) { "UI text disappeared before click: $value" }.click()
    }

    private fun MacrobenchmarkScope.waitForText(value: String) {
        val exactMatch = device.wait(Until.hasObject(By.text(value)), UI_TIMEOUT_MILLIS)
        val fallbackMatch = !exactMatch && device.wait(
            Until.hasObject(By.textContains(value.substringAfterLast(' '))),
            UI_TIMEOUT_MILLIS,
        )
        check(exactMatch || fallbackMatch) {
            val visibleTexts = device.findObjects(By.clazz("android.widget.TextView"))
                .mapNotNull { it.text }
                .distinct()
            "Timed out waiting for UI text: $value. Visible text: $visibleTexts"
        }
    }

    private fun MacrobenchmarkScope.waitForTextStartsWith(value: String) {
        check(device.wait(Until.hasObject(By.textStartsWith(value)), UI_TIMEOUT_MILLIS)) {
            "Timed out waiting for UI text starting with: $value"
        }
    }

    private companion object {
        const val TARGET_PACKAGE = "com.mzarmehi1390.darsyar"
        const val UI_TIMEOUT_MILLIS = 15_000L
    }
}
