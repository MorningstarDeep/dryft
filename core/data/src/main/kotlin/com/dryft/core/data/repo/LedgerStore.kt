package com.dryft.core.data.repo

import androidx.room.withTransaction
import com.dryft.core.data.db.DayBucketEntity
import com.dryft.core.data.db.DaySummaryEntity
import com.dryft.core.data.db.DryftDatabase
import com.dryft.core.data.db.LedgerDao
import com.dryft.core.data.db.MerchantDailyEntity
import com.dryft.core.domain.model.AppMoment
import com.dryft.core.domain.model.BucketKind
import com.dryft.core.domain.model.DayBucket
import com.dryft.core.domain.model.DayLedger
import com.dryft.core.domain.model.MerchantTally
import com.dryft.core.domain.today.DayPart
import com.dryft.core.domain.today.Doorman
import com.dryft.core.domain.today.LoyaltyStreak
import com.dryft.core.domain.today.PartTally
import com.dryft.core.domain.today.PhoneBreak
import com.dryft.core.domain.today.PickupPulse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/** Persistence seam for the ledger — keeps [LedgerRepositoryImpl] JVM-unit-testable behind a fake. */
interface LedgerStore {
    suspend fun save(dayStartMs: Long, ledger: DayLedger)
    fun observe(dayStartMs: Long): Flow<DayLedger>
}

class RoomLedgerStore @Inject constructor(
    private val db: DryftDatabase,
    private val dao: LedgerDao,
) : LedgerStore {

    /**
     * One atomic transaction so `observe()` never sees the transient **empty** state between the DELETEs
     * and the INSERTs. Without this, Room fires a change notification after each write and the UI blanks
     * then repopulates on every refresh (the "keeps reloading everything" bug).
     */
    override suspend fun save(dayStartMs: Long, ledger: DayLedger) = db.withTransaction {
        dao.clearBuckets(dayStartMs)
        dao.clearMerchants(dayStartMs)
        dao.upsertBuckets(
            ledger.buckets.map { DayBucketEntity(dayStartMs, it.kind.name, it.key ?: "", it.seconds) },
        )
        dao.upsertMerchants(
            ledger.merchants.map {
                MerchantDailyEntity(
                    dayStartMs, it.pkg, it.foregroundSeconds, it.sessionCount, it.longestSessionSec,
                    it.quickCheckCount, it.openMinutes.joinToString(","),
                )
            },
        )
        dao.upsertSummary(
            DaySummaryEntity(
                dayStartMs = dayStartMs,
                elapsedSeconds = ledger.elapsedSeconds,
                pickups = ledger.pickups,
                quickChecks = ledger.quickChecks,
                lastRefreshMs = System.currentTimeMillis(),
                firstOpenPkg = ledger.firstOpen?.pkg,
                firstOpenMs = ledger.firstOpen?.timestampMs,
                lastOpenPkg = ledger.lastOpen?.pkg,
                lastOpenMs = ledger.lastOpen?.timestampMs,
                hourlyCsv = ledger.hourlySeconds.joinToString(","),
                partsCsv = ledger.parts.joinToString("|") { "${it.seconds},${it.topPkg.orEmpty()},${it.topSeconds}" },
                bestBreakStartMs = ledger.bestBreak?.startMs,
                bestBreakSec = ledger.bestBreak?.seconds ?: 0,
                switchCount = ledger.rapidSwitches,
                doormanPkg = ledger.doorman?.pkg,
                doormanCount = ledger.doorman?.count ?: 0,
                doormanUnlocks = ledger.doorman?.unlocksMatched ?: 0,
                lastOpenDurSec = ledger.lastOpenDurSec,
                pickupsCsv = ledger.pickupMinutes.joinToString(","),
                avgPickupGapSec = ledger.pulse?.averageGapSeconds ?: 0,
                fastestRepickupSec = ledger.pulse?.fastestRepickupSeconds ?: 0,
                escalationCount = ledger.escalations,
                loyaltyPkg = ledger.loyalty?.pkg,
                loyaltyCount = ledger.loyalty?.runLength ?: 0,
                screenStreakSec = ledger.screenStreakSec,
                medianSitSec = ledger.medianSitSec,
            ),
        )
    }

    override fun observe(dayStartMs: Long): Flow<DayLedger> =
        combine(dao.buckets(dayStartMs), dao.merchants(dayStartMs), dao.summary(dayStartMs)) { b, m, s ->
            DayLedger(
                dayStartMs = dayStartMs,
                elapsedSeconds = s?.elapsedSeconds ?: 0,
                buckets = b.map { DayBucket(BucketKind.valueOf(it.kind), it.appKey.ifEmpty { null }, it.seconds) },
                merchants = m.map {
                    MerchantTally(
                        it.pkg, it.foregroundSeconds, it.sessionCount, it.longestSessionSec, it.quickCheckCount,
                        it.opensCsv.takeIf { c -> c.isNotEmpty() }?.split(",")?.mapNotNull { v -> v.toIntOrNull() } ?: emptyList(),
                    )
                },
                pickups = s?.pickups ?: 0,
                quickChecks = s?.quickChecks ?: 0,
                firstOpen = s?.firstOpenPkg?.let { pkg -> s.firstOpenMs?.let { AppMoment(pkg, it) } },
                lastOpen = s?.lastOpenPkg?.let { pkg -> s.lastOpenMs?.let { AppMoment(pkg, it) } },
                hourlySeconds = s?.hourlyCsv?.takeIf { it.isNotEmpty() }?.split(",")?.mapNotNull { it.toLongOrNull() } ?: emptyList(),
                parts = parseParts(s?.partsCsv.orEmpty()),
                bestBreak = s?.bestBreakStartMs?.let { start ->
                    PhoneBreak(start, s.bestBreakSec).takeIf { it.seconds > 0 }
                },
                rapidSwitches = s?.switchCount ?: 0,
                doorman = s?.doormanPkg?.let { Doorman(it, s.doormanCount, s.doormanUnlocks) },
                lastOpenDurSec = s?.lastOpenDurSec ?: 0,
                pickupMinutes = s?.pickupsCsv?.takeIf { it.isNotEmpty() }?.split(",")?.mapNotNull { it.toIntOrNull() } ?: emptyList(),
                pulse = s?.takeIf { it.avgPickupGapSec > 0 || it.fastestRepickupSec > 0 }
                    ?.let { PickupPulse(it.avgPickupGapSec, it.fastestRepickupSec) },
                escalations = s?.escalationCount ?: 0,
                loyalty = s?.loyaltyPkg?.let { LoyaltyStreak(it, s.loyaltyCount) },
                screenStreakSec = s?.screenStreakSec ?: 0,
                medianSitSec = s?.medianSitSec ?: 0,
            )
        }

    /** partsCsv = "sec,topPkg,topSec" per part, |-joined, in [DayPart] order (empty → no parts). */
    private fun parseParts(csv: String): List<PartTally> {
        if (csv.isEmpty()) return emptyList()
        val chunks = csv.split("|")
        // Rows written before the SMALL_HOURS split have 4 chunks (M/A/E/N) — map onto the new order.
        val parts: List<DayPart> = when (chunks.size) {
            DayPart.entries.size -> DayPart.entries
            4 -> DayPart.entries.drop(1)
            else -> return emptyList()
        }
        return chunks.mapIndexedNotNull { i, chunk ->
            val f = chunk.split(",")
            if (f.size != 3) return@mapIndexedNotNull null
            PartTally(
                part = parts[i],
                seconds = f[0].toLongOrNull() ?: 0,
                topPkg = f[1].ifEmpty { null },
                topSeconds = f[2].toLongOrNull() ?: 0,
            )
        }
    }
}
