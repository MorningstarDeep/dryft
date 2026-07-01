package com.dryft.core.designsystem.motion

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset

/** Which way the whole number moved — derived from the FULL value, not any single digit. */
enum class RollDirection { UP, DOWN, NONE }

/** Pure, JVM-testable odometer maths (digit decomposition + roll direction). No Android. */
object OdometerMath {
    /** Digits of [value] most-significant-first, left-padded with zeros to at least [minDigits]. */
    fun digitsOf(value: Long, minDigits: Int = 1): List<Int> {
        val digits = kotlin.math.abs(value).toString().map { it - '0' }
        if (digits.size >= minDigits) return digits
        return List(minDigits - digits.size) { 0 } + digits
    }

    /** Roll direction of the whole number (so 319 -> 320 rolls UP even though the ones digit drops). */
    fun direction(old: Long, new: Long): RollDirection = when {
        new > old -> RollDirection.UP
        new < old -> RollDirection.DOWN
        else -> RollDirection.NONE
    }
}

private sealed interface Slot {
    data class Digit(val d: Int) : Slot
    data object Sep : Slot
}

private fun slots(digits: List<Int>, grouping: Boolean): List<Slot> {
    if (!grouping) return digits.map { Slot.Digit(it) }
    val n = digits.size
    val out = ArrayList<Slot>(n + n / 3)
    digits.forEachIndexed { i, d ->
        if (i > 0 && (n - i) % 3 == 0) out.add(Slot.Sep)
        out.add(Slot.Digit(d))
    }
    return out
}

/**
 * The money-native balance roll (design-spec §11): each digit slides vertically on an M3 Expressive
 * spring, direction from the full number. Inter **tabular** figures keep column widths from jittering.
 * Reduce-motion collapses to an instant swap. Grouping inserts thousands separators.
 */
@Composable
fun Odometer(
    value: Long,
    modifier: Modifier = Modifier,
    minDigits: Int = 1,
    grouping: Boolean = true,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
) {
    val reduced = rememberReducedMotion()
    var previous by remember { mutableStateOf(value) }
    val direction = OdometerMath.direction(previous, value)
    LaunchedEffect(value) { previous = value }

    val spring = DryftMotion.spatial<IntOffset>()

    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        slots(OdometerMath.digitsOf(value, minDigits), grouping).forEach { slot ->
            when (slot) {
                is Slot.Sep -> Text(",", style = style, color = color)
                is Slot.Digit -> AnimatedContent(
                    targetState = slot.d,
                    transitionSpec = {
                        when {
                            reduced -> EnterTransition.None togetherWith ExitTransition.None
                            direction == RollDirection.DOWN ->
                                (slideInVertically(spring) { -it } + fadeIn())
                                    .togetherWith(slideOutVertically(spring) { it } + fadeOut())
                            else ->
                                (slideInVertically(spring) { it } + fadeIn())
                                    .togetherWith(slideOutVertically(spring) { -it } + fadeOut())
                        }
                    },
                    label = "odometer-digit",
                ) { d -> Text(d.toString(), style = style, color = color) }
            }
        }
    }
}
