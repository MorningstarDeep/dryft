package com.dryft.debug

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dryft.core.data.usage.UsageAccess
import com.dryft.core.data.work.RollupScheduler
import com.dryft.core.domain.model.DayLedger
import com.dryft.core.domain.repo.LedgerRepository
import com.dryft.core.domain.time.Clock
import com.dryft.core.domain.tracking.liveBalanceOf
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DebugUiState(
    val granted: Boolean,
    val remainingSeconds: Long,
    val spentSeconds: Long,
    val ledger: DayLedger?,
)

@HiltViewModel
class DebugViewModel @Inject constructor(
    @param:ApplicationContext private val app: Context,
    private val repo: LedgerRepository,
    private val clock: Clock,
) : ViewModel() {

    private val granted = MutableStateFlow(UsageAccess.isGranted(app))

    // Foreground-only 1s ticker → drives the clock-based countdown (ADR-0009). No service.
    private val ticker = flow { while (true) { emit(Unit); delay(1_000) } }

    val state: StateFlow<DebugUiState> =
        combine(repo.todayLedger(), granted, ticker) { ledger, isGranted, _ ->
            val lb = liveBalanceOf(ledger, clock.nowMs(), ledger.dayStartMs)
            DebugUiState(isGranted, lb.remainingSeconds, lb.spentSeconds, ledger)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            DebugUiState(granted.value, 0, 0, null),
        )

    init { refresh() }

    /** Re-check permission (e.g. after returning from Settings) and self-heal today's ledger. */
    fun refresh() {
        granted.value = UsageAccess.isGranted(app)
        if (granted.value) {
            viewModelScope.launch { runCatching { repo.refreshToday() } }
            RollupScheduler.runOnceNow(app)
        }
    }
}
