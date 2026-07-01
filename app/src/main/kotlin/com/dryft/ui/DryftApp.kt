package com.dryft.ui

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.dryft.core.designsystem.icon.DryftIcon
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dryft.core.designsystem.glow.ambientGlow
import com.dryft.core.designsystem.glow.rememberCircadianAccentColor
import com.dryft.core.designsystem.glow.rememberCurrentMinuteOfDay
import com.dryft.core.designsystem.perf.QualityTier
import com.dryft.core.designsystem.perf.rememberQualityTier
import com.dryft.core.designsystem.theme.LocalCircadianAccent
import com.dryft.core.designsystem.theme.LocalReduceMotion
import com.dryft.core.designsystem.theme.LocalReduceTransparency
import com.dryft.core.designsystem.theme.LocalStaticAccent
import androidx.compose.runtime.CompositionLocalProvider
import com.dryft.ui.shell.BottomNav
import com.dryft.ui.shell.DryftNavHost
import com.dryft.ui.shell.Route
import com.dryft.ui.shell.ShellPrefs
import com.dryft.ui.shell.navigateTab
import dev.chrisbanes.haze.hazeSource
import com.dryft.core.designsystem.glass.rememberGlassState

/**
 * The app shell (design-spec §3): the value-glow background, the NavHost of top-level tabs + Profile /
 * Debug / Gallery, and the glass bottom nav — all inside ONE [SharedTransitionLayout] so drill-downs can
 * morph across destinations (Task D3). The circadian accent is computed once here and provided to the
 * whole tree (so the nav, outside the glow, tints from the same value). Predictive back is on by default
 * (Navigation-Compose 2.9 on Android 15+).
 *
 * Haze: the glow + content carry `hazeSource`; the bottom nav is a sibling drawn on top with `hazeEffect`,
 * so it blurs the backdrop rather than feeding back into itself.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun DryftApp() {
    // Signal "fully drawn" so Macrobenchmark's startActivityAndWait returns promptly (and real startup
    // metrics are accurate) — the ambient glow keeps frames flowing, so idle-wait alone can stall.
    androidx.activity.compose.ReportDrawn()

    val nav = rememberNavController()
    val prefs = remember { ShellPrefs() }
    val hazeState = rememberGlassState()

    CompositionLocalProvider(
        LocalReduceMotion provides prefs.reduceMotion,
        LocalReduceTransparency provides prefs.reduceTransparency,
        LocalStaticAccent provides prefs.staticAccent,
    ) {
        val minute = rememberCurrentMinuteOfDay()
        val accent = rememberCircadianAccentColor(minute)
        val dim = if (rememberQualityTier() == QualityTier.REDUCED) 0.7f else 1f

        CompositionLocalProvider(LocalCircadianAccent provides accent) {
            SharedTransitionLayout {
                val backStackEntry by nav.currentBackStackEntryAsState()
                val route = backStackEntry?.destination?.route
                val showBar = route in Route.topLevel

                Box(Modifier.fillMaxSize()) {
                    // Background: glow + content = the haze source.
                    Box(
                        Modifier
                            .fillMaxSize()
                            .ambientGlow(accent, remainingFraction = 0.7f, dim = dim) // P3 wires the real balance
                            .hazeSource(hazeState),
                    ) {
                        DryftNavHost(nav, this@SharedTransitionLayout, prefs, Modifier.fillMaxSize())
                    }
                    // Overlay: glass nav (the haze effect), only on top-level destinations.
                    if (showBar) {
                        BottomNav(
                            hazeState = hazeState,
                            currentRoute = route,
                            onSelect = { nav.navigateTab(it) },
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                        // Header avatar → Profile (design-spec §3: not a tab).
                        DryftIcon(
                            icon = DryftIcon.Avatar,
                            contentDescription = "Profile",
                            tint = LocalCircadianAccent.current,
                            size = 30.dp,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .statusBarsPadding()
                                .padding(16.dp)
                                .clickable { nav.navigate(Route.PROFILE) },
                        )
                    }
                }
            }
        }
    }
}
