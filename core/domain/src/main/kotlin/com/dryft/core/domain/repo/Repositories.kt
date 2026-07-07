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

    /** Optional display name for the greeting — local-only, user-set (empty until they enter one). */
    val userName: Flow<String>
    suspend fun setUserName(name: String)

    /** Day-start (ms) of the last day whose seal ritual has played — the nightly reveal fires once. */
    val lastSealDay: Flow<Long>
    suspend fun setLastSealDay(dayStartMs: Long)

    /** Minute-of-day the statement seals / the reveal is offered (user-chosen; default 23:00 = 1380). */
    val sealMinute: Flow<Int>
    suspend fun setSealMinute(minute: Int)
}

interface LedgerRepository {
    /** Reconstructs today's ledger from the source (self-healing) and caches it. */
    suspend fun refreshToday(): DayLedger

    /** Reconstructs and caches ANY day (past days too — UsageStats retains events; heals a frozen statement). */
    suspend fun refreshDay(dayStartMs: Long): DayLedger

    /** Emits the cached ledger; live balance/elapsed is derived via the clock in the use case. */
    fun todayLedger(): Flow<DayLedger>

    /** Emits any cached day's ledger (yesterday's sealed statement, the archive later). */
    fun ledger(dayStartMs: Long): Flow<DayLedger>
}
