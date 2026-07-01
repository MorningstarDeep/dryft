package com.dryft.core.designsystem.icon

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dryft.core.designsystem.R
import com.dryft.core.designsystem.motion.DryftMotion
import com.dryft.core.designsystem.motion.rememberReducedMotion

/**
 * The P2 named-icon set (design-spec §8: Material Symbols Rounded, variable). Codepoints are subset into
 * the bundled font — re-run the subset (res/font/README) when a screen adds an icon. The custom **FILL**
 * axis is what makes a tab select a spring outlined->filled morph (an Expressive micro-interaction you
 * can't get from a static SVG set).
 */
enum class DryftIcon(val codepoint: Int) {
    Today(0xe9b2),      // home
    Merchants(0xea12),  // storefront
    Story(0xe666),      // auto_stories
    Avatar(0xf20b),     // account_circle
    Back(0xe5c4),       // arrow_back
    Settings(0xe8b8),   // settings
    Debug(0xe868),      // bug_report
    Gallery(0xe40a),    // palette
    // in the subset, ready for later phases:
    Person(0xf0d3), MenuBook(0xea19), Tune(0xe429), GridView(0xe9b0), Dashboard(0xe871),
}

/**
 * Renders a Material Symbols glyph. [selected] springs the FILL axis 0->1 (outlined->filled) via
 * `MotionScheme.expressive()`; reduce-motion snaps. Pass `tint = LocalCircadianAccent.current` for the
 * circadian tint (identity/atmosphere only — never a performance signal).
 *
 * ponytail: per-frame typeface rebuild during the brief select morph (a one-shot ~300ms transition on
 * one small glyph, not a continuous loop). If a device fails to render the FILL axis, fall back to two
 * static glyphs (outlined/filled) cross-faded — verify in the Design Gallery.
 */
@OptIn(ExperimentalTextApi::class)
@Composable
fun DryftIcon(
    icon: DryftIcon,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    tint: Color = LocalContentColor.current,
    size: Dp = 24.dp,
    weight: Int = 400,
) {
    val target = if (selected) 1f else 0f
    val fill = if (rememberReducedMotion()) target
    else animateFloatAsState(target, DryftMotion.spatial(), label = "icon-fill").value

    val family = FontFamily(
        Font(
            resId = R.font.material_symbols_rounded,
            variationSettings = FontVariation.Settings(
                FontVariation.Setting("FILL", fill),
                FontVariation.Setting("wght", weight.toFloat()),
                FontVariation.Setting("GRAD", 0f),
                FontVariation.Setting("opsz", size.value),
            ),
        ),
    )

    val sizeSp = with(LocalDensity.current) { size.toSp() }
    Text(
        text = String(Character.toChars(icon.codepoint)),
        fontFamily = family,
        fontSize = sizeSp,
        color = tint,
        modifier = modifier.then(
            if (contentDescription != null) {
                Modifier.semantics { this.contentDescription = contentDescription }
            } else {
                Modifier.clearAndSetSemantics {}
            },
        ),
    )
}
