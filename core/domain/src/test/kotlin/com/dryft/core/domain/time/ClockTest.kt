package com.dryft.core.domain.time

import kotlin.test.Test
import kotlin.test.assertEquals

class ClockTest {
    private val day = DayBoundaries.MILLIS_PER_DAY

    @Test fun utc_boundaries_span_exactly_one_day() {
        val b = DayBoundaries.of(nowMs = 90_000_000L, zoneOffsetMs = 0)
        assertEquals(day, b.endMs - b.startMs)
        assertEquals(day, b.startMs) // 90,000,000 ms is day 1 in UTC -> start = 86,400,000
    }

    @Test fun positive_offset_shifts_local_midnight() {
        // +5:30 (India). now = 2ms past local midnight on day 1.
        val offset = (5 * 60 + 30) * 60_000
        val now = day - offset + 2 // local = day + 2
        val b = DayBoundaries.of(now, offset)
        assertEquals(now - 2, b.startMs) // local midnight, back in epoch ms
        assertEquals(day, b.endMs - b.startMs)
    }
}
