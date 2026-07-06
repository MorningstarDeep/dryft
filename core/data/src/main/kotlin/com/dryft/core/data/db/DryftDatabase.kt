package com.dryft.core.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [DayBucketEntity::class, MerchantDailyEntity::class, DaySummaryEntity::class],
    version = 5, // v5: merchant_daily.opensCsv (per-visit start minutes for the transactions dropdown)
    exportSchema = true,
)
abstract class DryftDatabase : RoomDatabase() {
    abstract fun ledgerDao(): LedgerDao
}
