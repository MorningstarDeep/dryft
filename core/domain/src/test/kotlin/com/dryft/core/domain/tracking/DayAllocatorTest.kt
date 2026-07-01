package com.dryft.core.domain.tracking

import com.dryft.core.domain.model.AppSession
import com.dryft.core.domain.model.BucketKind
import kotlin.test.Test
import kotlin.test.assertEquals

class DayAllocatorTest {
    private val a = DayAllocator()
    private val day0 = 0L
    private val now = 100_000L // 100s elapsed today

    @Test fun buckets_sum_to_elapsed_and_app_beats_sleep() {
        // sleep covers [0,100k]; ig used [10k,30k] inside sleep -> ig=20s, sleep=80s, offline=0
        val (buckets, _) = a.allocate(
            sessions = listOf(AppSession("ig", 10_000, 30_000)),
            sleep = listOf(0L..100_000L), dayStartMs = day0, nowMs = now,
        )
        assertEquals(100L, buckets.sumOf { it.seconds })
        assertEquals(20L, buckets.first { it.kind == BucketKind.APP && it.key == "ig" }.seconds)
        assertEquals(80L, buckets.first { it.kind == BucketKind.SLEEP }.seconds)
    }

    @Test fun offline_is_remainder() {
        val (buckets, _) = a.allocate(listOf(AppSession("ig", 0, 40_000)), emptyList(), day0, now)
        assertEquals(60L, buckets.first { it.kind == BucketKind.OFFLINE }.seconds) // 100-40
    }

    @Test fun session_clipped_to_now() {
        val (_, tally) = a.allocate(listOf(AppSession("ig", 50_000, 200_000)), emptyList(), day0, now)
        assertEquals(50L, tally.first().foregroundSeconds) // clipped at now=100k -> 50s
    }
}
