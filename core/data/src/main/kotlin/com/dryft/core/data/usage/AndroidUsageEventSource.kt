package com.dryft.core.data.usage

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import com.dryft.core.domain.model.EventType
import com.dryft.core.domain.model.UsageEvent
import com.dryft.core.domain.repo.UsageEventSource
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.TimeZone
import javax.inject.Inject

/**
 * The only data source (ADR-0009): UsageStatsManager.queryEvents — retroactively queryable, so the
 * ledger self-heals on every read. NEVER AccessibilityService.
 */
class AndroidUsageEventSource @Inject constructor(
    @param:ApplicationContext private val ctx: Context,
) : UsageEventSource {

    private val usm get() = ctx.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

    override suspend fun events(startMs: Long, endMs: Long): List<UsageEvent> {
        val out = ArrayList<UsageEvent>()
        val it = usm.queryEvents(startMs, endMs)
        val e = UsageEvents.Event()
        while (it.hasNextEvent()) {
            it.getNextEvent(e)
            val type = when (e.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> EventType.APP_RESUMED // int 1 (was MOVE_TO_FOREGROUND)
                UsageEvents.Event.ACTIVITY_PAUSED -> EventType.APP_PAUSED // int 2 (was MOVE_TO_BACKGROUND)
                UsageEvents.Event.SCREEN_INTERACTIVE -> EventType.SCREEN_ON
                UsageEvents.Event.SCREEN_NON_INTERACTIVE -> EventType.SCREEN_OFF
                UsageEvents.Event.KEYGUARD_HIDDEN -> EventType.USER_PRESENT
                else -> null
            } ?: continue
            out += UsageEvent(e.packageName, type, e.timeStamp)
        }
        return out
    }

    override fun zoneOffsetMs(atMs: Long): Int = TimeZone.getDefault().getOffset(atMs)
}
