package com.dryft.core.designsystem.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Index-delayed entrance (design-spec §11 choreography — staggered entrances). Children fade + rise on a
 * per-index delay. Animated state is read in the layer phase (`graphicsLayer`) — GPU-cheap, no recompose
 * in the loop. Reduce-motion snaps instantly.
 */
@Composable
fun StaggeredReveal(
    index: Int,
    modifier: Modifier = Modifier,
    staggerMillis: Int = 40,
    content: @Composable () -> Unit,
) {
    val reduced = rememberReducedMotion()
    val progress = remember { Animatable(if (reduced) 1f else 0f) }
    val spring = DryftMotion.spatial<Float>()
    LaunchedEffect(Unit) {
        if (!reduced) {
            delay((index * staggerMillis).toLong())
            progress.animateTo(1f, spring)
        }
    }
    Box(
        modifier.graphicsLayer {
            alpha = progress.value
            translationY = (1f - progress.value) * 24.dp.toPx()
        },
        content = { content() },
    )
}
