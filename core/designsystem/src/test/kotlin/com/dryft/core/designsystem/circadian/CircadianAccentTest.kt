package com.dryft.core.designsystem.circadian

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CircadianAccentTest {

    private fun r(argb: Long) = ((argb shr 16) and 0xFF).toInt()
    private fun g(argb: Long) = ((argb shr 8) and 0xFF).toInt()
    private fun b(argb: Long) = (argb and 0xFF).toInt()

    @Test fun `keyframe minute returns exact anchor hue`() {
        for (phase in CircadianAccent.phases) {
            assertEquals(phase.argb, CircadianAccent.accentAt(phase.startMinute), "phase ${phase.name}")
        }
    }

    @Test fun `midpoint interpolates between neighbouring anchors`() {
        val a = CircadianAccent.phases[0]
        val next = CircadianAccent.phases[1]
        val mid = (a.startMinute + next.startMinute) / 2
        val c = CircadianAccent.accentAt(mid)
        // each channel lies (inclusively) between the two anchors
        assertTrue(r(c) in minOf(r(a.argb), r(next.argb))..maxOf(r(a.argb), r(next.argb)), "R interp")
        assertTrue(g(c) in minOf(g(a.argb), g(next.argb))..maxOf(g(a.argb), g(next.argb)), "G interp")
        assertTrue(b(c) in minOf(b(a.argb), b(next.argb))..maxOf(b(a.argb), b(next.argb)), "B interp")
    }

    @Test fun `cycle is smooth and wraps continuously at midnight`() {
        // Max per-channel jump between any two consecutive minutes (including 23:59 -> 00:00) is tiny.
        var maxJump = 0
        var prev = CircadianAccent.accentAt(0)
        for (m in 1..1440) {                 // 1440 wraps back to 0
            val cur = CircadianAccent.accentAt(m % 1440)
            maxJump = maxOf(
                maxJump,
                kotlin.math.abs(r(cur) - r(prev)),
                kotlin.math.abs(g(cur) - g(prev)),
                kotlin.math.abs(b(cur) - b(prev)),
            )
            prev = cur
        }
        assertTrue(maxJump <= 3, "no visible jumps; max per-minute channel step = $maxJump")
    }

    @Test fun `every minute holds WCAG contrast at least 4_5 on the dark base`() {
        for (m in 0 until 1440) {
            val c = CircadianAccent.accentAt(m)
            val ratio = CircadianAccent.contrastOnBase(c)
            assertTrue(ratio >= 4.5, "minute $m accent=${c.toString(16)} contrast=$ratio")
        }
    }

    @Test fun `contrastOnBase matches a known WCAG value`() {
        // white on the base: L_white=1.0, L_base~0.00443 -> (1.05)/(0.05443) ~= 19.3
        val ratio = CircadianAccent.contrastOnBase(0xFFFFFFFF)
        assertTrue(ratio in 19.0..21.0, "white contrast was $ratio")
    }

    @Test fun `phases are ordered, start at midnight, and tile 24h`() {
        val p = CircadianAccent.phases
        assertTrue(p.isNotEmpty())
        assertEquals(0, p.first().startMinute, "cycle anchors at midnight")
        assertEquals(p.sortedBy { it.startMinute }, p, "phases ordered by minute")
        assertTrue(p.all { it.startMinute in 0 until 1440 }, "all anchors within a day")
        assertEquals(p.map { it.startMinute }.toSet().size, p.size, "no duplicate anchors")
    }
}
