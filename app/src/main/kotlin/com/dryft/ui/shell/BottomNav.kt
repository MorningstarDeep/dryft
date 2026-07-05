package com.dryft.ui.shell

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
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
 * A **floating glass pill** (design-spec §3/§5, revised): a wrap-width Haze pill that hovers over the
 * content rather than a full-width slab. The selected tab expands to an accent-tinted chip (icon
 * fill-morph + label); unselected tabs are icon-only, keeping the pill compact and the current location
 * unmistakable. 44dp+ targets.
 */
@Composable
fun BottomNav(
    hazeState: HazeState,
    currentRoute: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        GlassSurface(
            state = hazeState,
            modifier = Modifier.wrapContentWidth(),
            shape = RoundedCornerShape(100),
        ) {
            Row(
                Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (tab in TABS) {
                    NavPill(tab = tab, selected = currentRoute == tab.route, onClick = { onSelect(tab.route) })
                }
            }
        }
    }
}

@Composable
private fun NavPill(tab: Tab, selected: Boolean, onClick: () -> Unit) {
    val accent = LocalCircadianAccent.current
    val tint = if (selected) accent else DryftColors.TextMedium
    Row(
        Modifier
            .clip(RoundedCornerShape(100))
            .background(if (selected) accent.copy(alpha = 0.15f) else Color.Transparent)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .sizeIn(minWidth = 48.dp, minHeight = 44.dp)
            .padding(horizontal = if (selected) 16.dp else 14.dp, vertical = 10.dp)
            .animateContentSize(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DryftIcon(icon = tab.icon, contentDescription = tab.label, selected = selected, tint = tint, size = 24.dp)
        if (selected) {
            Text(
                tab.label,
                color = tint,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
    }
}
