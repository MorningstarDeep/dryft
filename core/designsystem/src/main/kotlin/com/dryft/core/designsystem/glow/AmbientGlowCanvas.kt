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
import androidx.compose.ui.preferredFrameRate
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.dryft.core.designsystem.circadian.CircadianAccent
import com.dryft.core.designsystem.perf.FRAME_RATE_AMBIENT
import com.dryft.core.designsystem.perf.QualityTier
import com.dryft.core.designsystem.perf.rememberQualityTier
import com.dryft.core.designsystem.theme.DryftColors
import com.dryft.core.designsystem.theme.LocalCircadianAccent
import com.dryft.core.designsystem.theme.LocalStaticAccent
import kotlinx.coroutines.delay
import java.util.Calendar

/**
 * The signature value-glow canvas (design-spec §2/§11): a soft radial glow behind content whose
 * **hue follows the circadian cycle** (time of day) and whose **radius + intensity track the remaining
 * balance** (fuller/warmer when high, receding/cooling as you spend down). Money-framed atmosphere,
 * never a clock.
 *
 * Frugal by construction: the hue drifts <=2/channel per minute (invisible), so there is NO per-frame
 * animation loop — the glow is redrawn only when the minute ticks or [remainingFraction] changes, in the
 * **draw phase** (`drawWithCache`/`onDrawBehind`), and the surface requests a LOW frame rate. The clock
 * ticker is lifecycle-paused (stops when backgrounded / screen-off). Under [QualityTier.STATIC] (power-save,
 * low battery, thermal, or the static-accent preference) it anchors to indigo with no clock read.
 *
 * Provides [LocalCircadianAccent] to [content] so glass + icons tint from the same live accent.
 */
@Composable
fun AmbientGlowCanvas(
    minuteOfDay: Int,
    remainingFraction: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val tier = rememberQualityTier()
    val staticAccent = LocalStaticAccent.current
    val frozen = staticAccent || tier == QualityTier.STATIC

    val accent: Color = if (frozen) {
        DryftColors.IndigoAnchor
    } else {
        Color(CircadianAccent.accentAt(minuteOfDay).toInt())
    }

    // Dimmer/receded when quality is reduced or the balance is low (the "cooling" as you spend down).
    val tierScale = if (tier == QualityTier.REDUCED) 0.7f else 1f
    val fraction = remainingFraction.coerceIn(0f, 1f)

    Box(
        modifier
            .preferredFrameRate(FRAME_RATE_AMBIENT) // ambient drifts over hours — never hold 120Hz
            .drawWithCache {
                val center = Offset(size.width * 0.5f, size.height * 0.30f)
                val radius = size.maxDimension * (0.55f + 0.45f * fraction)
                val peak = (0.14f + 0.30f * fraction) * tierScale
                val brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to accent.copy(alpha = peak),
                        0.55f to accent.copy(alpha = peak * 0.45f),
                        1.0f to Color.Transparent,
                    ),
                    center = center,
                    radius = radius,
                )
                onDrawBehind {
                    drawRect(DryftColors.Base) // true-dark OLED base
                    drawRect(brush)            // single glow pass, no stacked overdraw
                }
            }
    ) {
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
