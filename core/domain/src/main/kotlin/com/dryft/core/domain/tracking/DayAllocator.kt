package com.dryft.core.domain.tracking

import com.dryft.core.domain.model.AppSession
import com.dryft.core.domain.model.BucketKind
import com.dryft.core.domain.model.DayBucket
import com.dryft.core.domain.model.MerchantTally
import com.dryft.core.domain.time.DayBoundaries.Companion.MILLIS_PER_DAY

/**
 * Per-second precedence allocation (ADR-0004): app foreground beats declared sleep beats offline.
 * Produces Layer 1 (day buckets, sum to elapsed) and Layer 2 (per-app tally) — never summed together.
 *
 * [sleep] are absolute [start, end] ranges already resolved for the day (the data layer turns a
 * [com.dryft.core.domain.model.SleepWindow] into ranges so this stays pure).
 */
class DayAllocator {

    fun allocate(
        sessions: List<AppSession>,
        sleep: List<LongRange>,
        dayStartMs: Long,
        nowMs: Long,
    ): Pair<List<DayBucket>, List<MerchantTally>> {
        val dayEnd = minOf(nowMs, dayStartMs + MILLIS_PER_DAY)
        fun clip(s: Long, e: Long) = maxOf(s, dayStartMs) to minOf(e, dayEnd)

        val appByPkg = LinkedHashMap<String, MutableList<Pair<Long, Long>>>()
        for (s in sessions) {
            val (cs, ce) = clip(s.startMs, s.endMs)
            if (ce > cs) appByPkg.getOrPut(s.pkg) { mutableListOf() } += cs to ce
        }
        val appUnion = merge(appByPkg.values.flatten())

        val sleepClipped = sleep.map { clip(it.first, it.last) }.filter { it.second > it.first }
        val sleepMinusApp = diff(merge(sleepClipped), appUnion)

        fun secs(iv: List<Pair<Long, Long>>) = iv.sumOf { it.second - it.first } / 1000

        // Offline is the remainder so Layer 1 sums EXACTLY to elapsed (absorbs per-bucket flooring).
        val elapsedSecs = (dayEnd - dayStartMs) / 1000
        val appSecs = LinkedHashMap<String, Long>()
        appByPkg.forEach { (pkg, iv) -> appSecs[pkg] = secs(merge(iv)) }
        val sleepSecs = secs(sleepMinusApp)
        val offlineSecs = (elapsedSecs - appSecs.values.sum() - sleepSecs).coerceAtLeast(0)

        val buckets = buildList {
            appSecs.forEach { (pkg, s) -> add(DayBucket(BucketKind.APP, pkg, s)) }
            if (sleepSecs > 0) add(DayBucket(BucketKind.SLEEP, null, sleepSecs))
            if (offlineSecs > 0) add(DayBucket(BucketKind.OFFLINE, null, offlineSecs))
        }
        val tally = appByPkg.map { (pkg, iv) ->
            val u = merge(iv)
            MerchantTally(
                pkg = pkg,
                foregroundSeconds = secs(u),
                sessionCount = u.size,
                longestSessionSec = (u.maxOfOrNull { it.second - it.first } ?: 0) / 1000,
                quickCheckCount = 0,
                openMinutes = u.map { ((it.first - dayStartMs) / 60_000L).toInt().coerceIn(0, 1439) },
            )
        }
        return buckets to tally
    }

    /** Coalesce overlapping/touching intervals into a disjoint, sorted set. */
    private fun merge(iv: List<Pair<Long, Long>>): List<Pair<Long, Long>> {
        if (iv.isEmpty()) return emptyList()
        val s = iv.sortedBy { it.first }
        val out = mutableListOf(s.first())
        for (cur in s.drop(1)) {
            val last = out.last()
            if (cur.first <= last.second) {
                out[out.size - 1] = last.first to maxOf(last.second, cur.second)
            } else {
                out += cur
            }
        }
        return out
    }

    /** Interval set difference: a − b. */
    private fun diff(a: List<Pair<Long, Long>>, b: List<Pair<Long, Long>>): List<Pair<Long, Long>> {
        var cur = merge(a)
        for (sub in merge(b)) {
            cur = cur.flatMap { (s, e) ->
                when {
                    sub.second <= s || sub.first >= e -> listOf(s to e)
                    else -> listOfNotNull(
                        if (s < sub.first) s to sub.first else null,
                        if (sub.second < e) sub.second to e else null,
                    )
                }
            }
        }
        return cur
    }
}
