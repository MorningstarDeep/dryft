package com.dryft.perf

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import androidx.metrics.performance.JankStats

/** Live jank tally for the Design Gallery overlay (design-spec §11 "prove it, don't claim it"). */
class JankState {
    var totalFrames by mutableLongStateOf(0L)
    var jankyFrames by mutableLongStateOf(0L)
    var lastFrameMs by mutableDoubleStateOf(0.0)
    val jankPercent: Double get() = if (totalFrames == 0L) 0.0 else 100.0 * jankyFrames / totalFrames
}

/** Wires JankStats to the current window and surfaces a live [JankState]. Debug/gallery use. */
@Composable
fun rememberJankReporter(): JankState {
    val view = LocalView.current
    val state = remember { JankState() }
    DisposableEffect(view) {
        val window = (view.context as? Activity)?.window
        val jankStats = window?.let {
            JankStats.createAndTrack(it) { frame ->
                state.totalFrames += 1
                state.lastFrameMs = frame.frameDurationUiNanos / 1_000_000.0
                if (frame.isJank) state.jankyFrames += 1
            }
        }
        onDispose { jankStats?.isTrackingEnabled = false }
    }
    return state
}
