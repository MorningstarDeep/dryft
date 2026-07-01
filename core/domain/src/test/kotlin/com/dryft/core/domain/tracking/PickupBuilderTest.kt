package com.dryft.core.domain.tracking

import com.dryft.core.domain.model.EventType
import com.dryft.core.domain.model.EventType.SCREEN_OFF
import com.dryft.core.domain.model.EventType.SCREEN_ON
import com.dryft.core.domain.model.Pickup
import com.dryft.core.domain.model.UsageEvent
import kotlin.test.Test
import kotlin.test.assertEquals

class PickupBuilderTest {
    private val b = PickupBuilder(quickCheckMs = 15_000)
    private fun ev(t: EventType, ts: Long) = UsageEvent(null, t, ts)

    @Test fun pickup_pair() {
        val p = b.build(listOf(ev(SCREEN_ON, 0), ev(SCREEN_OFF, 9_000)))
        assertEquals(listOf(Pickup(0, 9_000)), p)
    }

    @Test fun quick_check_count() {
        val p = b.build(
            listOf(
                ev(SCREEN_ON, 0), ev(SCREEN_OFF, 9_000),
                ev(SCREEN_ON, 20_000), ev(SCREEN_OFF, 60_000),
            ),
        )
        assertEquals(1, b.quickCheckCount(p)) // only the 9s one
    }
}
