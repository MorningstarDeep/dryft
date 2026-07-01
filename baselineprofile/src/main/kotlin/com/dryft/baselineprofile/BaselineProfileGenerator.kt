package com.dryft.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Generates the app's Baseline Profile (design-spec §11 god-speed, lowest-risk win): cold start → land on
 * Today → switch tabs. Run via `:app:generateBaselineProfile`.
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generate() = rule.collect(
        packageName = TARGET_PACKAGE,
        // Default maxIterations=15 is far too slow on this device; 3 stable iterations suffice for a
        // cold-start profile. (App signals ReportDrawn so startActivityAndWait returns promptly.)
        maxIterations = 3,
        stableIterations = 2,
        includeInStartupProfile = true,
    ) {
        // Cold-start CUJ: the highest-value profile (startup) and robust — no fragile UiAutomator taps
        // that can stall on-device. Tab-switch coverage can be added once the tabs have real content.
        pressHome()
        startActivityAndWait()
    }
}
