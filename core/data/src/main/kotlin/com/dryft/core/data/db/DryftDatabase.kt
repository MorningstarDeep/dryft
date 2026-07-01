package com.dryft.core.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [DayBucketEntity::class, MerchantDailyEntity::class, DaySummaryEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class DryftDatabase : RoomDatabase() {
    abstract fun ledgerDao(): LedgerDao
}
