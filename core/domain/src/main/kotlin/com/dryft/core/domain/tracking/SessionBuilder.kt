package com.dryft.core.domain.tracking

import com.dryft.core.domain.model.AppSession
import com.dryft.core.domain.model.EventType.APP_PAUSED
import com.dryft.core.domain.model.EventType.APP_RESUMED
import com.dryft.core.domain.model.UsageEvent

/**
 * Pairs RESUMED/PAUSED into raw segments (a new RESUMED closes any open one),
 * then merges adjacent same-package segments whose gap is below the grace gap
 * (a brief detour to another app and back counts as one session).
 */
class SessionBuilder(private val graceGapMs: Long = 45_000) {

    fun build(events: List<UsageEvent>, endMs: Long = 0L): List<AppSession> {
        val app = events
            .filter { it.type == APP_RESUMED || it.type == APP_PAUSED }
            .sortedBy { it.timestampMs }

        val raw = mutableListOf<AppSession>()
        var openPkg: String? = null
        var openStart = 0L
        for (e in app) {
            when (e.type) {
                APP_RESUMED -> {
                    val prev = openPkg
                    if (prev != null && e.timestampMs > openStart) {
                        raw += AppSession(prev, openStart, e.timestampMs)
                    }
                    openPkg = e.pkg
                    openStart = e.timestampMs
                }
                APP_PAUSED -> {
                    val open = openPkg
                    if (open != null && open == e.pkg) {
                        if (e.timestampMs > openStart) raw += AppSession(open, openStart, e.timestampMs)
                        openPkg = null
                    }
                }
                else -> {}
            }
        }
        // Close the still-open session at [endMs] (now): the LIVE foreground app, and any session whose
        // closing PAUSED never arrived (screen locked mid-app, query window clipped it) — previously dropped.
        openPkg?.let { if (endMs > openStart) raw += AppSession(it, openStart, endMs) }

        val byPkg = raw.sortedWith(compareBy({ it.pkg }, { it.startMs }))
        val merged = mutableListOf<AppSession>()
        for (s in byPkg) {
            val last = merged.lastOrNull()
            if (last != null && last.pkg == s.pkg && s.startMs - last.endMs < graceGapMs) {
                merged[merged.size - 1] = last.copy(endMs = maxOf(last.endMs, s.endMs))
            } else {
                merged += s
            }
        }
        return merged.sortedBy { it.startMs }
    }
}
