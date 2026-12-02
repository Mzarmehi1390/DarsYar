package com.mzarmehi1390.darsyar.macrobenchmark

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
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
                startActivityAndWait()

                openExams()
                // A previously active exam is intentionally auto-resumed by ExamsScreen.
                // Dismiss that restored dialog before creating this test's isolated exam.
                if (device.wait(Until.hasObject(By.text("ذخیره و خروج")), 2_000L)) {
                    clickText("ذخیره و خروج")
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
                // Hide the IME so the dialog action row is fully available to UIAutomator.
                device.pressBack()
                waitForDescription("darsyar_exam_configure_answer_key")
                clickDescription("darsyar_exam_configure_answer_key")

                // Verify Compose retained the default duration after text entry and IME dismissal.
                assertFieldValue("darsyar_exam_name", examName)
                assertFieldValue("darsyar_exam_question_count", "۲۰")
                assertFieldValue("darsyar_exam_duration_hours", "۰")
                assertFieldValue("darsyar_exam_duration_minutes", "۳۰")
                assertFieldValue("darsyar_exam_duration_seconds", "۰")
                val saveButton = checkNotNull(device.findObject(By.desc("darsyar_exam_save")))
                check(saveButton.isEnabled) {
                    "Save remained disabled. Fields: " + listOf(
                        "darsyar_exam_name",
                        "darsyar_exam_question_count",
                        "darsyar_exam_duration_hours",
                        "darsyar_exam_duration_minutes",
                        "darsyar_exam_duration_seconds",
                    ).associateWith { device.findObject(By.desc(it))?.text }
                }
                saveButton.click()

                // The input itself exposes the exam name to accessibility services.
                // Wait for the creation dialog to close, then target the saved-row label.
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
        clickDescription("darsyar_nav_exams")
    }

    private fun MacrobenchmarkScope.assertFieldValue(description: String, expected: String) {
        val field = checkNotNull(device.findObject(By.desc(description))) {
            "Missing form field: $description"
        }
        check(field.text == expected) {
            "Unexpected value in " + description + ": expected <" + expected + ">, actual <" + field.text + ">"
        }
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
