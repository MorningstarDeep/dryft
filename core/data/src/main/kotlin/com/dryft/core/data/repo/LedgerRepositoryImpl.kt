package com.dryft.core.data.repo

import com.dryft.core.domain.model.DayLedger
import com.dryft.core.domain.model.SleepWindow
import com.dryft.core.domain.repo.LedgerRepository
import com.dryft.core.domain.repo.SettingsRepository
import com.dryft.core.domain.repo.UsageEventSource
import com.dryft.core.domain.time.Clock
import com.dryft.core.domain.time.DayBoundaries
import com.dryft.core.domain.time.DayBoundaries.Companion.MILLIS_PER_DAY
import com.dryft.core.domain.tracking.DayAllocator
import com.dryft.core.domain.tracking.PickupBuilder
import com.dryft.core.domain.tracking.SessionBuilder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Self-healing reconstruct (ADR-0009): every refresh re-queries the source over the day window and
 * rebuilds the ledger from scratch — the worker/live-loop are best-effort refreshers, never truth.
 */
class LedgerRepositoryImpl @Inject constructor(
    private val source: UsageEventSource,
    private val store: LedgerStore,
    private val settings: SettingsRepository,
    private val clock: Clock,
) : LedgerRepository {

    private val sessionBuilder = SessionBuilder()
    private val pickupBuilder = PickupBuilder()
    private val allocator = DayAllocator()

    override suspend fun refreshToday(): DayLedger {
        val now = clock.nowMs()
        val offset = source.zoneOffsetMs(now)
        val day = DayBoundaries.of(now, offset)

        val events = source.events(day.startMs, now)
        val sessions = sessionBuilder.build(events)
        val pickups = pickupBuilder.build(events)
        val quickChecks = pickupBuilder.quickCheckCount(pickups)

        val sleep = resolveSleep(settings.sleepWindow.first(), day.startMs)
        val (buckets, merchants) = allocator.allocate(sessions, sleep, day.startMs, now)

        val ledger = DayLedger(
            dayStartMs = day.startMs,
            elapsedSeconds = (now - day.startMs) / 1000,
            buckets = buckets,
            merchants = merchants,
            pickups = pickups.size,
            quickChecks = quickChecks,
        )
        store.save(day.startMs, ledger)
        return ledger
    }

    override fun todayLedger(): Flow<DayLedger> {
        // ponytail: today is resolved at collection start; a session crossing midnight re-opens the screen.
        val now = clock.nowMs()
        val day = DayBoundaries.of(now, source.zoneOffsetMs(now))
        return store.observe(day.startMs)
    }

    /** SleepWindow (local minutes) → absolute day ranges; wraps midnight when start > end. */
    private fun resolveSleep(w: SleepWindow, dayStartMs: Long): List<LongRange> {
        val startMs = dayStartMs + w.startMinute * 60_000L
        val endMs = dayStartMs + w.endMinute * 60_000L
        val dayEnd = dayStartMs + MILLIS_PER_DAY
        return if (w.startMinute <= w.endMinute) {
            listOf(startMs..endMs)
        } else {
            listOf(dayStartMs..endMs, startMs..dayEnd)
        }
    }
}
