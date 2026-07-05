package com.dryft.core.domain.today

import com.dryft.core.domain.model.BucketKind
import com.dryft.core.domain.model.DayBucket
import com.dryft.core.domain.model.DayLedger
import com.dryft.core.domain.model.MerchantTally
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TodayViewTest {

    private fun ledger(
        buckets: List<DayBucket> = emptyList(),
        merchants: List<MerchantTally> = emptyList(),
        pickups: Int = 0,
        quickChecks: Int = 0,
    ) = DayLedger(
        dayStartMs = 0L,
        elapsedSeconds = 0L,
        buckets = buckets,
        merchants = merchants,
        pickups = pickups,
        quickChecks = quickChecks,
    )

    @Test fun bracket_covers_h_m_s_edges() {
        assertEquals("0s", humanBracket(0))
        assertEquals("20s", humanBracket(20))
        assertEquals("1m", humanBracket(60))
        assertEquals("59m", humanBracket(59 * 60))
        assertEquals("1h", humanBracket(3600))
        assertEquals("1h 1m", humanBracket(3661))
        assertEquals("1h 30m", humanBracket(5400))
        assertEquals("0s", humanBracket(-5)) // negatives clamp, never crash the hero
    }

    @Test fun holdings_sorted_biggest_first() {
        val l = ledger(
            buckets = listOf(
                DayBucket(BucketKind.APP, "com.a", 100),
                DayBucket(BucketKind.SLEEP, null, 28_800),
                DayBucket(BucketKind.OFFLINE, null, 3_600),
            ),
        )
        assertEquals(listOf(28_800L, 3_600L, 100L), todayHoldings(l).map { it.seconds })
    }

    @Test fun biggest_purchase_is_top_app_not_sleep_or_offline() {
        val l = ledger(
            buckets = listOf(
                DayBucket(BucketKind.SLEEP, null, 28_800), // biggest holding, but not a purchase
                DayBucket(BucketKind.APP, "com.insta", 5_000),
                DayBucket(BucketKind.APP, "com.wa", 1_000),
            ),
        )
        val g = atAGlance(l)
        assertEquals("com.insta", g.biggestPurchaseKey)
        assertEquals(5_000L, g.biggestPurchaseSeconds)
    }

    @Test fun longest_session_is_max_across_merchants() {
        val l = ledger(
            merchants = listOf(
                MerchantTally("com.a", foregroundSeconds = 900, sessionCount = 3, longestSessionSec = 300, quickCheckCount = 1),
                MerchantTally("com.b", foregroundSeconds = 700, sessionCount = 1, longestSessionSec = 700, quickCheckCount = 0),
            ),
            pickups = 12,
            quickChecks = 4,
        )
        val g = atAGlance(l)
        assertEquals("com.b", g.longestSessionKey)
        assertEquals(700L, g.longestSessionSeconds)
        assertEquals(12, g.pickups)
        assertEquals(4, g.quickChecks)
    }

    @Test fun empty_ledger_yields_nulls_and_zeros() {
        val g = atAGlance(ledger())
        assertNull(g.biggestPurchaseKey)
        assertNull(g.longestSessionKey)
        assertEquals(0L, g.biggestPurchaseSeconds)
        assertEquals(0L, g.longestSessionSeconds)
        assertEquals(emptyList(), todayHoldings(ledger()))
    }
}
