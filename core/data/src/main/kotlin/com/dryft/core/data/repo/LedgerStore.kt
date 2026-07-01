package com.dryft.core.data.repo

import com.dryft.core.data.db.DayBucketEntity
import com.dryft.core.data.db.DaySummaryEntity
import com.dryft.core.data.db.LedgerDao
import com.dryft.core.data.db.MerchantDailyEntity
import com.dryft.core.domain.model.BucketKind
import com.dryft.core.domain.model.DayBucket
import com.dryft.core.domain.model.DayLedger
import com.dryft.core.domain.model.MerchantTally
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/** Persistence seam for the ledger — keeps [LedgerRepositoryImpl] JVM-unit-testable behind a fake. */
interface LedgerStore {
    suspend fun save(dayStartMs: Long, ledger: DayLedger)
    fun observe(dayStartMs: Long): Flow<DayLedger>
}

class RoomLedgerStore @Inject constructor(private val dao: LedgerDao) : LedgerStore {

    override suspend fun save(dayStartMs: Long, ledger: DayLedger) {
        dao.clearBuckets(dayStartMs)
        dao.clearMerchants(dayStartMs)
        dao.upsertBuckets(
            ledger.buckets.map { DayBucketEntity(dayStartMs, it.kind.name, it.key ?: "", it.seconds) },
        )
        dao.upsertMerchants(
            ledger.merchants.map {
                MerchantDailyEntity(dayStartMs, it.pkg, it.foregroundSeconds, it.sessionCount, it.longestSessionSec, it.quickCheckCount)
            },
        )
        dao.upsertSummary(
            DaySummaryEntity(dayStartMs, ledger.elapsedSeconds, ledger.pickups, ledger.quickChecks, System.currentTimeMillis()),
        )
    }

    override fun observe(dayStartMs: Long): Flow<DayLedger> =
        combine(dao.buckets(dayStartMs), dao.merchants(dayStartMs), dao.summary(dayStartMs)) { b, m, s ->
            DayLedger(
                dayStartMs = dayStartMs,
                elapsedSeconds = s?.elapsedSeconds ?: 0,
                buckets = b.map { DayBucket(BucketKind.valueOf(it.kind), it.appKey.ifEmpty { null }, it.seconds) },
                merchants = m.map { MerchantTally(it.pkg, it.foregroundSeconds, it.sessionCount, it.longestSessionSec, it.quickCheckCount) },
                pickups = s?.pickups ?: 0,
                quickChecks = s?.quickChecks ?: 0,
            )
        }
}
