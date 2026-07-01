package com.dryft.baselineprofile

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until

const val TARGET_PACKAGE = "com.dryft"

/**
 * The P2 shell CUJ: land on Today, then switch through the tabs (exercises nav, the glass bottom nav's
 * icon fill-morphs, and the ambient glow). Kept robust — text-based, waits for idle.
 */
fun MacrobenchmarkScope.exerciseShell() {
    device.waitForIdle()
    for (label in listOf("Merchants", "Story", "Today")) {
        device.wait(Until.hasObject(By.text(label)), 3_000)
        device.findObject(By.text(label))?.click()
        device.waitForIdle()
    }
}
