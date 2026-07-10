package com.dusk.core.domain.today

import com.dusk.core.domain.model.BucketKind
import com.dusk.core.domain.model.DayBucket
import com.dusk.core.domain.model.DayLedger

/**
 * Pure Today derivations (design-spec §4, product-spec §5.1) — no Android, JVM-unit-testable. The
 * ViewModel stays a thin adapter over these.
 */

/**
 * The human time bracket shown beside every raw seconds value (the dual-display law, product-spec §2):
 * `"1h 30m"` / `"45m"` / `"20s"`. Never makes the user do the math.
 */
fun humanBracket(seconds: Long): String {
    val s = seconds.coerceAtLeast(0)
    val h = s / 3600
    val m = (s % 3600) / 60
    return when {
        h > 0 && m > 0 -> "${h}h ${m}m"
        h > 0 -> "${h}h"
        m > 0 -> "${m}m"
        else -> "${s}s"
    }
}

/**
 * Layer-1 holdings, biggest first — so **Sleep and Offline naturally surface among the top holdings**
 * (product-spec §5.1). Ties keep input order (stable sort).
 */
fun todayHoldings(ledger: DayLedger): List<DayBucket> =
    ledger.buckets.sortedByDescending { it.seconds }

/** The at-a-glance footer figures (design-spec §4). Keys are packages; the UI resolves labels. */
data class AtAGlance(
    val biggestPurchaseKey: String?,
    val biggestPurchaseSeconds: Long,
    val pickups: Int,
    val quickChecks: Int,
    val longestSessionKey: String?,
    val longestSessionSeconds: Long,
)

fun atAGlance(ledger: DayLedger): AtAGlance {
    // Biggest *purchase* is an app spend — Sleep/Offline are holdings, not purchases.
    val topApp = ledger.buckets.filter { it.kind == BucketKind.APP }.maxByOrNull { it.seconds }
    val longest = ledger.merchants.maxByOrNull { it.longestSessionSec }
    return AtAGlance(
        biggestPurchaseKey = topApp?.key,
        biggestPurchaseSeconds = topApp?.seconds ?: 0L,
        pickups = ledger.pickups,
        quickChecks = ledger.quickChecks,
        longestSessionKey = longest?.pkg,
        longestSessionSeconds = longest?.longestSessionSec ?: 0L,
    )
}
