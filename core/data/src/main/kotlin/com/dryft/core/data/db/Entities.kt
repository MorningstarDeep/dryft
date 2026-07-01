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
)

@Entity(tableName = "day_summary")
data class DaySummaryEntity(
    @PrimaryKey val dayStartMs: Long,
    val elapsedSeconds: Long,
    val pickups: Int,
    val quickChecks: Int,
    val lastRefreshMs: Long,
)
