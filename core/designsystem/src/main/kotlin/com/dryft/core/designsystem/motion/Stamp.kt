package com.dryft.core.designsystem.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/**
 * The stamp-in moment (design-spec §11): the seal / Day-Type chip lands with a spring **scale-overshoot**
 * (the M3 Expressive spatial spring bounces) + a haptic. Layer-phase reads only. Reduce-motion snaps but
 * STILL fires the haptic (the satisfying "shut" is preserved).
 */
@Composable
fun Stamp(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val reduced = rememberReducedMotion()
    val haptic = rememberHapticTick()
    val scale = remember { Animatable(if (reduced) 1f else 0.55f) }
    val overshoot = DryftMotion.spatialFast<Float>()
    LaunchedEffect(Unit) {
        haptic()
        if (!reduced) scale.animateTo(1f, overshoot)
    }
    Box(
        modifier.graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
            alpha = scale.value.coerceIn(0f, 1f)
        },
        content = { content() },
    )
}
