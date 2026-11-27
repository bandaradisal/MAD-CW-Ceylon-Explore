package com.ceylonexplorer.tourism.data.sync

import android.content.Context
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.ceylonexplorer.tourism.CeylonExplorerApplication
import com.ceylonexplorer.tourism.core.common.Constants
import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.domain.repository.BudgetRepository
import com.ceylonexplorer.tourism.domain.repository.DestinationRepository
import com.ceylonexplorer.tourism.domain.repository.FacilityRepository
import com.ceylonexplorer.tourism.domain.repository.FavoriteRepository
import com.ceylonexplorer.tourism.domain.repository.JournalRepository
import com.ceylonexplorer.tourism.domain.repository.TripRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

/**
 * Coordinates local Room and Firebase synchronization.
 *
 * Supports:
 * 1. Immediate one-time synchronization.
 * 2. Periodic background synchronization.
 * 3. Network connectivity constraints.
 * 4. Retry handling through WorkManager.
 *
 * Repository implementations remain responsible for
 * updating Room syncStatus after successful cloud writes.
 */
class SyncManager(
    private val context: Context,
    private val destinationRepository: DestinationRepository,
    private val favoriteRepository: FavoriteRepository,
    private val tripRepository: TripRepository,
    private val journalRepository: JournalRepository,
    private val budgetRepository: BudgetRepository? = null,
    private val facilityRepository: FacilityRepository? = null
) {

    companion object {
        private const val TAG = "CeylonExplorerSync"

        private const val IMMEDIATE_SYNC_NAME =
            "ceylon_explorer_immediate_sync"

        private const val PERIODIC_SYNC_NAME =
            "ceylon_explorer_periodic_sync"
    }

    private val syncMutex = Mutex()

    /**
     * Synchronizes application data.
     *
     * Private records are synchronized only for
     * authenticated Firebase users.
     */
    suspend fun synchronizeAll(
        userId: String
    ): Resource<Unit> = withContext(Dispatchers.IO) {

        syncMutex.withLock {

            try {
                Log.d(TAG, "Synchronization started")

                var hasError = false
                var errorMessage: String? = null

                // Synchronize authenticated user data.
                if (userId != Constants.GUEST_USER_ID) {

                    // Trips first, including pending updates.
                    val tripResult = tripRepository.syncTripsWithCloud(userId)
                    if (tripResult is Resource.Error) {
                        Log.e(TAG, "Trip synchronization error: ${tripResult.message}")
                        hasError = true
                        errorMessage = tripResult.message
                    }

                    // Synchronize trip budgets and expenses for user trips
                    if (budgetRepository != null) {
                        try {
                            val userTrips = tripRepository.getUserTrips(userId).first()
                            for (trip in userTrips) {
                                budgetRepository.syncBudgetWithCloud(userId, trip.id)
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "Trip budget synchronization error: ${e.message}")
                        }
                    }

                    // Favorites.
                    val favResult = favoriteRepository.syncFavoritesWithCloud(
                        userId
                    )
                    if (favResult is Resource.Error) {
                        Log.e(TAG, "Favorite synchronization error: ${favResult.message}")
                        hasError = true
                        if (errorMessage == null) errorMessage = favResult.message
                    }

                    // Travel journals.
                    val journalResult = journalRepository.syncJournalsWithCloud(
                        userId
                    )
                    if (journalResult is Resource.Error) {
                        Log.e(TAG, "Journal synchronization error: ${journalResult.message}")
                        hasError = true
                        if (errorMessage == null) errorMessage = journalResult.message
                    }

                } else {
                    Log.d(
                        TAG,
                        "Guest mode: private cloud sync skipped"
                    )
                }

                // Refresh public destinations.
                val destResult = destinationRepository.syncDestinationsFromRemote()
                if (destResult is Resource.Error) {
                    Log.e(TAG, "Destination synchronization error: ${destResult.message}")
                    hasError = true
                    if (errorMessage == null) errorMessage = destResult.message
                }

                // Refresh tourist facilities.
                if (facilityRepository != null) {
                    val facilityResult = facilityRepository.syncFacilitiesFromRemote()
                    if (facilityResult is Resource.Error) {
                        Log.w(TAG, "Facility synchronization error: ${facilityResult.message}")
                    }
                }

                if (hasError) {
                    Resource.Error(errorMessage ?: "Synchronization failed for some data")
                } else {
                    Log.d(
                        TAG,
                        "Synchronization operations completed"
                    )
                    Resource.Success(Unit)
                }

            } catch (e: CancellationException) {
                // Preserve coroutine cancellation.
                throw e

            } catch (e: Exception) {

                Log.e(
                    TAG,
                    "Synchronization failed",
                    e
                )

                Resource.Error(
                    "Sync failed: ${e.localizedMessage ?: "Unknown error"}"
                )
            }
        }
    }

    /**
     * Schedule immediate synchronization.
     *
     * If offline, WorkManager waits until the
     * required network connection is available.
     */
    fun scheduleImmediateSync() {

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(
                NetworkType.CONNECTED
            )
            .build()

        val syncRequest =
            OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    30,
                    TimeUnit.SECONDS
                )
                .addTag("immediate_cloud_sync")
                .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                IMMEDIATE_SYNC_NAME,
                ExistingWorkPolicy.REPLACE,
                syncRequest
            )

        Log.d(
            TAG,
            "Immediate synchronization requested"
        )
    }

    /**
     * Keep periodic synchronization as a fallback.
     *
     * Runs approximately every six hours,
     * subject to Android scheduling conditions.
     */
    fun schedulePeriodicSync() {

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(
                NetworkType.CONNECTED
            )
            .build()

        val periodicRequest =
            PeriodicWorkRequestBuilder<SyncWorker>(
                6,
                TimeUnit.HOURS
            )
                .setConstraints(constraints)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    30,
                    TimeUnit.SECONDS
                )
                .addTag("periodic_cloud_sync")
                .build()

        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                PERIODIC_SYNC_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                periodicRequest
            )

        Log.d(
            TAG,
            "Periodic synchronization scheduled"
        )
    }
}

/**
 * WorkManager worker.
 *
 * Gets the current Firebase user and executes
 * synchronization through the existing AppContainer.
 */
class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(
    appContext,
    workerParams
) {

    companion object {
        private const val TAG = "CeylonExplorerSyncWorker"
    }

    override suspend fun doWork(): Result {

        return try {

            Log.d(
                TAG,
                "Worker started. Attempt: $runAttemptCount"
            )

            val app =
                applicationContext as?
                        CeylonExplorerApplication
                    ?: return Result.failure()

            val syncManager =
                app.appContainer.syncManager

            val currentUserId =
                app.appContainer.authRepository
                    .currentUser?.uid
                    ?: Constants.GUEST_USER_ID

            val syncResult =
                syncManager.synchronizeAll(currentUserId)

            when (syncResult) {

                is Resource.Success -> {
                    Log.d(
                        TAG,
                        "Worker completed successfully"
                    )
                    Result.success()
                }

                else -> {
                    val errorMsg = (syncResult as? Resource.Error)?.message ?: "Unknown sync error"
                    Log.w(
                        TAG,
                        "Synchronization incomplete: $errorMsg. Attempt: $runAttemptCount"
                    )
                    val isPermanent = errorMsg.contains("permission-denied", ignoreCase = true) ||
                            errorMsg.contains("unauthenticated", ignoreCase = true)
                    if (isPermanent || runAttemptCount >= 3) {
                        Log.e(TAG, "SyncWorker failing work due to permanent error or max retries reached ($runAttemptCount).")
                        Result.failure()
                    } else {
                        Result.retry()
                    }
                }
            }

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {

            Log.e(
                TAG,
                "Worker failed",
                e
            )

            if (runAttemptCount >= 3) {
                Result.failure()
            } else {
                Result.retry()
            }
        }
    }
}
