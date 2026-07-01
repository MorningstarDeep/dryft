package com.dryft.core.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface LedgerDao {
    @Upsert suspend fun upsertBuckets(b: List<DayBucketEntity>)
    @Upsert suspend fun upsertMerchants(m: List<MerchantDailyEntity>)
    @Upsert suspend fun upsertSummary(s: DaySummaryEntity)

    @Query("DELETE FROM day_bucket WHERE dayStartMs = :day") suspend fun clearBuckets(day: Long)
    @Query("DELETE FROM merchant_daily WHERE dayStartMs = :day") suspend fun clearMerchants(day: Long)

    @Query("SELECT * FROM day_bucket WHERE dayStartMs = :day") fun buckets(day: Long): Flow<List<DayBucketEntity>>
    @Query("SELECT * FROM merchant_daily WHERE dayStartMs = :day") fun merchants(day: Long): Flow<List<MerchantDailyEntity>>
    @Query("SELECT * FROM day_summary WHERE dayStartMs = :day") fun summary(day: Long): Flow<DaySummaryEntity?>
}
