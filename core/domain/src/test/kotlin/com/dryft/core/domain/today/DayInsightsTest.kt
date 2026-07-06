package com.dryft.core.domain.today

import com.dryft.core.domain.model.AppSession
import com.dryft.core.domain.model.DayLedger
import com.dryft.core.domain.model.MerchantTally
import com.dryft.core.domain.model.Pickup
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DayInsightsTest {

    private val day = 0L // day starts at epoch 0 for easy math
    private fun h(hour: Int, min: Int = 0) = (hour * 60L + min) * 60_000L

    @Test fun hourly_distributes_sessions_across_hour_buckets() {
        val sessions = listOf(
            AppSession("a", h(9), h(9, 30)),        // 30m inside hour 9
            AppSession("b", h(10, 45), h(11, 15)),  // 15m in hour 10, 15m in hour 11
        )
        val hours = hourlyForeground(sessions, day)
        assertEquals(24, hours.size)
        assertEquals(1800, hours[9])
        assertEquals(900, hours[10])
        assertEquals(900, hours[11])
        assertEquals(0, hours[8])
    }

    @Test fun hourly_clamps_overlapping_sessions_to_the_hour() {
        val sessions = listOf(
            AppSession("a", h(9), h(10)),
            AppSession("b", h(9), h(10)), // impossible overlap; clamp keeps the hour honest
        )
        assertEquals(3600, hourlyForeground(sessions, day)[9])
    }

    @Test fun busiest_hour_picks_max_and_handles_empty() {
        assertEquals(11, busiestHour(List(24) { if (it == 11) 900L else 10L }))
        assertNull(busiestHour(emptyList()))
        assertNull(busiestHour(List(24) { 0L }))
    }

    @Test fun session_stats_aggregate_across_merchants() {
        val ledger = DayLedger(
            dayStartMs = 0, elapsedSeconds = 0, buckets = emptyList(),
            merchants = listOf(
                MerchantTally("a", foregroundSeconds = 600, sessionCount = 2, longestSessionSec = 500, quickCheckCount = 0),
                MerchantTally("b", foregroundSeconds = 300, sessionCount = 1, longestSessionSec = 300, quickCheckCount = 0),
            ),
            pickups = 0, quickChecks = 0,
        )
        val s = sessionStats(ledger)
        assertEquals(3, s.sessions)
        assertEquals(300, s.averageSeconds) // 900 / 3
        assertEquals("a", s.longestPkg)
        assertEquals(500, s.longestSeconds)
    }

    @Test fun parts_of_day_tally_time_and_top_app_per_chapter() {
        val sessions = listOf(
            AppSession("wa", h(7), h(7, 30)),    // morning 30m
            AppSession("yt", h(13), h(14)),      // afternoon 60m
            AppSession("ig", h(22), h(22, 20)),  // night (21–24) 20m
            AppSession("ig", h(2), h(2, 10)),    // small hours (0–5) 10m — its OWN chapter, not "night"
        )
        val parts = partOfDayTallies(sessions, day)
        val small = parts.first { it.part == DayPart.SMALL_HOURS }
        val morning = parts.first { it.part == DayPart.MORNING }
        val afternoon = parts.first { it.part == DayPart.AFTERNOON }
        val evening = parts.first { it.part == DayPart.EVENING }
        val night = parts.first { it.part == DayPart.NIGHT }
        assertEquals(600, small.seconds); assertEquals("ig", small.topPkg)
        assertEquals(1800, morning.seconds); assertEquals("wa", morning.topPkg)
        assertEquals(3600, afternoon.seconds); assertEquals("yt", afternoon.topPkg)
        assertEquals(0, evening.seconds)
        assertEquals(1200, night.seconds); assertEquals("ig", night.topPkg) // tonight only
    }

    @Test fun best_break_finds_longest_awake_gap_and_clips_at_sleep() {
        val sessions = listOf(
            AppSession("a", h(8), h(8, 10)),
            AppSession("b", h(10), h(10, 5)),   // gap 8:10→10:00 = 1h50m
            AppSession("c", h(10, 30), h(10, 40)),
        )
        // sleep 23:00→07:00 next day; the tail gap 10:40→now(22:00) would be 11h20m but clips at 23:00… not sleep-start? sleep starts 23h
        val sleep = listOf(h(23)..h(31))
        val b = bestBreak(sessions, sleep, day, nowMs = h(22))
        // tail gap 10:40→22:00 = 11h20m, starts awake, no sleep before 23:00 → wins
        assertEquals(h(10, 40), b!!.startMs)
        assertEquals((h(22) - h(10, 40)) / 1000, b.seconds)
    }

    @Test fun best_break_skips_gaps_that_begin_inside_sleep() {
        val sessions = listOf(AppSession("a", h(23, 30), h(23, 40)))
        val sleep = listOf(h(23)..h(31))
        // only gap = tail starting 23:40, inside sleep → no break
        assertNull(bestBreak(sessions, sleep, day, nowMs = h(23, 50)))
    }

    @Test fun rapid_switches_count_cross_app_bounces_only() {
        val sessions = listOf(
            AppSession("a", h(9), h(9, 5)),
            AppSession("b", h(9, 5), h(9, 6)),           // a→b instant: counts
            AppSession("a", h(9, 6), h(9, 7)),           // b→a instant: counts
            AppSession("a", h(9, 8), h(9, 9)),           // a→a: same app, no
            AppSession("c", h(11), h(11, 5)),            // 1h51m later: no
        )
        assertEquals(2, rapidSwitches(sessions))
    }

    @Test fun doorman_finds_the_most_frequent_first_app_after_unlock() {
        val sessions = listOf(
            AppSession("wa", h(8) + 5_000, h(8, 5)),      // unlock 8:00 → wa
            AppSession("ig", h(10) + 3_000, h(10, 4)),    // unlock 10:00 → ig
            AppSession("wa", h(12) + 10_000, h(12, 2)),   // unlock 12:00 → wa
            AppSession("yt", h(14, 30), h(15)),           // no nearby unlock
        )
        val unlocks = listOf(h(8), h(10), h(12))
        val d = doorman(sessions, unlocks)!!
        assertEquals("wa", d.pkg)
        assertEquals(2, d.count)
        assertEquals(3, d.unlocksMatched)
        assertNull(doorman(emptyList(), unlocks))
    }

    @Test fun loyalty_streak_finds_longest_same_app_run() {
        val s = listOf(
            AppSession("a", h(1), h(1, 1)), AppSession("b", h(2), h(2, 1)),
            AppSession("b", h(3), h(3, 1)), AppSession("b", h(4), h(4, 1)),
            AppSession("a", h(5), h(5, 1)),
        )
        val streak = loyaltyStreak(s)!!
        assertEquals("b", streak.pkg)
        assertEquals(3, streak.runLength)
        assertNull(loyaltyStreak(listOf(AppSession("a", h(1), h(1, 1))))) // a run of 1 isn't a streak
    }

    @Test fun median_sit_is_robust_to_one_binge() {
        val s = listOf(
            AppSession("a", 0, 30_000),        // 30s
            AppSession("a", h(1), h(1) + 40_000), // 40s
            AppSession("a", h(2), h(3)),       // 1h binge
        )
        assertEquals(40, medianSitSeconds(s)) // the mean would say ~20m; the median tells the truth
    }

    @Test fun screen_streak_merges_small_gaps_across_apps() {
        val s = listOf(
            AppSession("a", h(9), h(9, 20)),
            AppSession("b", h(9, 20) + 10_000, h(9, 50)), // 10s gap: same streak
            AppSession("c", h(11), h(11, 5)),             // big gap: new streak
        )
        assertEquals(50 * 60, longestScreenStreakSeconds(s))
    }

    @Test fun escalations_count_long_sits_born_from_unlocks() {
        val sessions = listOf(
            AppSession("a", h(9) + 5_000, h(9, 20)),  // 15m from unlock → escalation
            AppSession("b", h(12) + 5_000, h(12, 5)), // 5m: not long enough
            AppSession("c", h(15, 30), h(16)),        // long but no nearby unlock
        )
        assertEquals(1, escalationCount(sessions, listOf(h(9), h(12))))
    }

    @Test fun pickup_pulse_average_and_fastest() {
        val pickups = listOf(
            Pickup(h(9), h(9, 1)),        // ends 9:01
            Pickup(h(9, 3), h(9, 4)),     // gap 2m, ends 9:04
            Pickup(h(9, 4) + 11_000, h(9, 6)), // gap 11s
        )
        val p = pickupPulse(pickups)!!
        assertEquals(11, p.fastestRepickupSeconds)
        assertEquals((120 + 11) / 2L, p.averageGapSeconds)
        assertNull(pickupPulse(listOf(Pickup(0, 1))))
    }

    @Test fun top_apps_per_category_groups_and_ranks() {
        val apps = listOf(
            "com.instagram.android" to 300L,  // Social
            "com.twitter.android" to 200L,    // Social
            "com.whatsapp" to 400L,           // Communication
        )
        val result = topAppsPerCategory(apps, topN = 1)
        assertEquals(Category.Social, result[0].first.category)      // 500 total, biggest
        assertEquals(listOf("com.instagram.android" to 300L), result[0].second)
        assertEquals(Category.Communication, result[1].first.category)
    }
}
