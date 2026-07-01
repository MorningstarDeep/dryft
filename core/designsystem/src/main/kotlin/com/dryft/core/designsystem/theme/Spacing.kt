package com.dryft.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 8pt grid (design-spec §8). Read via `LocalSpacing.current`. */
@Immutable
data class Spacing(
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 24.dp,
    val xl: Dp = 32.dp,
    val xxl: Dp = 48.dp,
    val screenMargin: Dp = 16.dp,
    val cardGutter: Dp = 16.dp,      // 24.dp when cards are info-dense
    val minTouchTarget: Dp = 48.dp,  // accessibility floor
)

val LocalSpacing = staticCompositionLocalOf { Spacing() }
