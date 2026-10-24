package com.ceylonexplorer.tourism.data.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.ceylonexplorer.tourism.CeylonExplorerApplication
import com.ceylonexplorer.tourism.core.common.Constants
import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.domain.repository.DestinationRepository
import com.ceylonexplorer.tourism.domain.repository.FavoriteRepository
import com.ceylonexplorer.tourism.domain.repository.JournalRepository
import com.ceylonexplorer.tourism.domain.repository.TripRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class SyncManager(
    private val context: Context,
    private val destinationRepository: DestinationRepository,
    private val favoriteRepository: FavoriteRepository,
    private val tripRepository: TripRepository,
    private val journalRepository: JournalRepository
) {

    suspend fun synchronizeAll(userId: String): Resource<Unit> = withContext(Dispatchers.IO) {
        try {
            // 1. Sync remote destinations into local Room cache
            destinationRepository.syncDestinationsFromRemote()

            // 2. If authenticated user, sync personal data
            if (userId != Constants.GUEST_USER_ID) {
                favoriteRepository.syncFavoritesWithCloud(userId)
                tripRepository.syncTripsWithCloud(userId)
                journalRepository.syncJournalsWithCloud(userId)
            }

            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error("Sync failed: ${e.localizedMessage}")
        }
    }

    fun schedulePeriodicSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val periodicRequest = PeriodicWorkRequestBuilder<SyncWorker>(6, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "ceylon_explorer_periodic_sync",
            ExistingPeriodicWorkPolicy.KEEP,
            periodicRequest
        )
    }
}

class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val app = applicationContext as? CeylonExplorerApplication ?: return Result.failure()
            val syncManager = app.appContainer.syncManager
            val currentUserId = app.appContainer.authRepository.currentUser?.uid ?: Constants.GUEST_USER_ID

            val syncResult = syncManager.synchronizeAll(currentUserId)
            if (syncResult is Resource.Success) Result.success() else Result.retry()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
