package com.dryft.core.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Layer 1, persisted. appKey holds the package for APP rows, "" for SLEEP/OFFLINE. */
@Entity(tableName = "day_bucket", primaryKeys = ["dayStartMs", "kind", "appKey"])
data class DayBucketEntity(
    val dayStartMs: Long,
    val kind: String,
    val appKey: String,
    val seconds: Long,
)

/** Layer 2, persisted (per-app daily tally). */
@Entity(tableName = "merchant_daily", primaryKeys = ["dayStartMs", "pkg"])
data class MerchantDailyEntity(
    val dayStartMs: Long,
    val pkg: String,
    val foregroundSeconds: Long,
    val sessionCount: Int,
    val longestSessionSec: Long,
    val quickCheckCount: Int,
    /** Minute-of-day per visit start (CSV) — the transactions dropdown's "opened at" times (v5). */
    val opensCsv: String = "",
)

@Entity(tableName = "day_summary")
data class DaySummaryEntity(
    @PrimaryKey val dayStartMs: Long,
    val elapsedSeconds: Long,
    val pickups: Int,
    val quickChecks: Int,
    val lastRefreshMs: Long,
    // Day-rhythm insights (v2): first/last foreground app + hourly foreground seconds as 24 CSV values.
    val firstOpenPkg: String? = null,
    val firstOpenMs: Long? = null,
    val lastOpenPkg: String? = null,
    val lastOpenMs: Long? = null,
    val hourlyCsv: String = "",
    // Day-story data (v3): "sec,topPkg,topSec" per part (M|A|E|N, |-joined), the best break, ping-pong count.
    val partsCsv: String = "",
    val bestBreakStartMs: Long? = null,
    val bestBreakSec: Long = 0,
    val switchCount: Int = 0,
    // The day-facts pass (v4): doorman, nightcap duration, pickup barcode + pulse, escalations, bench facts.
    val doormanPkg: String? = null,
    val doormanCount: Int = 0,
    val doormanUnlocks: Int = 0,
    val lastOpenDurSec: Long = 0,
    val pickupsCsv: String = "", // minute-of-day per pickup
    val avgPickupGapSec: Long = 0,
    val fastestRepickupSec: Long = 0,
    val escalationCount: Int = 0,
    val loyaltyPkg: String? = null,
    val loyaltyCount: Int = 0,
    val screenStreakSec: Long = 0,
    val medianSitSec: Long = 0,
)
