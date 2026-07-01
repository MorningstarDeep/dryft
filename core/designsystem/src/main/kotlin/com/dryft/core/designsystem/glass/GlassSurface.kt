package com.dryft.core.designsystem.glass

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.dryft.core.designsystem.perf.QualityTier
import com.dryft.core.designsystem.perf.rememberQualityTier
import com.dryft.core.designsystem.theme.DryftColors
import com.dryft.core.designsystem.theme.LocalCircadianAccent
import com.dryft.core.designsystem.theme.LocalReduceTransparency
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.rememberHazeState

/** Re-export so screens obtain the shared backdrop state without importing Haze directly. */
@Composable
fun rememberGlassState(): HazeState = rememberHazeState()

/**
 * Targeted glassmorphism (design-spec §5) on Haze. A frosted surface that **catches the circadian glow**
 * (a whisper of [LocalCircadianAccent] tints it) over a **barrier layer** so text stays >= 4.5:1.
 *
 * Single blur pass — never stacked (overdraw). Falls back to an **opaque scrim** under reduce-transparency,
 * [QualityTier.STATIC] (power-save / low battery / thermal), or below Android 12 (RenderEffect is API 31+).
 * Under [QualityTier.REDUCED] the blur thins. Use on chrome + floating surfaces only (nav bar, cards,
 * sheets, modals) — never under the hero numbers or dense ledger rows.
 *
 * The backdrop (scrolling content behind) must carry `Modifier.hazeSource(state)` with the same [state].
 */
@Composable
fun GlassSurface(
    state: HazeState,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    content: @Composable BoxScope.() -> Unit,
) {
    val tier = rememberQualityTier()
    val accent = LocalCircadianAccent.current
    val opaque = LocalReduceTransparency.current ||
        tier == QualityTier.STATIC ||
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S

    val surface = if (opaque) {
        // Opaque scrim: solid low-opacity fill, no blur — crisp text, zero GPU blur cost.
        modifier.clip(shape).background(DryftColors.Elevated.copy(alpha = 0.97f))
    } else {
        val blurRadius = if (tier == QualityTier.REDUCED) 16.dp else 30.dp
        modifier.clip(shape).hazeEffect(
            state = state,
            style = HazeStyle(
                backgroundColor = DryftColors.Base,
                tints = listOf(
                    HazeTint(DryftColors.Elevated.copy(alpha = 0.22f)), // barrier — text contrast
                    HazeTint(accent.copy(alpha = 0.06f)),               // catches the circadian glow
                ),
                blurRadius = blurRadius,
                fallbackTint = HazeTint(DryftColors.Elevated.copy(alpha = 0.85f)),
            ),
        )
    }
    Box(surface, content = content)
}
