package com.dryft.ui.today

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dryft.core.data.usage.UsageAccess

/**
 * Today nav entry: hosts [TodayViewModel] and passes three streams — slow [TodayViewModel.content], the
 * per-second [TodayViewModel.remainingSeconds] (only the odometer ticks), and the [TodayViewModel.greeting].
 * The greeting rolls **only when the whole app comes to the foreground** (ProcessLifecycleOwner), so it's
 * stable during use and while switching tabs; permission + ledger self-heal on the screen's own resume.
 */
@Composable
fun TodayScaffold(
    prefs: com.dryft.ui.shell.ShellPrefs,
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

    TodayScreen(
        content = content,
        remaining = remaining,
        greeting = greeting,
        mode = mode,
        minuteOfDay = minuteOfDay,
        onSealDone = vm::sealDone,
        onOpenSeal = vm::openSeal,
        onOpenYesterday = onOpenYesterday,
        onExitStatement = vm::closeStatement,
        sealedToday = sealedToday,
        storyPlaying = storyPlaying,
        onStoryDone = vm::storyDone,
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
            color = com.dryft.core.designsystem.theme.DryftColors.TextMedium,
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
