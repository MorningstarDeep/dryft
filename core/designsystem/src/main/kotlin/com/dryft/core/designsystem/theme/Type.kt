package com.dryft.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.dryft.core.designsystem.R

/**
 * Inter, variable, **tabular lining figures** (design-spec §8). Tabular figures (`tnum`) are essential
 * for the odometer so digit columns don't jitter as values roll. Bundled (OFL), never downloaded.
 */
@OptIn(ExperimentalTextApi::class)
private fun interWeight(w: Int) = Font(
    resId = R.font.inter_variable,
    weight = FontWeight(w),
    variationSettings = FontVariation.Settings(FontWeight(w), FontStyle.Normal),
)

val InterFamily = FontFamily(
    interWeight(400),
    interWeight(500),
    interWeight(600),
    interWeight(700),
)

private val base = Typography()

/** Inter + tabular figures; optional size override. No thin weights under ~13sp. */
private fun TextStyle.dryft(size: TextUnit? = null): TextStyle = copy(
    fontFamily = InterFamily,
    fontFeatureSettings = "tnum",
    fontSize = size ?: fontSize,
)

val DryftTypography = Typography(
    displayLarge = base.displayLarge.dryft(60.sp), // hero balance (~48–64)
    displayMedium = base.displayMedium.dryft(),
    displaySmall = base.displaySmall.dryft(),
    headlineLarge = base.headlineLarge.dryft(),
    headlineMedium = base.headlineMedium.dryft(),
    headlineSmall = base.headlineSmall.dryft(),
    titleLarge = base.titleLarge.dryft(),
    titleMedium = base.titleMedium.dryft(),
    titleSmall = base.titleSmall.dryft(),
    bodyLarge = base.bodyLarge.dryft(),
    bodyMedium = base.bodyMedium.dryft(),
    bodySmall = base.bodySmall.dryft(),
    labelLarge = base.labelLarge.dryft(),
    labelMedium = base.labelMedium.dryft(13.sp), // was 12sp
    labelSmall = base.labelSmall.dryft(13.sp),   // was 11sp — floor at 13sp
)
