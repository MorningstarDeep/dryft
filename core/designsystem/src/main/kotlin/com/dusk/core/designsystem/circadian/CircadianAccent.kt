package com.dusk.core.designsystem.circadian

import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * The circadian accent engine (design-spec §8) — PURE Kotlin, ARGB [Long] (0xAARRGGBB), no Android,
 * JVM-testable. The circadian accent + value-glow are ONE engine: a sun-following cycle that drifts through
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

    /**
     * The sun-following cycle — a full 24-hour wheel (founder: rich solid colours tracking the real
     * day/night arc, perceptibly shifting every ~30 min): **bright vivid colours from sunrise through the
     * day; from sunset onward an immediate, steady slide into dark, cool — but still saturated, never
     * muted — night colours.** Hourly anchors + per-minute interpolation = a clear half-step every 30 min.
     * Every anchor holds the locked 4.5:1 floor (luminance ≥ ~0.21, hand-verified; the every-minute test
     * is the guarantee). Gold only at sunrise + golden hour; no orange overload, no pink.
     */
    val phases: List<Phase> = listOf(
        Phase("midnight-indigo", 0, 0xFF7476E0),   // deep rich indigo — the night register
        Phase("night-indigo-blue", 60, 0xFF6F7FE3),
        Phase("small-hours-blue", 120, 0xFF6B8AE6),
        Phase("deep-night-blue", 180, 0xFF6A97EA),
        Phase("pre-dawn-blue", 240, 0xFF74A8EE),
        Phase("dawn-blue", 300, 0xFF86B9F0),       // 05:00 — the sky lightens
        Phase("first-light-gold", 360, 0xFFE2C468),
        Phase("sunrise-gold", 420, 0xFFF2C763),    // 07:00 — bright sunrise gold
        Phase("morning-lime", 480, 0xFFABDB7C),
        Phase("morning-green", 540, 0xFF7CDFA9),
        Phase("late-morning-mint", 600, 0xFF7BE3B8),
        Phase("mint-cyan", 660, 0xFF7EE0D8),
        Phase("midday-cyan", 720, 0xFF7FDCF9),     // 12:00 — the brightest point
        Phase("early-afternoon-sky", 780, 0xFF86D6FA),
        Phase("afternoon-mint", 840, 0xFF85E0A9),
        Phase("afternoon-green", 900, 0xFF8CDF86),
        Phase("late-afternoon-lime", 960, 0xFFC0D970),
        Phase("golden-hour", 1020, 0xFFEBC060),    // 17:00 — warm money-gold
        Phase("sundown-green", 1080, 0xFF66C393),
        Phase("sunset-teal", 1140, 0xFF35AC9C),    // 19:00 — sunset: the slide into night begins at once
        Phase("deep-teal", 1200, 0xFF2E9E8F),      // 20:00 — already dark rich teal
        Phase("night-blue", 1260, 0xFF5A7BE0),     // 21:00 — deep rich blue (no pale steel/sky blue)
        Phase("violet-indigo", 1320, 0xFF7C74E4),  // 22:00
        Phase("dusk-violet", 1380, 0xFF8B74E6),    // 23:00 — deep violet, wrapping to midnight indigo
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
