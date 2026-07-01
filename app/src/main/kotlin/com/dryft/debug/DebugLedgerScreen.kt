package com.dryft.debug

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dryft.core.data.usage.UsageAccess
import com.dryft.core.domain.model.BucketKind

/** P1 verification screen — plain Material3, no design system yet. Proves the engine works. */
@Composable
fun DebugLedgerScreen(vm: DebugViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current

    if (!state.granted) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text("Dryft needs Usage Access to see where your day goes.")
            Spacer(Modifier.height(16.dp))
            Button(onClick = { ctx.startActivity(UsageAccess.settingsIntent()) }) {
                Text("Grant Usage Access")
            }
        }
        return
    }

    val ledger = state.ledger
    LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
        item {
            Text("Remaining today: ${hms(state.remainingSeconds)}", style = MaterialTheme.typography.titleMedium)
            Text("Spent on phone:  ${hms(state.spentSeconds)}")
            Text("Elapsed:         ${hms(ledger?.elapsedSeconds ?: 0)}")
            Text("Pickups: ${ledger?.pickups ?: 0}    Quick checks: ${ledger?.quickChecks ?: 0}")
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Text("Layer 1 — where the day went", style = MaterialTheme.typography.titleSmall)
        }
        items(ledger?.buckets.orEmpty()) { b ->
            val label = when (b.kind) {
                BucketKind.APP -> b.key ?: "app"
                BucketKind.SLEEP -> "Sleep"
                BucketKind.OFFLINE -> "Offline"
            }
            Text("  $label — ${hms(b.seconds)}")
        }
        item {
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Text("Layer 2 — merchants (per-app)", style = MaterialTheme.typography.titleSmall)
        }
        items(ledger?.merchants.orEmpty()) { m ->
            Text("  ${m.pkg} — ${hms(m.foregroundSeconds)} · ${m.sessionCount} sessions · longest ${hms(m.longestSessionSec)}")
        }
    }
}

private fun hms(totalSeconds: Long): String {
    val s = totalSeconds.coerceAtLeast(0)
    return "%02d:%02d:%02d".format(s / 3600, (s % 3600) / 60, s % 60)
}
