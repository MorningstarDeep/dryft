package com.dryft.baselineprofile

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The jank gate (design-spec §11): frame durations while switching tabs — exercises the glass nav's
 * icon fill-morphs + the ambient glow. Target: P99 well under the 8ms @120Hz budget, jank-free.
 * (FrameTimingMetric reports frameDurationCpuMs P50/P90/P99 + frameOverrunMs on API 31+.)
 */
@RunWith(AndroidJUnit4::class)
class ScrollJankBenchmark {

    @get:Rule
    val rule = MacrobenchmarkRule()

    @Test
    fun shellNavigationJank() = rule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(FrameTimingMetric()),
        iterations = 5,
        startupMode = StartupMode.WARM,
        compilationMode = CompilationMode.Partial(),
        setupBlock = { pressHome(); startActivityAndWait() },
    ) {
        exerciseShell()
    }
}
