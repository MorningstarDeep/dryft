package com.dryft.core.designsystem.glow

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.dryft.core.designsystem.circadian.CircadianAccent
import com.dryft.core.designsystem.perf.QualityTier
import com.dryft.core.designsystem.perf.rememberQualityTier
import com.dryft.core.designsystem.theme.DryftColors
import com.dryft.core.designsystem.theme.LocalCircadianAccent
import com.dryft.core.designsystem.theme.LocalStaticAccent
import kotlinx.coroutines.delay
import java.util.Calendar

/**
 * The live circadian accent for [minuteOfDay] (design-spec §8) — frozen to the indigo anchor under the
 * static-accent preference or [QualityTier.STATIC]. Compute once at the app root and provide it via
 * [LocalCircadianAccent] so glass + icons (even chrome outside the glow) tint from the same value.
 */
@Composable
fun rememberCircadianAccentColor(minuteOfDay: Int): Color {
    val tier = rememberQualityTier()
    val frozen = LocalStaticAccent.current || tier == QualityTier.STATIC
    return if (frozen) DryftColors.IndigoAnchor else Color(CircadianAccent.accentAt(minuteOfDay).toInt())
}

/**
 * Draws the signature value-glow behind content (design-spec §2/§11): a single radial pass whose color is
 * the circadian [accent] and whose radius + intensity track [remainingFraction] (fuller/warmer when high,
 * receding/cooling as you spend down). Drawn in the **draw phase** (`drawWithCache`/`onDrawBehind`) with
 * no per-frame loop; requests a LOW frame rate. [dim] (< 1) recedes it under [QualityTier.REDUCED].
 */
fun Modifier.ambientGlow(
    accent: Color,
    remainingFraction: Float,
    dim: Float = 1f,
    base: Color = DryftColors.Base,
): Modifier =
    this
        // No preferredFrameRate here: adaptive-refresh switching flickers on some panels when animating
        // content (the odometer/moving glow) shares the surface. Steady rate > micro-optimized rate.
        .drawWithCache {
            val fraction = remainingFraction.coerceIn(0f, 1f)
            // A restrained glow — a whisper of the accent from the top, not a wash. Scoped to the Today
            // hero card (design-spec §4, revised): the glow sets atmosphere on the one surface that owns
            // the balance, and [base] lets that card sit slightly elevated over the solid app background.
            val center = Offset(size.width * 0.5f, size.height * 0.10f)
            val radius = size.maxDimension * (0.70f + 0.45f * fraction)
            val peak = (0.10f + 0.16f * fraction) * dim
            val brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to accent.copy(alpha = peak),
                    0.45f to accent.copy(alpha = peak * 0.4f),
                    1.0f to Color.Transparent,
                ),
                center = center,
                radius = radius,
            )
            onDrawBehind {
                drawRect(base)  // surface (Base app-wide, or an elevated card surface)
                drawRect(brush) // single glow pass, no stacked overdraw
            }
        }

/**
 * Self-contained value-glow surface: computes the accent, draws the glow, and provides
 * [LocalCircadianAccent] to [content]. Handy for the Design Gallery's scrubbable demo. The app shell
 * instead computes the accent once at the root (see [rememberCircadianAccentColor] + [ambientGlow]).
 */
@Composable
fun AmbientGlowCanvas(
    minuteOfDay: Int,
    remainingFraction: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val tier = rememberQualityTier()
    val accent = rememberCircadianAccentColor(minuteOfDay)
    val dim = if (tier == QualityTier.REDUCED) 0.7f else 1f
    Box(modifier.ambientGlow(accent, remainingFraction, dim)) {
        CompositionLocalProvider(LocalCircadianAccent provides accent, content = content)
    }
}

/**
 * Current local minute-of-day [0,1440), re-read on each minute boundary. **Lifecycle-paused**: the ticker
 * only runs while RESUMED, so a backgrounded / screen-off app never wakes to update an unseen glow.
 */
@Composable
fun rememberCurrentMinuteOfDay(): Int {
    var minute by remember { mutableIntStateOf(localMinuteOfDay()) }
    val owner = LocalLifecycleOwner.current
    androidx.compose.runtime.LaunchedEffect(owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                minute = localMinuteOfDay()
                delay(60_000L - System.currentTimeMillis() % 60_000L) // align to the next minute
            }
        }
    }
    return minute
}

private fun localMinuteOfDay(): Int {
    val c = Calendar.getInstance()
    return c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)
}
