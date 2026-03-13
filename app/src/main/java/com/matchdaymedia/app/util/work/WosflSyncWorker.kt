package com.matchdaymedia.app.util.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.matchdaymedia.app.domain.repository.WosflRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class WosflSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val repository: WosflRepository,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        return runCatching {
            repository.syncAll()
        }.fold(
            onSuccess = { Result.success() },
            onFailure = { Result.retry() },
        )
    }
}

