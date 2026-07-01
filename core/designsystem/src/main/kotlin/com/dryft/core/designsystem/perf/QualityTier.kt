package com.dryft.core.designsystem.perf

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.dryft.core.designsystem.theme.LocalStaticAccent
import kotlinx.coroutines.delay

/**
 * The adaptive quality ladder (design-spec §11 Battery). ONE switch that the glow, glass, and springs
 * read so beauty degrades gracefully under battery / power-save / thermal pressure — never a jarring cliff.
 *
 * - [FULL] — glow + blur + springs.
 * - [REDUCED] — lower glow-fps + thinner/less blur.
 * - [STATIC] — no ambient animation, opaque scrim, snap motion (also the static-accent choice).
 */
enum class QualityTier { FULL, REDUCED, STATIC }

/**
 * Frame-rate budget (design-spec §11): the ambient glow drifts over hours, interactions are brief.
 * Feed these to the platform `Modifier.preferredFrameRate(Float)` (androidx.compose.ui) — the system
 * clamps to the nearest supported rate, so LOW passively saves display power (Adaptive Refresh Rate).
 */
const val FRAME_RATE_AMBIENT = 30f
const val FRAME_RATE_INTERACTIVE = 120f

/**
 * Resolves the live [QualityTier] from battery level, power-save mode, thermal headroom, and the
 * static-accent preference. Observes power-save + battery changes; samples thermal headroom slowly.
 */
@Composable
fun rememberQualityTier(): QualityTier {
    val context = LocalContext.current
    val staticAccent = LocalStaticAccent.current
    val powerManager = remember(context) { context.getSystemService(Context.POWER_SERVICE) as PowerManager }

    var powerSave by remember { mutableStateOf(powerManager.isPowerSaveMode) }
    var batteryPct by remember { mutableIntStateOf(batteryPercent(context)) }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                powerSave = powerManager.isPowerSaveMode
                batteryPct = batteryPercent(context)
            }
        }
        val filter = IntentFilter().apply {
            addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
            addAction(Intent.ACTION_BATTERY_CHANGED)
        }
        context.registerReceiver(receiver, filter)
        onDispose { context.unregisterReceiver(receiver) }
    }

    val thermal = rememberThermalHeadroom(powerManager)

    return when {
        staticAccent -> QualityTier.STATIC
        powerSave || batteryPct in 1..10 || thermal >= 0.9f -> QualityTier.STATIC
        batteryPct in 1..25 || thermal >= 0.75f -> QualityTier.REDUCED
        else -> QualityTier.FULL
    }
}

private fun batteryPercent(context: Context): Int {
    val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager ?: return 100
    return bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).takeIf { it in 0..100 } ?: 100
}

/** Thermal headroom (API 30+): proactively degrade *before* the OS throttles. 0f when unavailable. */
@Composable
private fun rememberThermalHeadroom(pm: PowerManager): Float {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return 0f
    var headroom by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(pm) {
        while (true) {
            headroom = runCatching { pm.getThermalHeadroom(0) }.getOrNull()
                ?.takeIf { !it.isNaN() } ?: 0f
            delay(30_000) // headroom changes slowly; sampling cost is negligible
        }
    }
    return headroom
}
