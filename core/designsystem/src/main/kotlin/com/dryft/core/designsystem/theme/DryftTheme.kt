package com.dryft.core.designsystem.theme

import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * The live circadian accent (design-spec §8) for the current composition. Defaults to the static
 * indigo anchor; [com.dryft.core.designsystem.glow.AmbientGlowCanvas] provides the drifting live value
 * so glass + icons can tint from it. Consumers must never read it as a performance signal.
 */
val LocalCircadianAccent = compositionLocalOf { DryftColors.IndigoAnchor }

/**
 * The single entry point every Dryft screen sits on: dark money-terminal scheme + Inter tabular type +
 * M3 Expressive springs (interruptible/retargetable motion). Also provides [LocalSpacing] and a default
 * [LocalCircadianAccent].
 */
@Composable
fun DryftTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalSpacing provides Spacing()) {
        MaterialExpressiveTheme(
            colorScheme = DryftColorScheme,
            motionScheme = MotionScheme.expressive(),
            typography = DryftTypography,
            content = content,
        )
    }
}
