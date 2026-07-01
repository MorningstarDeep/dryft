package com.dryft.core.domain.tracking

import com.dryft.core.domain.model.EventType.SCREEN_OFF
import com.dryft.core.domain.model.EventType.SCREEN_ON
import com.dryft.core.domain.model.Pickup
import com.dryft.core.domain.model.UsageEvent

/** Screen events → pickups. An unmatched ON is superseded by the next ON. */
class PickupBuilder(private val quickCheckMs: Long = 15_000) {

    fun build(events: List<UsageEvent>): List<Pickup> {
        val scr = events
            .filter { it.type == SCREEN_ON || it.type == SCREEN_OFF }
            .sortedBy { it.timestampMs }
        val out = mutableListOf<Pickup>()
        var start: Long? = null
        for (e in scr) when (e.type) {
            SCREEN_ON -> start = e.timestampMs
            SCREEN_OFF -> if (start != null) {
                if (e.timestampMs > start) out += Pickup(start, e.timestampMs)
                start = null
            }
            else -> {}
        }
        return out
    }

    fun quickCheckCount(pickups: List<Pickup>) = pickups.count { it.isQuickCheck(quickCheckMs) }
}
