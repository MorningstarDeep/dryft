package com.dusk.core.designsystem.theme

import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * The live circadian accent (design-spec §8) for the current composition. Defaults to the static
 * indigo anchor; [com.dusk.core.designsystem.glow.AmbientGlowCanvas] provides the drifting live value
 * so glass + icons can tint from it. Consumers must never read it as a performance signal.
 */
val LocalCircadianAccent = compositionLocalOf { DuskColors.IndigoAnchor }

/**
 * The single entry point every Dusk screen sits on: dark money-terminal scheme + Inter tabular type +
 * M3 Expressive springs (interruptible/retargetable motion). Also provides [LocalSpacing] and a default
 * [LocalCircadianAccent].
 */
@Composable
fun DuskTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalSpacing provides Spacing()) {
        MaterialExpressiveTheme(
            colorScheme = DuskColorScheme,
            motionScheme = MotionScheme.expressive(),
            typography = DuskTypography,
            content = content,
        )
    }
}
