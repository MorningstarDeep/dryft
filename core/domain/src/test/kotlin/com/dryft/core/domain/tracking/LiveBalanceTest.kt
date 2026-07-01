package com.dryft.core.domain.tracking

import com.dryft.core.domain.model.BucketKind
import com.dryft.core.domain.model.DayBucket
import com.dryft.core.domain.model.DayLedger
import kotlin.test.Test
import kotlin.test.assertEquals

class LiveBalanceTest {
    @Test fun remaining_is_seconds_to_midnight() {
        val ledger = DayLedger(
            dayStartMs = 0, elapsedSeconds = 100,
            buckets = listOf(DayBucket(BucketKind.APP, "ig", 40)),
            merchants = emptyList(), pickups = 0, quickChecks = 0,
        )
        val lb = liveBalanceOf(ledger, nowMs = 100_000, dayStartMs = 0)
        assertEquals(86_300L, lb.remainingSeconds) // 86400 - 100
        assertEquals(40L, lb.spentSeconds) // phone foreground
    }
}
