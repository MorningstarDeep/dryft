package com.dryft.core.domain.today

import com.dryft.core.domain.model.AppSession
import com.dryft.core.domain.model.DayLedger
import com.dryft.core.domain.model.Pickup

/**
 * Pure day-rhythm / session insights (research-backed set: hourly pattern, first/last open, session
 * stats, apps-per-category). No Android, JVM-tested.
 */

/** Foreground seconds per hour-of-day (24 entries), from the day's sessions. Hours clamp at 3600. */
fun hourlyForeground(sessions: List<AppSession>, dayStartMs: Long): List<Long> {
    val hours = LongArray(24)
    for (s in sessions) {
        for (h in 0 until 24) {
            val hStart = dayStartMs + h * 3_600_000L
            val hEnd = hStart + 3_600_000L
            val overlap = (minOf(s.endMs, hEnd) - maxOf(s.startMs, hStart)).coerceAtLeast(0)
            hours[h] += overlap / 1000
        }
    }
    // ponytail: per-app grace-gap sessions can overlap across apps; clamp instead of interval-merging.
    return hours.map { it.coerceAtMost(3_600L) }
}

/** The hour-of-day [0..23] with the most foreground time, or null when there's none. */
fun busiestHour(hourlySeconds: List<Long>): Int? {
    val max = hourlySeconds.maxOrNull() ?: return null
    return if (max <= 0) null else hourlySeconds.indexOf(max)
}

data class SessionStats(
    val sessions: Int,
    val averageSeconds: Long,
    val longestPkg: String?,
    val longestSeconds: Long,
)

/** Session figures across all merchants: how many sits, how long on average, and the single longest. */
fun sessionStats(ledger: DayLedger): SessionStats {
    val sessions = ledger.merchants.sumOf { it.sessionCount }
    val total = ledger.merchants.sumOf { it.foregroundSeconds }
    val longest = ledger.merchants.maxByOrNull { it.longestSessionSec }
    return SessionStats(
        sessions = sessions,
        averageSeconds = if (sessions > 0) total / sessions else 0,
        longestPkg = longest?.pkg,
        longestSeconds = longest?.longestSessionSec ?: 0,
    )
}

/** Top [topN] apps inside each category, biggest categories first (only categories with time). */
fun topAppsPerCategory(appSeconds: List<Pair<String, Long>>, topN: Int = 3): List<Pair<CategoryTally, List<Pair<String, Long>>>> =
    categoryBreakdown(appSeconds).map { tally ->
        tally to appSeconds
            .filter { categoryOf(it.first) == tally.category }
            .sortedByDescending { it.second }
            .take(topN)
    }

/**
 * The chapters of the day's story, chronological. SMALL_HOURS = 00:00–05:00 (last night's tail, this
 * day's books); NIGHT = 21:00–24:00 (tonight, the actual night) — kept separate so "Night" never shows
 * midnight-scroll data from the day's start.
 */
enum class DayPart(val label: String) {
    SMALL_HOURS("Small hours"), MORNING("Morning"), AFTERNOON("Afternoon"), EVENING("Evening"), NIGHT("Night")
}

data class PartTally(val part: DayPart, val seconds: Long, val topPkg: String?, val topSeconds: Long)

private fun partRangesMs(part: DayPart, day: Long): List<LongRange> {
    fun r(fromH: Int, toH: Int) = (day + fromH * 3_600_000L)..(day + toH * 3_600_000L)
    return when (part) {
        DayPart.SMALL_HOURS -> listOf(r(0, 5))
        DayPart.MORNING -> listOf(r(5, 12))
        DayPart.AFTERNOON -> listOf(r(12, 17))
        DayPart.EVENING -> listOf(r(17, 21))
        DayPart.NIGHT -> listOf(r(21, 24))
    }
}

/** Foreground time + top app per part of day (chapters in chronological order; empty parts included). */
fun partOfDayTallies(sessions: List<AppSession>, dayStartMs: Long): List<PartTally> =
    DayPart.entries.map { part ->
        val ranges = partRangesMs(part, dayStartMs)
        val perApp = HashMap<String, Long>()
        for (s in sessions) {
            var overlap = 0L
            for (r in ranges) {
                overlap += (minOf(s.endMs, r.last) - maxOf(s.startMs, r.first)).coerceAtLeast(0)
            }
            if (overlap > 0) perApp.merge(s.pkg, overlap / 1000, Long::plus)
        }
        val top = perApp.maxByOrNull { it.value }
        PartTally(part, perApp.values.sum(), top?.key, top?.value ?: 0)
    }

data class PhoneBreak(val startMs: Long, val seconds: Long)

/**
 * The longest phone-free stretch while awake: the biggest gap between foreground sessions that starts
 * outside the declared sleep ranges (a gap running into sleep is clipped at the sleep boundary).
 * ponytail: start-in-sleep gaps are skipped rather than split; good enough for a daily highlight.
 */
fun bestBreak(sessions: List<AppSession>, sleepRanges: List<LongRange>, dayStartMs: Long, nowMs: Long): PhoneBreak? {
    if (sessions.isEmpty()) return null
    val sorted = sessions.sortedBy { it.startMs }
    val edges = buildList {
        for (i in 0 until sorted.size - 1) {
            val gapStart = sorted[i].endMs
            val gapEnd = sorted[i + 1].startMs
            if (gapEnd > gapStart) add(gapStart to gapEnd)
        }
        val tailStart = sorted.last().endMs
        if (nowMs > tailStart) add(tailStart to nowMs) // the still-running break up to now
    }
    var best: PhoneBreak? = null
    for ((start, endRaw) in edges) {
        if (start < dayStartMs) continue
        if (sleepRanges.any { start in it }) continue // began asleep, not a "break"
        val end = sleepRanges.filter { it.first > start }.minOfOrNull { it.first }?.coerceAtMost(endRaw) ?: endRaw
        val sec = (end - start) / 1000
        if (sec > (best?.seconds ?: 0)) best = PhoneBreak(start, sec)
    }
    return best?.takeIf { it.seconds > 0 }
}

/** How many times one app was dropped for another within [thresholdMs] — the day's ping-pong count. */
fun rapidSwitches(sessions: List<AppSession>, thresholdMs: Long = 30_000): Int {
    val sorted = sessions.sortedBy { it.startMs }
    var count = 0
    for (i in 0 until sorted.size - 1) {
        val a = sorted[i]
        val b = sorted[i + 1]
        if (b.pkg != a.pkg && b.startMs - a.endMs in 0..thresholdMs) count++
    }
    return count
}

// ——— The day-facts pass (docs/plans/2026-07-05-day-facts-catalog.md) — all pure, all tested ———

data class Doorman(val pkg: String, val count: Int, val unlocksMatched: Int)

/**
 * THE DOORMAN — the app that greets you after unlocking: for each unlock, the first session starting
 * within [windowMs]; returns the most frequent opener + how many unlocks had any opener at all.
 */
fun doorman(sessions: List<AppSession>, unlockMs: List<Long>, windowMs: Long = 60_000): Doorman? {
    if (unlockMs.isEmpty() || sessions.isEmpty()) return null
    val sorted = sessions.sortedBy { it.startMs }
    val perApp = HashMap<String, Int>()
    var matched = 0
    for (u in unlockMs) {
        val opener = sorted.firstOrNull { it.startMs >= u && it.startMs - u <= windowMs } ?: continue
        matched++
        perApp.merge(opener.pkg, 1, Int::plus)
    }
    val top = perApp.maxByOrNull { it.value } ?: return null
    return Doorman(top.key, top.value, matched)
}

data class LoyaltyStreak(val pkg: String, val runLength: Int)

/** The longest run of consecutive sessions all in the same app. */
fun loyaltyStreak(sessions: List<AppSession>): LoyaltyStreak? {
    val sorted = sessions.sortedBy { it.startMs }
    if (sorted.isEmpty()) return null
    var bestPkg = sorted.first().pkg
    var best = 1
    var curPkg = bestPkg
    var cur = 1
    for (i in 1 until sorted.size) {
        if (sorted[i].pkg == curPkg) cur++ else { curPkg = sorted[i].pkg; cur = 1 }
        if (cur > best) { best = cur; bestPkg = curPkg }
    }
    return LoyaltyStreak(bestPkg, best).takeIf { it.runLength >= 2 }
}

/** The median sitting length in seconds — the honesty stat (the mean lies when one binge skews it). */
fun medianSitSeconds(sessions: List<AppSession>): Long {
    if (sessions.isEmpty()) return 0
    val sorted = sessions.map { (it.endMs - it.startMs) / 1000 }.sorted()
    return sorted[sorted.size / 2]
}

/** The longest unbroken screen stretch across apps (gaps under [mergeGapMs] don't break it). */
fun longestScreenStreakSeconds(sessions: List<AppSession>, mergeGapMs: Long = 30_000): Long {
    val sorted = sessions.sortedBy { it.startMs }
    if (sorted.isEmpty()) return 0
    var best = 0L
    var runStart = sorted.first().startMs
    var runEnd = sorted.first().endMs
    for (i in 1 until sorted.size) {
        val s = sorted[i]
        if (s.startMs - runEnd <= mergeGapMs) {
            runEnd = maxOf(runEnd, s.endMs)
        } else {
            best = maxOf(best, runEnd - runStart)
            runStart = s.startMs; runEnd = s.endMs
        }
    }
    return maxOf(best, runEnd - runStart) / 1000
}

/** Quick checks that quietly became sittings: sessions ≥ [longMs] starting within [windowMs] of an unlock. */
fun escalationCount(sessions: List<AppSession>, unlockMs: List<Long>, windowMs: Long = 30_000, longMs: Long = 15 * 60_000): Int =
    sessions.count { s ->
        s.endMs - s.startMs >= longMs && unlockMs.any { u -> s.startMs >= u && s.startMs - u <= windowMs }
    }

data class PickupPulse(val averageGapSeconds: Long, val fastestRepickupSeconds: Long)

/** The pulse: average gap between pickups, and the fastest the phone was back in hand. */
fun pickupPulse(pickups: List<Pickup>): PickupPulse? {
    val sorted = pickups.sortedBy { it.startMs }
    if (sorted.size < 2) return null
    val gaps = (1 until sorted.size).map { (sorted[it].startMs - sorted[it - 1].endMs).coerceAtLeast(0) / 1000 }
    return PickupPulse(gaps.average().toLong(), gaps.min())
}
