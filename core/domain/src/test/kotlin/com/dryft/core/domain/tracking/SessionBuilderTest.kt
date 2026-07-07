package com.dryft.core.domain.tracking

import com.dryft.core.domain.model.AppSession
import com.dryft.core.domain.model.EventType
import com.dryft.core.domain.model.EventType.APP_PAUSED
import com.dryft.core.domain.model.EventType.APP_RESUMED
import com.dryft.core.domain.model.UsageEvent
import kotlin.test.Test
import kotlin.test.assertEquals

class SessionBuilderTest {
    private val b = SessionBuilder(graceGapMs = 45_000)
    private fun ev(p: String?, t: EventType, ts: Long) = UsageEvent(p, t, ts)

    @Test fun single_session() {
        val s = b.build(listOf(ev("ig", APP_RESUMED, 0), ev("ig", APP_PAUSED, 10_000)))
        assertEquals(listOf(AppSession("ig", 0, 10_000)), s)
    }

    @Test fun open_session_closed_at_end() {
        // RESUMED with no PAUSED (live app / lost close event) — previously dropped, now counted to endMs.
        val s = b.build(listOf(ev("ig", APP_RESUMED, 0)), endMs = 8_000)
        assertEquals(listOf(AppSession("ig", 0, 8_000)), s)
    }

    @Test fun open_session_ignored_without_end() {
        // No endMs (default 0) → no tail; a bare RESUMED yields nothing.
        assertEquals(emptyList(), b.build(listOf(ev("ig", APP_RESUMED, 0))))
    }

    @Test fun switch_closes_previous() {
        val s = b.build(
            listOf(
                ev("ig", APP_RESUMED, 0), ev("ig", APP_PAUSED, 5_000),
                ev("yt", APP_RESUMED, 5_000), ev("yt", APP_PAUSED, 9_000),
            ),
        )
        assertEquals(listOf(AppSession("ig", 0, 5_000), AppSession("yt", 5_000, 9_000)), s)
    }

    @Test fun brief_switch_within_grace_merges_same_app() {
        val s = b.build(
            listOf(
                ev("ig", APP_RESUMED, 0), ev("ig", APP_PAUSED, 60_000),
                ev("wa", APP_RESUMED, 60_000), ev("wa", APP_PAUSED, 65_000), // 5s detour
                ev("ig", APP_RESUMED, 65_000), ev("ig", APP_PAUSED, 120_000),
            ),
        )
        assertEquals(2, s.size)
        assertEquals(AppSession("ig", 0, 120_000), s.first { it.pkg == "ig" })
        assertEquals(AppSession("wa", 60_000, 65_000), s.first { it.pkg == "wa" })
    }

    @Test fun long_gap_splits_same_app() {
        val s = b.build(
            listOf(
                ev("ig", APP_RESUMED, 0), ev("ig", APP_PAUSED, 10_000),
                ev("ig", APP_RESUMED, 70_000), ev("ig", APP_PAUSED, 80_000), // 60s gap > grace
            ),
        )
        assertEquals(listOf(AppSession("ig", 0, 10_000), AppSession("ig", 70_000, 80_000)), s)
    }
}
