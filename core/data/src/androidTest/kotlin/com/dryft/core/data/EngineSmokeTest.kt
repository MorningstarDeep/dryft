package com.dryft.core.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dryft.core.data.db.DryftDatabase
import com.dryft.core.data.repo.LedgerRepositoryImpl
import com.dryft.core.data.repo.RoomLedgerStore
import com.dryft.core.data.usage.AndroidUsageEventSource
import com.dryft.core.data.usage.UsageAccess
import com.dryft.core.domain.model.SleepWindow
import com.dryft.core.domain.repo.SettingsRepository
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.runner.RunWith

/**
 * End-to-end engine check on a real device: reconstruct today's ledger from UsageStatsManager and
 * assert the core invariant — Layer 1 buckets sum to elapsed seconds. Skips if access not granted.
 */
@RunWith(AndroidJUnit4::class)
class EngineSmokeTest {

    @Test fun layer1_sums_to_elapsed() = runTest {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        assumeTrue("Usage Access not granted on device", UsageAccess.isGranted(ctx))

        val db = Room.inMemoryDatabaseBuilder(ctx, DryftDatabase::class.java).build()
        val settings = object : SettingsRepository {
            override val sleepWindow = flowOf(SleepWindow(1380, 420))
            override suspend fun setSleepWindow(w: SleepWindow) {}
            override val userName = flowOf("")
            override suspend fun setUserName(name: String) {}
            override val lastSealDay = flowOf(0L)
            override suspend fun setLastSealDay(dayStartMs: Long) {}
            override val sealMinute = flowOf(23 * 60)
            override suspend fun setSealMinute(minute: Int) {}
        }
        val repo = LedgerRepositoryImpl(
            source = AndroidUsageEventSource(ctx),
            store = RoomLedgerStore(db.ledgerDao()),
            settings = settings,
            clock = { System.currentTimeMillis() },
        )

        val l = repo.refreshToday()
        assertEquals(l.elapsedSeconds, l.buckets.sumOf { it.seconds })
        db.close()
    }
}
