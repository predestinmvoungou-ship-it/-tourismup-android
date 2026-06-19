package com.tourismup.rca.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.tourismup.rca.data.repository.TourismUpRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val repository: TourismUpRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                // Sync data from server
                repository.refreshArtisans()
                repository.refreshCircuits()

                // Sync pending local changes to server
                val syncResult = repository.syncPendingData()

                when (syncResult) {
                    is com.tourismup.rca.data.repository.SyncResult.Success -> {
                        Result.success()
                    }
                    is com.tourismup.rca.data.repository.SyncResult.Partial -> {
                        Result.retry()
                    }
                    com.tourismup.rca.data.repository.SyncResult.NoConnection -> {
                        Result.retry()
                    }
                }
            } catch (e: Exception) {
                Result.retry()
            }
        }
    }
}
