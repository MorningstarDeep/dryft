package com.dryft.core.designsystem.circadian

import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * The circadian accent engine (design-spec §8) — PURE Kotlin, ARGB [Long] (0xAARRGGBB), no Android,
 * JVM-testable. The Rift accent + value-glow are ONE engine: a sun-following cycle that drifts through
 * rich colors across the day and loops. Indigo/twilight is the brand anchor (minute 0). Every phase —
 * and every interpolated minute between them — holds text/UI contrast >= 4.5:1 on the dark base
 * (the accessibility guarantee, enforced by CircadianAccentTest).
 *
 * Colors are the vivid, light hues that sit as high-contrast glow/accent on the dark base; the *darkness*
 * of night is expressed by glow intensity/radius (remaining balance), never by a dark accent hue.
 */
object CircadianAccent {

    /** A keyframe: the cycle interpolates smoothly from each anchor to the next, wrapping at midnight. */
    data class Phase(val name: String, val startMinute: Int, val argb: Long)

    private const val DAY = 1440
    private const val BASE = 0xFF0D0E12L

    /** The sun-following cycle. Anchors chosen so every phase (and interpolation) clears WCAG 4.5:1. */
    val phases: List<Phase> = listOf(
        Phase("night-indigo", 0, 0xFF9A9AF2),       // 00:00 — brand anchor (indigo/twilight)
        Phase("dawn-blue", 300, 0xFF74B4F2),         // 05:00
        Phase("morning-yellow", 480, 0xFFFFD65C),    // 08:00
        Phase("midday-gold", 720, 0xFFFFCB84),       // 12:00
        Phase("afternoon-orange", 930, 0xFFFF9E6B),  // 15:30
        Phase("golden", 1080, 0xFFF0A85E),           // 18:00
        Phase("evening-teal", 1200, 0xFF5ED2C2),     // 20:00
        Phase("dusk-twilight", 1320, 0xFFA88CEE),    // 22:00 — cools back toward the indigo anchor
    )

    /** The live accent for a minute-of-day [0,1440); wraps continuously at midnight. */
    fun accentAt(minuteOfDay: Int): Long {
        val m = ((minuteOfDay % DAY) + DAY) % DAY
        val n = phases.size
        val i = phases.indexOfLast { it.startMinute <= m }.coerceAtLeast(0)
        val a = phases[i]
        val b = phases[(i + 1) % n]
        val start = a.startMinute
        val end = if (b.startMinute > start) b.startMinute else b.startMinute + DAY
        val t = (m - start).toDouble() / (end - start)
        return lerpArgb(a.argb, b.argb, t)
        // ponytail: sRGB lerp; upgrade to OKLab if a phase reads muddy.
    }

    /** WCAG 2.1 contrast ratio of [argb] against the base surface #0D0E12. */
    fun contrastOnBase(argb: Long): Double {
        val hi = maxOf(relativeLuminance(argb), relativeLuminance(BASE))
        val lo = minOf(relativeLuminance(argb), relativeLuminance(BASE))
        return (hi + 0.05) / (lo + 0.05)
    }

    private fun lerpArgb(a: Long, b: Long, t: Double): Long {
        fun ch(shift: Int): Long {
            val ca = (a shr shift) and 0xFF
            val cb = (b shr shift) and 0xFF
            return (ca + ((cb - ca) * t).roundToInt()).toLong() and 0xFF
        }
        return (0xFFL shl 24) or (ch(16) shl 16) or (ch(8) shl 8) or ch(0)
    }

    private fun relativeLuminance(argb: Long): Double {
        fun lin(channel: Long): Double {
            val s = channel / 255.0
            return if (s <= 0.03928) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
        }
        val r = lin((argb shr 16) and 0xFF)
        val g = lin((argb shr 8) and 0xFF)
        val b = lin(argb and 0xFF)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }
}
