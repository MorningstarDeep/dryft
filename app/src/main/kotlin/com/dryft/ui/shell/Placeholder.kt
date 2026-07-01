package com.dryft.ui.shell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dryft.core.designsystem.motion.StaggeredReveal
import com.dryft.core.designsystem.theme.DryftColors
import com.dryft.core.designsystem.theme.LocalCircadianAccent

/**
 * Empty tab scaffold on the value-glow (P2). P3/P4/P6 replace the body with the live screen; the glow,
 * glass nav, and shell around it already exist. Title tints with the circadian accent so even the empty
 * state shows the signature.
 */
@Composable
fun ComingSoon(title: String, note: String, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StaggeredReveal(index = 0) {
            Text(title, style = MaterialTheme.typography.displaySmall, color = LocalCircadianAccent.current)
        }
        StaggeredReveal(index = 1) {
            Text(
                note,
                style = MaterialTheme.typography.bodyMedium,
                color = DryftColors.TextMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
    }
}
