package com.dryft.core.designsystem.motion

import android.provider.Settings
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import com.dryft.core.designsystem.theme.LocalReduceMotion

/**
 * Motion foundation (design-spec §11). Springs are pulled from `MotionScheme.expressive()` (via
 * [DryftMotion]) so all motion is physical, consistent, and interruptible/retargetable. Reduce-motion
 * collapses springs to snap()+haptic; the in-app toggle ([LocalReduceMotion]) is OR'd with the OS setting.
 */

/** True when animation should collapse to instant + haptic (OS "remove animations" OR the in-app toggle). */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    val systemOff = remember(context) {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    return LocalReduceMotion.current || systemOff
}

/** A soft haptic tick for key moments (transaction posts, stamp, reduce-motion state changes). */
@Composable
fun rememberHapticTick(): () -> Unit {
    val haptic = LocalHapticFeedback.current
    return remember(haptic) { { haptic.performHapticFeedback(HapticFeedbackType.LongPress) } }
}

/**
 * The single place motion pulls its spring tokens from — M3 Expressive (design-spec §11). Generic so
 * any animated type (Float, IntOffset, Color…) gets the same physical, retargetable spring.
 */
object DryftMotion {
    @Composable fun <T> spatial(): FiniteAnimationSpec<T> = MaterialTheme.motionScheme.defaultSpatialSpec()
    @Composable fun <T> spatialFast(): FiniteAnimationSpec<T> = MaterialTheme.motionScheme.fastSpatialSpec()
    @Composable fun <T> effects(): FiniteAnimationSpec<T> = MaterialTheme.motionScheme.defaultEffectsSpec()
}
