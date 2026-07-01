package com.dryft.core.domain.time

fun interface Clock {
    fun nowMs(): Long
}

/**
 * Local-day boundaries in epoch ms.
 * [zoneOffsetMs] = current UTC offset in ms (DST-aware), supplied by the Android layer.
 */
data class DayBoundaries(val startMs: Long, val endMs: Long) {
    companion object {
        fun of(nowMs: Long, zoneOffsetMs: Int): DayBoundaries {
            val local = nowMs + zoneOffsetMs
            val dayStartLocal = local - (local % MILLIS_PER_DAY)
            val startMs = dayStartLocal - zoneOffsetMs
            return DayBoundaries(startMs, startMs + MILLIS_PER_DAY)
        }

        const val MILLIS_PER_DAY = 86_400_000L
    }
}
