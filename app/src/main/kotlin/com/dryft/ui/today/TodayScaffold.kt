package com.dryft.ui.today

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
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
fun TodayScaffold(prefs: com.dryft.ui.shell.ShellPrefs, onOpenProfile: () -> Unit) {
    val vm = hiltViewModel<TodayViewModel>()
    // Dev preview toggle (Profile → Developer) → the VM, session-only.
    androidx.compose.runtime.LaunchedEffect(prefs.previewSeal) { vm.setPreview(prefs.previewSeal) }
    val content by vm.content.collectAsStateWithLifecycle()
    val greeting by vm.greeting.collectAsStateWithLifecycle()
    val mode by vm.mode.collectAsStateWithLifecycle()
    val minuteOfDay by vm.minuteOfDay.collectAsStateWithLifecycle()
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
        onOpenProfile = onOpenProfile,
        onGrant = { ctx.startActivity(UsageAccess.settingsIntent()) },
    )
}
