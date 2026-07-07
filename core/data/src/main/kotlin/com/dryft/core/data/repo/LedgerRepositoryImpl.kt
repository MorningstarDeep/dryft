package com.dryft.core.data.repo

import com.dryft.core.domain.model.AppMoment
import com.dryft.core.domain.model.DayLedger
import com.dryft.core.domain.model.EventType
import com.dryft.core.domain.model.SleepWindow
import com.dryft.core.domain.today.bestBreak
import com.dryft.core.domain.today.doorman
import com.dryft.core.domain.today.escalationCount
import com.dryft.core.domain.today.hourlyForeground
import com.dryft.core.domain.today.longestScreenStreakSeconds
import com.dryft.core.domain.today.loyaltyStreak
import com.dryft.core.domain.today.medianSitSeconds
import com.dryft.core.domain.today.partOfDayTallies
import com.dryft.core.domain.today.pickupPulse
import com.dryft.core.domain.today.rapidSwitches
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

/** Launcher/system-UI packages — excluded from "first/last open" (they're not apps the user chose). */
data class SystemPackages(val pkgs: Set<String>) {
    fun matches(pkg: String) = pkg in pkgs || pkg == "com.android.systemui" || pkg.endsWith(".systemui")
}

/**
 * Self-healing reconstruct (ADR-0009): every refresh re-queries the source over the day window and
 * rebuilds the ledger from scratch — the worker/live-loop are best-effort refreshers, never truth.
 */
class LedgerRepositoryImpl @Inject constructor(
    private val source: UsageEventSource,
    private val store: LedgerStore,
    private val settings: SettingsRepository,
    private val clock: Clock,
    private val systemPkgs: SystemPackages,
) : LedgerRepository {

    private val sessionBuilder = SessionBuilder()
    private val pickupBuilder = PickupBuilder()
    private val allocator = DayAllocator()

    override suspend fun refreshToday(): DayLedger {
        val now = clock.nowMs()
        val day = DayBoundaries.of(now, source.zoneOffsetMs(now))
        return rebuild(day.startMs, endMs = now)
    }

    // Self-heal ANY day (ADR-0009): UsageStats keeps events for days, so a PAST day re-queries its full
    // window and rebuilds — catching usage after that day's last live refresh. This is the "used Gemini
    // last night, but Dryft wasn't opened again before midnight → shows 0s" fix.
    override suspend fun refreshDay(dayStartMs: Long): DayLedger =
        rebuild(dayStartMs, endMs = minOf(clock.nowMs(), dayStartMs + MILLIS_PER_DAY))

    private suspend fun rebuild(dayStartMs: Long, endMs: Long): DayLedger {
        val events = source.events(dayStartMs, endMs)
        val sessions = sessionBuilder.build(events, endMs = endMs) // count the live/unclosed foreground app too
        val pickups = pickupBuilder.build(events)
        val quickChecks = pickupBuilder.quickCheckCount(pickups)

        val sleep = resolveSleep(settings.sleepWindow.first(), dayStartMs)
        val (buckets, merchants) = allocator.allocate(sessions, sleep, dayStartMs, endMs)

        // First/last of the day = real apps only (home screen/system UI would win every morning otherwise).
        val realSessions = sessions.filterNot { systemPkgs.matches(it.pkg) }
        // "First open" must also follow the day's first real UNLOCK — an alarm or OEM background activity
        // flashing foreground at 6 am while you're asleep is not you opening the phone.
        val unlockMs = events.filter { it.type == EventType.USER_PRESENT }.map { it.timestampMs }
        val firstUnlockMs = unlockMs.firstOrNull()
        val first = realSessions
            .filter { firstUnlockMs == null || it.endMs >= firstUnlockMs }
            .minByOrNull { it.startMs }
            ?.let { s -> AppMoment(s.pkg, maxOf(s.startMs, firstUnlockMs ?: s.startMs)) }
        val last = realSessions.maxByOrNull { it.startMs }
        val ledger = DayLedger(
            dayStartMs = dayStartMs,
            elapsedSeconds = (endMs - dayStartMs) / 1000,
            buckets = buckets,
            merchants = merchants,
            pickups = pickups.size,
            quickChecks = quickChecks,
            firstOpen = first,
            lastOpen = last?.let { AppMoment(it.pkg, it.startMs) },
            hourlySeconds = hourlyForeground(sessions, dayStartMs),
            parts = partOfDayTallies(realSessions, dayStartMs),
            bestBreak = bestBreak(sessions, sleep, dayStartMs, endMs), // all sessions: any screen use ends a break
            rapidSwitches = rapidSwitches(realSessions),
            doorman = doorman(realSessions, unlockMs),
            lastOpenDurSec = last?.let { (it.endMs - it.startMs) / 1000 } ?: 0,
            pickupMinutes = pickups.map { ((it.startMs - dayStartMs) / 60_000L).toInt().coerceIn(0, 1439) },
            pulse = pickupPulse(pickups),
            escalations = escalationCount(realSessions, unlockMs),
            loyalty = loyaltyStreak(realSessions),
            screenStreakSec = longestScreenStreakSeconds(sessions),
            medianSitSec = medianSitSeconds(realSessions),
        )
        store.save(dayStartMs, ledger)
        return ledger
    }

    override fun todayLedger(): Flow<DayLedger> {
        // ponytail: today is resolved at collection start; a session crossing midnight re-opens the screen.
        val now = clock.nowMs()
        val day = DayBoundaries.of(now, source.zoneOffsetMs(now))
        return store.observe(day.startMs)
    }

    override fun ledger(dayStartMs: Long): Flow<DayLedger> = store.observe(dayStartMs)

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
