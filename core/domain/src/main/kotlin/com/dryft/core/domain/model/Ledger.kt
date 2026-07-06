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
    /** Minute-of-day of each visit's start — the "when exactly did I open it" list. */
    val openMinutes: List<Int> = emptyList(),
)

/** A moment an app came to the foreground (first/last open of the day). */
data class AppMoment(val pkg: String, val timestampMs: Long)

data class DayLedger(
    val dayStartMs: Long,
    val elapsedSeconds: Long,
    val buckets: List<DayBucket>,
    val merchants: List<MerchantTally>,
    val pickups: Int,
    val quickChecks: Int,
    // Day-rhythm insights (defaults keep old fakes/tests valid):
    val firstOpen: AppMoment? = null,
    val lastOpen: AppMoment? = null,
    /** Foreground seconds per hour-of-day — 24 entries (empty when not computed). */
    val hourlySeconds: List<Long> = emptyList(),
    // Day-story chapters + singular moments (v3):
    val parts: List<com.dryft.core.domain.today.PartTally> = emptyList(),
    val bestBreak: com.dryft.core.domain.today.PhoneBreak? = null,
    val rapidSwitches: Int = 0,
    // The day-facts pass (v4 — docs/plans/2026-07-05-day-facts-catalog.md):
    val doorman: com.dryft.core.domain.today.Doorman? = null,
    val lastOpenDurSec: Long = 0,
    /** Minute-of-day of every pickup — the barcode's ticks. */
    val pickupMinutes: List<Int> = emptyList(),
    val pulse: com.dryft.core.domain.today.PickupPulse? = null,
    val escalations: Int = 0,
    val loyalty: com.dryft.core.domain.today.LoyaltyStreak? = null,
    val screenStreakSec: Long = 0,
    val medianSitSec: Long = 0,
)

/** Declared sleep window as local minutes-of-day (e.g. 1380 = 23:00, 420 = 07:00). */
data class SleepWindow(val startMinute: Int, val endMinute: Int)
