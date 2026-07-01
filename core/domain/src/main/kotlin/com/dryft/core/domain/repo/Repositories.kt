package com.dryft.core.domain.repo

import com.dryft.core.domain.model.DayLedger
import com.dryft.core.domain.model.SleepWindow
import com.dryft.core.domain.model.UsageEvent
import kotlinx.coroutines.flow.Flow

interface UsageEventSource {
    /** Normalized events in [startMs, endMs] — app + screen + user-present. */
    suspend fun events(startMs: Long, endMs: Long): List<UsageEvent>

    /** Current local UTC offset (ms) at [atMs] — DST aware. */
    fun zoneOffsetMs(atMs: Long): Int
}

interface SettingsRepository {
    val sleepWindow: Flow<SleepWindow>
    suspend fun setSleepWindow(w: SleepWindow)
}

interface LedgerRepository {
    /** Reconstructs today's ledger from the source (self-healing) and caches it. */
    suspend fun refreshToday(): DayLedger

    /** Emits the cached ledger; live balance/elapsed is derived via the clock in the use case. */
    fun todayLedger(): Flow<DayLedger>
}
