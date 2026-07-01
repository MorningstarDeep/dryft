package com.dryft.core.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LedgerTest {
    @Test fun pickup_quickCheck_threshold() {
        assertTrue(Pickup(0, 10_000).isQuickCheck(15_000))
        assertFalse(Pickup(0, 20_000).isQuickCheck(15_000))
    }

    @Test fun session_duration() {
        assertEquals(5_000, AppSession("ig", 1_000, 6_000).durationMs)
    }
}
