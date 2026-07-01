package com.dryft.core.domain.model

/** Raw normalized event from the OS usage stream (apps + screen + unlock). */
enum class EventType { APP_RESUMED, APP_PAUSED, SCREEN_ON, SCREEN_OFF, USER_PRESENT }

data class UsageEvent(val pkg: String?, val type: EventType, val timestampMs: Long)

/** A continuous foreground stretch of one app (after grace-gap merging). */
data class AppSession(val pkg: String, val startMs: Long, val endMs: Long) {
    val durationMs get() = endMs - startMs
}

/** A screen-on → screen-off stretch (one phone "pickup"). */
data class Pickup(val startMs: Long, val endMs: Long) {
    val durationMs get() = endMs - startMs
    fun isQuickCheck(thresholdMs: Long) = durationMs < thresholdMs
}

enum class BucketKind { APP, SLEEP, OFFLINE }

/** Layer 1 — where the day's seconds went. APP buckets carry the package in [key]. */
data class DayBucket(val kind: BucketKind, val key: String?, val seconds: Long)

/** Layer 2 — per-app foreground tally (cross-cutting; never summed with Layer 1). */
data class MerchantTally(
    val pkg: String,
    val foregroundSeconds: Long,
    val sessionCount: Int,
    val longestSessionSec: Long,
    val quickCheckCount: Int,
)

data class DayLedger(
    val dayStartMs: Long,
    val elapsedSeconds: Long,
    val buckets: List<DayBucket>,
    val merchants: List<MerchantTally>,
    val pickups: Int,
    val quickChecks: Int,
)

/** Declared sleep window as local minutes-of-day (e.g. 1380 = 23:00, 420 = 07:00). */
data class SleepWindow(val startMinute: Int, val endMinute: Int)
