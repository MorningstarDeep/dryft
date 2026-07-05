package com.dryft.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.dryft.core.designsystem.R

/**
 * Two families, deliberate split (design-spec §8 + typography research):
 * - **Inter**, variable, **tabular lining figures** — all data + numbers (the odometer needs `tnum` so
 *   digit columns don't jitter) + body + small labels.
 * - **Space Grotesk**, variable — the expressive "voice" register (greeting, headlines, the wordmark):
 *   a grotesk with terminal/fintech character that breaks Inter's monotony without hurting legibility.
 * Both bundled (OFL), never downloaded at runtime.
 */
@OptIn(ExperimentalTextApi::class)
private fun interWeight(w: Int) = Font(
    resId = R.font.inter_variable,
    weight = FontWeight(w),
    variationSettings = FontVariation.Settings(FontWeight(w), FontStyle.Normal),
)

@OptIn(ExperimentalTextApi::class)
private fun groteskWeight(w: Int) = Font(
    resId = R.font.space_grotesk,
    weight = FontWeight(w),
    variationSettings = FontVariation.Settings(FontWeight(w), FontStyle.Normal),
)

val InterFamily = FontFamily(interWeight(400), interWeight(500), interWeight(600), interWeight(700))
val SpaceGroteskFamily = FontFamily(groteskWeight(400), groteskWeight(500), groteskWeight(600), groteskWeight(700))

private val base = Typography()

// Trim the extra leading top/bottom so large display type sits optically centered (a subtle craft detail).
private val tightHeight = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.Both,
)

/** Inter + tabular figures; optional size override. No thin weights under ~13sp. */
private fun TextStyle.inter(size: TextUnit? = null): TextStyle = copy(
    fontFamily = InterFamily,
    fontFeatureSettings = "tnum",
    fontSize = size ?: fontSize,
)

/** Space Grotesk display/voice styling with negative tracking for a tight, editorial set. */
private fun TextStyle.grotesk(size: TextUnit? = null, weight: FontWeight = FontWeight.Medium, tracking: TextUnit = (-0.02).em): TextStyle = copy(
    fontFamily = SpaceGroteskFamily,
    fontWeight = weight,
    fontSize = size ?: fontSize,
    letterSpacing = tracking,
    lineHeightStyle = tightHeight,
)

val DryftTypography = Typography(
    // Numbers (odometer/balance) — Inter tabular, tight tracking, no leading so the big figure sits clean.
    displayLarge = base.displayLarge.inter(58.sp).copy(
        fontWeight = FontWeight.SemiBold, letterSpacing = (-0.02).em, lineHeight = 60.sp, lineHeightStyle = tightHeight,
    ),
    displayMedium = base.displayMedium.inter().copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.02).em),
    displaySmall = base.displaySmall.inter().copy(fontWeight = FontWeight.Medium, letterSpacing = (-0.01).em),
    // Voice register — Space Grotesk (greeting, section headers).
    headlineLarge = base.headlineLarge.grotesk(weight = FontWeight.SemiBold),
    headlineMedium = base.headlineMedium.grotesk(30.sp, FontWeight.Medium),
    headlineSmall = base.headlineSmall.grotesk(weight = FontWeight.Medium),
    // Titles/values — Inter (app names, card values; dense, neutral, legible).
    titleLarge = base.titleLarge.inter().copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.01).em),
    titleMedium = base.titleMedium.inter().copy(fontWeight = FontWeight.Medium),
    titleSmall = base.titleSmall.inter().copy(fontWeight = FontWeight.Medium),
    bodyLarge = base.bodyLarge.inter(),
    bodyMedium = base.bodyMedium.inter(),
    bodySmall = base.bodySmall.inter(),
    // Small-caps labels — Inter with positive tracking (the ledger/label look).
    labelLarge = base.labelLarge.inter().copy(fontWeight = FontWeight.Medium, letterSpacing = 0.04.em),
    labelMedium = base.labelMedium.inter(13.sp).copy(fontWeight = FontWeight.Medium, letterSpacing = 0.08.em),
    labelSmall = base.labelSmall.inter(13.sp).copy(fontWeight = FontWeight.Medium, letterSpacing = 0.1.em),
)
