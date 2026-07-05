package com.dryft.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dryft.core.designsystem.theme.DryftColors
import com.dryft.core.designsystem.theme.LocalCircadianAccent

/**
 * The thin, calm, **monotonic** drain bar (design-spec §4): a low track with a [fraction]-wide fill in the
 * live circadian accent. Draw-phase only (`drawBehind`) — GPU-cheap, no recompose in a loop. The accent
 * stays calm — **never alarm-red** (no-shame rule). Monotonic is the caller's contract: [fraction] is the
 * clock-remaining share, which only decreases until it resets at midnight.
 */
@Composable
fun DrainBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    height: Dp = 4.dp,
    color: Color = LocalCircadianAccent.current,
    track: Color = DryftColors.Elevated,
) {
    val f = fraction.coerceIn(0f, 1f)
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .drawBehind {
                drawRect(track)
                drawRect(color, size = size.copy(width = size.width * f))
            },
    )
}
