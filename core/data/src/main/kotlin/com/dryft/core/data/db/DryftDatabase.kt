package com.dryft.core.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [DayBucketEntity::class, MerchantDailyEntity::class, DaySummaryEntity::class],
    version = 4, // v4: day_summary fact columns (doorman, nightcap, pickup barcode/pulse, bench facts)
    exportSchema = true,
)
abstract class DryftDatabase : RoomDatabase() {
    abstract fun ledgerDao(): LedgerDao
}
