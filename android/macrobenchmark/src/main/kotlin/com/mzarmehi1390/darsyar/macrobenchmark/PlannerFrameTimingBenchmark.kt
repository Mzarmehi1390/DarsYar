package com.mzarmehi1390.darsyar.macrobenchmark

import androidx.benchmark.macro.FrameTimingMetric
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
 * Captures startup and frame timing while navigating to and scrolling the planner.
 * Results are frame timing percentiles/jank, not direct GPU power readings.
 */
@RunWith(AndroidJUnit4::class)
class PlannerFrameTimingBenchmark {
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun plannerNavigationAndScroll_frameTiming() {
        benchmarkRule.measureRepeated(
            packageName = TARGET_PACKAGE,
            metrics = listOf(StartupTimingMetric(), FrameTimingMetric()),
            iterations = 5,
            startupMode = StartupMode.WARM,
            setupBlock = {
                // StartupMode.WARM needs a live target process before the measured launch.
                startActivityAndWait()
                check(device.wait(Until.hasObject(By.text("برنامه‌ریزی")), UI_TIMEOUT_MILLIS)) {
                    "Planner navigation item was not visible while warming the app."
                }
                device.pressBack()
            },
            measureBlock = {
                // Keep launch inside measureBlock so StartupTimingMetric observes it.
                startActivityAndWait()
                check(device.wait(Until.hasObject(By.text("برنامه‌ریزی")), UI_TIMEOUT_MILLIS)) {
                    "Planner navigation item was not visible."
                }
                checkNotNull(device.findObject(By.text("برنامه‌ریزی"))).click()
                device.waitForIdle()
                repeat(4) {
                    device.swipe(
                        device.displayWidth / 2,
                        (device.displayHeight * 0.78f).toInt(),
                        device.displayWidth / 2,
                        (device.displayHeight * 0.32f).toInt(),
                        18,
                    )
                }
                device.waitForIdle()
            },
        )
    }

    private companion object {
        const val TARGET_PACKAGE = "com.mzarmehi1390.darsyar"
        const val UI_TIMEOUT_MILLIS = 15_000L
    }
}
