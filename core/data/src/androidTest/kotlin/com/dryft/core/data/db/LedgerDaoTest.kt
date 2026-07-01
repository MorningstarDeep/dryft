package com.dryft.core.data.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LedgerDaoTest {
    private lateinit var db: DryftDatabase
    private lateinit var dao: LedgerDao

    @Before fun setup() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(ctx, DryftDatabase::class.java).build()
        dao = db.ledgerDao()
    }

    @After fun teardown() = db.close()

    @Test fun upsert_and_read_buckets() = runTest {
        dao.upsertBuckets(listOf(DayBucketEntity(0, "APP", "ig", 20)))
        assertEquals(20L, dao.buckets(0).first().first().seconds)
    }
}
