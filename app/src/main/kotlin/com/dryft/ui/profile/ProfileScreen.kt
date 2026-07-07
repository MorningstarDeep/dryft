package com.dryft.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dryft.core.designsystem.icon.DryftIcon
import com.dryft.core.designsystem.theme.DryftColors
import com.dryft.core.domain.model.SleepWindow
import com.dryft.core.domain.repo.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val settings: SettingsRepository,
) : ViewModel() {
    val sleepWindow: StateFlow<SleepWindow?> =
        settings.sleepWindow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val userName: StateFlow<String> =
        settings.userName.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    val sealMinute: StateFlow<Int> =
        settings.sealMinute.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 23 * 60)

    fun setName(name: String) {
        viewModelScope.launch { settings.setUserName(name) }
    }

    fun setSealMinute(minute: Int) {
        viewModelScope.launch { settings.setSealMinute(minute) }
    }
}

/**
 * Profile / settings (design-spec §3): the live accessibility + frugality toggles (which the whole app
 * and the Design Gallery honor), the sleep window (from [SettingsRepository]), and links to the retained
 * P1 debug ledger + the Design Gallery. Sleep-window editing is wired in a later phase.
 */
@Composable
fun ProfileScreen(
    prefs: com.dryft.ui.shell.ShellPrefs,
    onOpenDebug: () -> Unit,
    onOpenGallery: () -> Unit,
    onBack: () -> Unit,
    vm: ProfileViewModel = hiltViewModel(),
) {
    val sleep by vm.sleepWindow.collectAsStateWithLifecycle()
    val userName by vm.userName.collectAsStateWithLifecycle()
    val sealMinute by vm.sealMinute.collectAsStateWithLifecycle()
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DryftIcon(
                icon = DryftIcon.Back,
                contentDescription = "Back",
                tint = DryftColors.TextHigh,
                modifier = Modifier.clickable(onClick = onBack).padding(4.dp),
            )
            Text(
                "Profile",
                style = MaterialTheme.typography.headlineSmall,
                color = DryftColors.TextHigh,
                modifier = Modifier.padding(start = 8.dp),
            )
        }

        SectionLabel("You")
        OutlinedTextField(
            value = userName,
            onValueChange = vm::setName,
            singleLine = true,
            label = { Text("Your name") },
            placeholder = { Text("For your greeting") },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        )

        SectionLabel("Appearance & accessibility")
        ToggleRow("Reduce motion", "Springs snap; a soft haptic stays.", prefs.reduceMotion) { prefs.reduceMotion = it }
        ToggleRow("Reduce transparency", "Glass becomes an opaque surface.", prefs.reduceTransparency) { prefs.reduceTransparency = it }
        ToggleRow("Static accent", "Freeze the circadian glow to the indigo anchor.", prefs.staticAccent) { prefs.staticAccent = it }

        SectionLabel("Statement")
        RevealTimeRow(sealMinute, vm::setSealMinute)

        SectionLabel("Tracking")
        ValueRow("Sleep window", sleep?.let { "${hhmm(it.startMinute)} – ${hhmm(it.endMinute)}" } ?: "…")

        SectionLabel("Developer")
        ToggleRow(
            "Preview tonight's statement",
            "Play the seal + night story now; doesn't use up the real 11 PM reveal.",
            prefs.previewSeal,
        ) { prefs.previewSeal = it }
        LinkRow("Debug ledger", onOpenDebug)
        LinkRow("Design Gallery", onOpenGallery)
    }
}

@Composable
private fun SectionLabel(text: String) = Text(
    text.uppercase(),
    style = MaterialTheme.typography.labelMedium,
    color = DryftColors.TextLow,
    modifier = Modifier.padding(top = 20.dp, bottom = 6.dp),
)

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = DryftColors.TextHigh)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = DryftColors.TextMedium)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

/** The reveal-time chooser — pick when the day seals into the statement (evening hours only). */
@Composable
private fun RevealTimeRow(current: Int, onPick: (Int) -> Unit) {
    val options = listOf(20 * 60 to "8 PM", 21 * 60 to "9 PM", 22 * 60 to "10 PM", 23 * 60 to "11 PM")
    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Text("Reveal time", style = MaterialTheme.typography.bodyLarge, color = DryftColors.TextHigh)
        Text("When the day seals into your statement.", style = MaterialTheme.typography.bodySmall, color = DryftColors.TextMedium)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { (min, label) ->
                val selected = min == current
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) DryftColors.Base else DryftColors.TextMedium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) DryftColors.TextHigh else DryftColors.Card)
                        .clickable { onPick(min) }
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                )
            }
        }
    }
}

@Composable
private fun ValueRow(title: String, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge, color = DryftColors.TextHigh)
        Text(value, style = MaterialTheme.typography.bodyLarge, color = DryftColors.TextMedium)
    }
}

@Composable
private fun LinkRow(title: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge, color = DryftColors.TextHigh)
        Text("›", style = MaterialTheme.typography.titleLarge, color = DryftColors.TextLow)
    }
}

private fun hhmm(minuteOfDay: Int): String = "%02d:%02d".format((minuteOfDay / 60) % 24, minuteOfDay % 60)
