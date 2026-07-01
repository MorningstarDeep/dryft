package com.dryft.ui.gallery

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dryft.core.designsystem.icon.DryftIcon
import com.dryft.core.designsystem.theme.DryftColors
import com.dryft.ui.shell.ShellPrefs

/**
 * The Design Gallery — the P2 proof screen. Fully built in Task E3 (every foundation piece, buttery,
 * with a fast-forward-clock glow slider, live jank overlay, and the shared-element drill-down).
 * This is the shell wiring; E3 fills the body.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun DesignGalleryScreen(
    animatedScope: AnimatedContentScope,
    sharedScope: SharedTransitionScope,
    prefs: ShellPrefs,
    onBack: () -> Unit,
) {
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DryftIcon(
                icon = DryftIcon.Back,
                contentDescription = "Back",
                tint = DryftColors.TextHigh,
                modifier = Modifier.clickable(onClick = onBack).padding(4.dp),
            )
            Text(
                "Design Gallery",
                style = MaterialTheme.typography.headlineSmall,
                color = DryftColors.TextHigh,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
    }
}
