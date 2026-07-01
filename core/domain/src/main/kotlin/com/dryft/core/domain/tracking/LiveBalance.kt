package com.dryft.core.domain.tracking

import com.dryft.core.domain.model.BucketKind
import com.dryft.core.domain.model.DayLedger
import com.dryft.core.domain.time.DayBoundaries.Companion.MILLIS_PER_DAY

data class LiveBalance(val remainingSeconds: Long, val spentSeconds: Long)

/**
 * Pure live figures. [remainingSeconds] is clock-derived (seconds to local midnight) so it can
 * tick every second without a re-query; [spentSeconds] is phone foreground (sum of APP buckets),
 * refreshed by the engine. See ADR-0009.
 */
fun liveBalanceOf(ledger: DayLedger, nowMs: Long, dayStartMs: Long): LiveBalance {
    val remaining = ((dayStartMs + MILLIS_PER_DAY - nowMs) / 1000L).coerceAtLeast(0)
    val spent = ledger.buckets.filter { it.kind == BucketKind.APP }.sumOf { it.seconds }
    return LiveBalance(remaining, spent)
}
