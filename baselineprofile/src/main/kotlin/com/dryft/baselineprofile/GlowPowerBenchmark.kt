package com.dryft.baselineprofile

import android.os.SystemClock
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.ExperimentalMetricApi
import androidx.benchmark.macro.PowerMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The frugality gate (design-spec §11 / §1.8): energy of the idle ambient glow on Today. PowerMetric
 * reads on-device power rails (ODPM) — only available on select devices (e.g. Pixel 6+). On unsupported
 * hardware the test is skipped; use Perfetto power rails / `dumpsys batterystats` for a spot check there.
 */
@OptIn(ExperimentalMetricApi::class)
@RunWith(AndroidJUnit4::class)
class GlowPowerBenchmark {

    @get:Rule
    val rule = MacrobenchmarkRule()

    @Test
    fun idleGlowPower() = rule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(PowerMetric(PowerMetric.Energy())),
        iterations = 3,
        startupMode = StartupMode.WARM,
        compilationMode = CompilationMode.Partial(),
        setupBlock = { pressHome(); startActivityAndWait() },
    ) {
        // Sit idle on Today so only the ambient value-glow renders (should stay at a LOW frame rate).
        SystemClock.sleep(3_000)
    }
}
