package com.dusk.ui.today

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dusk.core.data.usage.UsageAccess

/**
 * Today nav entry: hosts [TodayViewModel] and passes three streams — slow [TodayViewModel.content], the
 * per-second [TodayViewModel.remainingSeconds] (only the odometer ticks), and the [TodayViewModel.greeting].
 * The greeting rolls **only when the whole app comes to the foreground** (ProcessLifecycleOwner), so it's
 * stable during use and while switching tabs; permission + ledger self-heal on the screen's own resume.
 */
@Composable
fun TodayScaffold(
    prefs: com.dusk.ui.shell.ShellPrefs,
    onOpenProfile: () -> Unit,
    onOpenYesterday: () -> Unit = {},
) {
    val vm = hiltViewModel<TodayViewModel>()
    // Dev preview toggle (Profile → Developer) → the VM, session-only.
    androidx.compose.runtime.LaunchedEffect(prefs.previewSeal) { vm.setPreview(prefs.previewSeal) }
    val content by vm.content.collectAsStateWithLifecycle()
    val greeting by vm.greeting.collectAsStateWithLifecycle()
    val mode by vm.mode.collectAsStateWithLifecycle()
    val minuteOfDay by vm.minuteOfDay.collectAsStateWithLifecycle()
    val sealedToday by vm.sealedToday.collectAsStateWithLifecycle()
    val storyPlaying by vm.storyPlaying.collectAsStateWithLifecycle()
    val sealMinute by vm.sealMinute.collectAsStateWithLifecycle()
    val smallHours by vm.smallHours.collectAsStateWithLifecycle()
    // Time left in the day — a calm, non-ticking figure, recomputed when content/greeting change (open/refresh).
    val remaining = vm.remainingSecondsNow(content.dayStartMs, content.loaded)
    val ctx = LocalContext.current

    LifecycleStartEffect(Unit, ProcessLifecycleOwner.get()) {
        vm.rollGreeting() // app opened / returned to foreground → a new greeting
        onStopOrDispose { }
    }
    LifecycleResumeEffect(Unit) {
        vm.refresh() // re-check Usage Access + self-heal the ledger (also fires on tab return — greeting stays)
        onPauseOrDispose { }
    }

    // Small hours (00:00–04:00): the day just lived is still "today" — show yesterday's sealed statement
    // until 4 AM (or until the user taps "back to the day"). ADR-0013 tail.
    val yesterday by vm.yesterdayContent.collectAsStateWithLifecycle()
    var seeToday by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(smallHours) { if (smallHours) vm.healYesterday() }
    if (smallHours && !seeToday && yesterday.loaded) {
        val ygreeting = remember(yesterday.userName) {
            "Last night, signed and filed" + if (yesterday.userName.isBlank()) "" else ", ${yesterday.userName.trim()}"
        }
        TodayScreen(
            content = yesterday,
            remaining = 0,
            greeting = ygreeting,
            mode = TodayMode.NIGHT,
            minuteOfDay = 0,
            onSealDone = {},
            onExitStatement = { seeToday = true }, // "back to the day" → drop into today's live view
            onOpenProfile = onOpenProfile,
            onGrant = {},
        )
        return
    }

    TodayScreen(
        content = content,
        remaining = remaining,
        greeting = greeting,
        mode = mode,
        minuteOfDay = minuteOfDay,
        sealMinute = sealMinute,
        onSealDone = vm::sealDone,
        onOpenSeal = vm::openSeal,
        onOpenYesterday = onOpenYesterday,
        onExitStatement = vm::closeStatement,
        sealedToday = sealedToday,
        storyPlaying = storyPlaying,
        onStoryDone = vm::storyDone,
        onImmersive = { prefs.immersive = it },
        onOpenProfile = onOpenProfile,
        onGrant = { ctx.startActivity(UsageAccess.settingsIntent()) },
    )
}

/**
 * Yesterday's sealed statement (ADR-0013: available through the following day) — the same night-mode
 * statement composable, fed yesterday's ledger; books read CLOSED and the date is yesterday's.
 */
@Composable
fun YesterdayScaffold(onOpenProfile: () -> Unit, onBack: () -> Unit = {}) {
    val vm = hiltViewModel<TodayViewModel>()
    val content by vm.yesterdayContent.collectAsStateWithLifecycle()
    // Re-heal yesterday from UsageStats on open — catches usage after its last live refresh (Gemini-0s fix).
    androidx.compose.runtime.LaunchedEffect(Unit) { vm.healYesterday() }

    if (!content.loaded) {
        androidx.compose.material3.Text(
            "No statement for yesterday yet — the first one seals tonight at 11.",
            style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
            color = com.dusk.core.designsystem.theme.DuskColors.TextMedium,
            modifier = androidx.compose.ui.Modifier.padding(40.dp),
        )
        return
    }

    val greeting = remember(content.userName) {
        "Yesterday, signed and filed" + if (content.userName.isBlank()) "" else ", ${content.userName.trim()}"
    }
    TodayScreen(
        content = content,
        remaining = 0,
        greeting = greeting,
        mode = TodayMode.NIGHT,
        minuteOfDay = 0,
        onSealDone = {},
        onExitStatement = onBack, // "back to the day" leaves yesterday's statement
        onOpenProfile = onOpenProfile,
        onGrant = {},
    )
}
