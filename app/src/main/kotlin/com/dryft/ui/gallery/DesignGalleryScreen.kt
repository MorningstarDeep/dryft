package com.dryft.ui.gallery

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dryft.core.designsystem.circadian.CircadianAccent
import com.dryft.core.designsystem.glass.GlassSurface
import com.dryft.core.designsystem.glass.rememberGlassState
import com.dryft.core.designsystem.glow.AmbientGlowCanvas
import com.dryft.core.designsystem.icon.DryftIcon
import com.dryft.core.designsystem.motion.Odometer
import com.dryft.core.designsystem.motion.PostingRow
import com.dryft.core.designsystem.motion.Stamp
import com.dryft.core.designsystem.motion.StaggeredReveal
import com.dryft.core.designsystem.theme.DryftColors
import com.dryft.core.designsystem.theme.LocalCircadianAccent
import com.dryft.perf.rememberJankReporter
import com.dryft.ui.shell.ShellPrefs
import dev.chrisbanes.haze.hazeSource

private const val HERO_KEY = "gallery-hero-card"

/**
 * The Design Gallery — the P2 proof (design-spec §1.7). Every foundation piece, buttery, on one screen:
 * the scrubbable circadian glow, glass over scrolling content, the odometer, staggered/posting/stamp
 * motion, a shared-element drill-down + predictive back, live a11y/frugality toggles, and a jank overlay.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun DesignGalleryScreen(
    animatedScope: AnimatedContentScope,
    sharedScope: SharedTransitionScope,
    prefs: ShellPrefs,
    onBack: () -> Unit,
    onOpenDetail: () -> Unit,
) {
    val jank = rememberJankReporter()
    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DryftIcon(DryftIcon.Back, "Back", tint = DryftColors.TextHigh,
                modifier = Modifier.clickable(onClick = onBack).padding(4.dp))
            Text("Design Gallery", style = MaterialTheme.typography.headlineSmall,
                color = DryftColors.TextHigh, modifier = Modifier.padding(start = 8.dp))
        }

        // Live jank overlay — prove it, don't claim it.
        Text(
            "frames ${jank.totalFrames} · janky ${jank.jankyFrames} (${"%.1f".format(jank.jankPercent)}%) · last ${"%.1f".format(jank.lastFrameMs)}ms",
            style = MaterialTheme.typography.labelMedium, color = DryftColors.TextMedium,
        )

        Section("Circadian value-glow — scrub the day") { CircadianGlowDemo() }
        Section("Odometer — full-number roll") { OdometerDemo() }
        Section("Glass over scrolling content") { GlassDemo() }
        Section("Motion — staggered · posting · stamp") { MotionDemo() }
        Section("Shared-element drill-down (+ predictive back)") {
            with(sharedScope) {
                Box(
                    Modifier
                        .sharedBounds(rememberSharedContentState(HERO_KEY), animatedScope)
                        .fillMaxWidth().height(120.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(LocalCircadianAccent.current.copy(alpha = 0.18f))
                        .clickable(onClick = onOpenDetail),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Tap to morph →", style = MaterialTheme.typography.titleMedium,
                        color = DryftColors.TextHigh)
                }
            }
        }
        Section("Live toggles (whole app honors these)") { TogglesDemo(prefs) }
        Spacer(Modifier.height(40.dp))
    }
}

/** The detail side of the shared-element drill-down; predictive back scrubs the morph home. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun GalleryDetailScreen(
    animatedScope: AnimatedContentScope,
    sharedScope: SharedTransitionScope,
    onBack: () -> Unit,
) {
    with(sharedScope) {
        Box(
            Modifier
                .sharedBounds(rememberSharedContentState(HERO_KEY), animatedScope)
                .fillMaxSize()
                .background(LocalCircadianAccent.current.copy(alpha = 0.18f))
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Same element, morphed", style = MaterialTheme.typography.headlineMedium,
                    color = DryftColors.TextHigh)
                Text("Tap or swipe back", style = MaterialTheme.typography.bodyMedium,
                    color = DryftColors.TextMedium, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title.uppercase(), style = MaterialTheme.typography.labelMedium, color = DryftColors.TextLow)
        content()
    }
}

@Composable
private fun CircadianGlowDemo() {
    var minute by remember { mutableFloatStateOf(720f) }
    var fraction by remember { mutableFloatStateOf(0.7f) }
    val m = minute.toInt()
    val argb = CircadianAccent.accentAt(m)
    val contrast = CircadianAccent.contrastOnBase(argb)
    val phase = CircadianAccent.phases.last { it.startMinute <= m }.name

    AmbientGlowCanvas(m, fraction, Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(20.dp))) {
        Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("%02d:%02d".format(m / 60, m % 60), style = MaterialTheme.typography.displaySmall,
                    color = LocalCircadianAccent.current, fontWeight = FontWeight.SemiBold)
                Text("$phase · contrast ${"%.1f".format(contrast)}:1",
                    style = MaterialTheme.typography.bodyMedium, color = DryftColors.TextHigh)
            }
        }
    }
    androidx.compose.material3.Slider(value = minute, onValueChange = { minute = it }, valueRange = 0f..1439f)
    Text("Remaining balance", style = MaterialTheme.typography.labelSmall, color = DryftColors.TextLow)
    androidx.compose.material3.Slider(value = fraction, onValueChange = { fraction = it }, valueRange = 0f..1f)
}

@Composable
private fun OdometerDemo() {
    var value by remember { mutableLongStateOf(86_400L) }
    Odometer(value, style = MaterialTheme.typography.displaySmall, color = LocalCircadianAccent.current)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { value = (value - 137).coerceAtLeast(0) }) { Text("−137") }
        Button(onClick = { value += 137 }) { Text("+137") }
        Button(onClick = { value = (1_000..99_999).random().toLong() }) { Text("jump") }
    }
}

@Composable
private fun GlassDemo() {
    val glass = rememberGlassState()
    Box(Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(20.dp))) {
        Row(
            Modifier.fillMaxSize().horizontalScroll(rememberScrollState()).hazeSource(glass),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val hues = listOf(0xFFE0567A, 0xFF56E08A, 0xFF5680E0, 0xFFE0A356, 0xFFA356E0, 0xFF56D8E0)
            for (h in hues) Box(Modifier.size(120.dp).background(Color(h)))
        }
        GlassSurface(glass, Modifier.align(Alignment.Center).fillMaxWidth().height(64.dp).padding(horizontal = 24.dp)) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Frosted glass over content", color = DryftColors.TextHigh,
                    style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun MotionDemo() {
    var stagger by remember { mutableIntStateOf(0) }
    var posts by remember { mutableIntStateOf(0) }
    var stamps by remember { mutableIntStateOf(0) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { stagger++ }) { Text("reveal") }
        Button(onClick = { posts++ }) { Text("post") }
        Button(onClick = { stamps++ }) { Text("stamp") }
    }
    androidx.compose.runtime.key(stagger) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(3) { i ->
                StaggeredReveal(index = i) {
                    Box(Modifier.fillMaxWidth().height(28.dp).clip(RoundedCornerShape(8.dp))
                        .background(DryftColors.Elevated))
                }
            }
        }
    }
    androidx.compose.runtime.key(posts) {
        if (posts > 0) PostingRow {
            Box(Modifier.fillMaxWidth().height(36.dp).clip(RoundedCornerShape(8.dp))
                .background(DryftColors.Card), contentAlignment = Alignment.CenterStart) {
                Text("  transaction posted #$posts", color = DryftColors.TextHigh,
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
    androidx.compose.runtime.key(stamps) {
        if (stamps > 0) Stamp {
            Box(Modifier.clip(RoundedCornerShape(20.dp))
                .background(LocalCircadianAccent.current.copy(alpha = 0.25f)).padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text("SEALED", color = DryftColors.TextHigh, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun TogglesDemo(prefs: ShellPrefs) {
    GalleryToggle("Reduce motion", prefs.reduceMotion) { prefs.reduceMotion = it }
    GalleryToggle("Reduce transparency", prefs.reduceTransparency) { prefs.reduceTransparency = it }
    GalleryToggle("Static accent", prefs.staticAccent) { prefs.staticAccent = it }
}

@Composable
private fun GalleryToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = DryftColors.TextHigh, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
