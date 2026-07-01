package com.dryft.core.data.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.dryft.core.domain.repo.LedgerRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/** Best-effort ~15-min roll-up: just re-reconstructs today's ledger (self-healing). */
@HiltWorker
class RollupWorker @AssistedInject constructor(
    @Assisted ctx: Context,
    @Assisted params: WorkerParameters,
    private val repo: LedgerRepository,
) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result =
        try {
            repo.refreshToday()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
}
