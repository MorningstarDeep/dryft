package com.dryft.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Dryft palette (design-spec §8). Dark, layered — elevation is a lighter surface, never a shadow.
 * The live accent is NOT here: it drifts through the circadian cycle (see [com.dryft.core.designsystem.circadian])
 * and is provided per-composition via [LocalCircadianAccent]. The value below is only the static
 * indigo/twilight brand anchor used as the default + static-accent fallback.
 */
object DryftColors {
    // Surface ramp — Well → Base → Card → Elevated → Overlay (elevation = lighter, never shadow).
    val Well = Color(0xFF0A0B0E)      // recessed zones (heatmap/chart/statement backdrops) — one step below Base
    val Base = Color(0xFF0D0E12)
    val Card = Color(0xFF16181F)
    val Elevated = Color(0xFF1E212B)
    val Overlay = Color(0xFF262A36)

    // Hairlines — the ruled lines of "the living statement" (design-direction 2026-07).
    val Hairline = Color(0xFF232733)
    val HairlineStrong = Color(0xFF2E3342)

    // Text — comfort-based contrast (off-white, never pure white).
    val TextHigh = Color(0xFFECECF1)
    val TextMedium = Color(0xFFA6A8B3)
    val TextFaint = Color(0xFF868A98)  // the 4.5:1 FLOOR tier for informational labels/metadata
    val TextLow = Color(0xFF6E707C)    // disabled/placeholder ONLY (below 4.5:1 — do not use for info text)

    // Neutral trend — one slate for ↑/↓/→. Never green/red (design-spec §6/§8).
    val NeutralTrend = Color(0xFF8A8D9A)

    // Warnings use amber, sparingly. No alarm red anywhere.
    val Amber = Color(0xFFE0A83A)

    // Brand anchor — indigo/twilight. The STATIC interaction colour (buttons, links, avatar): never drifts.
    val IndigoAnchor = Color(0xFF9A9AF2)

    // Sealed / archival / record moments only (nightly seal, Day-Type, ★ biggest holding, records). Earned.
    val SealGold = Color(0xFFC9A96A)
}

/** The one dark scheme every screen sits on. Primary = static indigo anchor (live accent is separate). */
val DryftColorScheme = darkColorScheme(
    primary = DryftColors.IndigoAnchor,
    onPrimary = DryftColors.Base,
    background = DryftColors.Base,
    onBackground = DryftColors.TextHigh,
    surface = DryftColors.Card,
    onSurface = DryftColors.TextHigh,
    surfaceVariant = DryftColors.Elevated,
    onSurfaceVariant = DryftColors.TextMedium,
    surfaceContainerHighest = DryftColors.Overlay,
    outline = DryftColors.TextLow,
    error = DryftColors.Amber,
    onError = DryftColors.Base,
)
