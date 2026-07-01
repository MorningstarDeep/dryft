package com.dryft.core.designsystem.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.unit.dp
import com.dryft.core.designsystem.theme.LocalCircadianAccent

/**
 * The "transaction posts" moment (design-spec §11): a row slides + fades in like a bank notification
 * landing, with a soft haptic and a **secondary-action glow pulse** that fades as the row settles.
 * Layer/draw-phase reads only (GPU-cheap). Reduce-motion snaps but STILL fires the haptic.
 */
@Composable
fun PostingRow(
    modifier: Modifier = Modifier,
    glowColor: Color = Color.Unspecified, // defaults to the live circadian accent
    content: @Composable () -> Unit,
) {
    val reduced = rememberReducedMotion()
    val haptic = rememberHapticTick()
    val accent = LocalCircadianAccent.current
    val pulse = if (glowColor.isSpecified) glowColor else accent
    val progress = remember { Animatable(if (reduced) 1f else 0f) }
    val spring = DryftMotion.spatial<Float>()
    LaunchedEffect(Unit) {
        haptic()
        if (!reduced) progress.animateTo(1f, spring)
    }
    Box(
        modifier
            .graphicsLayer {
                alpha = progress.value
                translationX = (1f - progress.value) * 32.dp.toPx()
            }
            .drawBehind {
                val a = (1f - progress.value) * 0.25f
                if (a > 0f) drawRect(pulse.copy(alpha = a))
            },
        content = { content() },
    )
}
