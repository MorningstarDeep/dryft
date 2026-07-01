package com.dryft.ui.shell

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dryft.core.designsystem.glass.GlassSurface
import com.dryft.core.designsystem.icon.DryftIcon
import com.dryft.core.designsystem.theme.DryftColors
import com.dryft.core.designsystem.theme.LocalCircadianAccent
import dev.chrisbanes.haze.HazeState

private data class Tab(val route: String, val icon: DryftIcon, val label: String)

private val TABS = listOf(
    Tab(Route.TODAY, DryftIcon.Today, "Today"),
    Tab(Route.MERCHANTS, DryftIcon.Merchants, "Merchants"),
    Tab(Route.STORY, DryftIcon.Story, "Story"),
)

/**
 * The glass bottom nav (design-spec §3/§5): a Haze surface with 3 tabs whose icons **fill-morph** on
 * select and tint with the live circadian accent; 48dp touch targets. The avatar (→ Profile) is a shell
 * overlay, not a tab.
 */
@Composable
fun BottomNav(
    hazeState: HazeState,
    currentRoute: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassSurface(
        state = hazeState,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (tab in TABS) {
                NavTab(tab = tab, selected = currentRoute == tab.route, onClick = { onSelect(tab.route) })
            }
        }
    }
}

@Composable
private fun NavTab(tab: Tab, selected: Boolean, onClick: () -> Unit) {
    val accent = LocalCircadianAccent.current
    val tint = if (selected) accent else DryftColors.TextMedium
    androidx.compose.foundation.layout.Column(
        modifier = Modifier
            .sizeIn(minWidth = 64.dp, minHeight = 48.dp) // >= 48dp touch target
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(vertical = 6.dp)
            .wrapContentHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        DryftIcon(icon = tab.icon, contentDescription = tab.label, selected = selected, tint = tint, size = 26.dp)
        Text(
            text = tab.label,
            color = tint,
            textAlign = TextAlign.Center,
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            modifier = Modifier.height(16.dp),
        )
    }
}
