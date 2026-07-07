package com.dryft.core.data.repo

import com.dryft.core.domain.model.DayLedger
import com.dryft.core.domain.model.EventType.APP_PAUSED
import com.dryft.core.domain.model.EventType.APP_RESUMED
import com.dryft.core.domain.model.SleepWindow
import com.dryft.core.domain.model.UsageEvent
import com.dryft.core.domain.repo.SettingsRepository
import com.dryft.core.domain.repo.UsageEventSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test
import kotlin.test.assertEquals

class LedgerRepositoryImplTest {

    private class FakeSource(val evs: List<UsageEvent>, val offset: Int) : UsageEventSource {
        override suspend fun events(startMs: Long, endMs: Long) = evs.filter { it.timestampMs in startMs..endMs }
        override fun zoneOffsetMs(atMs: Long) = offset
    }

    private class FakeSettings(private val w: SleepWindow) : SettingsRepository {
        override val sleepWindow = flowOf(w)
        override suspend fun setSleepWindow(w: SleepWindow) {}
        override val userName = flowOf("")
        override suspend fun setUserName(name: String) {}
        override val lastSealDay = flowOf(0L)
        override suspend fun setLastSealDay(dayStartMs: Long) {}
        override val sealMinute = flowOf(23 * 60)
        override suspend fun setSealMinute(minute: Int) {}
    }

    private class FakeStore : LedgerStore {
        val saved = MutableStateFlow<DayLedger?>(null)
        override suspend fun save(dayStartMs: Long, ledger: DayLedger) { saved.value = ledger }
        override fun observe(dayStartMs: Long) = saved.filterNotNull()
    }

    @Test fun refreshToday_builds_ledger_and_layer1_sums_to_elapsed() = runTest {
        // ig used 20s inside a 100s day; offset 0 -> day starts at 0, now = 100_000.
        val src = FakeSource(
            listOf(UsageEvent("ig", APP_RESUMED, 10_000), UsageEvent("ig", APP_PAUSED, 30_000)),
            offset = 0,
        )
        val repo = LedgerRepositoryImpl(
            source = src,
            store = FakeStore(),
            settings = FakeSettings(SleepWindow(1380, 420)),
            clock = { 100_000L },
            systemPkgs = SystemPackages(emptySet()),
        )

        val l = repo.refreshToday()

        assertEquals(20L, l.merchants.first { it.pkg == "ig" }.foregroundSeconds)
        assertEquals(100L, l.buckets.sumOf { it.seconds }) // core invariant: Layer 1 == elapsed
        assertEquals(100L, l.elapsedSeconds)
    }
}
