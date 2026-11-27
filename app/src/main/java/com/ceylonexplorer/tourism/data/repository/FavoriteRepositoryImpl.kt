
package com.ceylonexplorer.tourism.data.repository

import android.util.Log
import com.ceylonexplorer.tourism.CeylonExplorerApplication
import com.ceylonexplorer.tourism.core.common.Constants
import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.data.local.dao.FavoriteDao
import com.ceylonexplorer.tourism.data.local.dao.SyncQueueDao
import com.ceylonexplorer.tourism.data.local.entities.FavoriteEntity
import com.ceylonexplorer.tourism.data.local.entities.SyncQueueEntity
import com.ceylonexplorer.tourism.data.remote.firebase.FirestoreManager
import com.ceylonexplorer.tourism.domain.model.Destination
import com.ceylonexplorer.tourism.domain.repository.FavoriteRepository
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

/**
 * Offline-first repository for tourism favorites.
 *
 * Room is the local source of truth.
 * Firebase is synchronized separately using WorkManager.
 */
class FavoriteRepositoryImpl(
    private val favoriteDao: FavoriteDao,
    private val syncQueueDao: SyncQueueDao,
    private val firestoreManager: FirestoreManager
) : FavoriteRepository {

    companion object {
        private const val TAG = "FavoriteRepository"

        private const val ENTITY_FAVORITE = "FAVORITE"
        private const val OPERATION_DELETE = "DELETE"
        private const val OPERATION_CREATE = "CREATE"
        private const val OPERATION_UPDATE = "UPDATE"
    }

    /**
     * Schedule background synchronization.
     * Never wait for network access inside UI save operations.
     */
    private fun requestBackgroundSync() {
        try {
            val context =
                FirebaseApp.getInstance().applicationContext

            val application =
                context as? CeylonExplorerApplication

            if (application != null) {
                application.appContainer.syncManager
                    .scheduleImmediateSync()
            } else {
                Log.w(TAG, "Unable to access SyncManager")
            }

        } catch (e: Exception) {
            Log.e(TAG, "Unable to schedule favorite sync", e)
        }
    }

    /**
     * Get favorite destinations from local Room.
     */
    override fun getUserFavoriteDestinations(
        userId: String
    ): Flow<List<Destination>> {
        return favoriteDao
            .getUserFavoriteDestinations(userId)
            .map { entities ->
                entities.map {
                    it.toDomainModel(isFavorite = true)
                }
            }
    }

    /**
     * Observe whether a destination is favorited.
     */
    override fun isFavorite(
        userId: String,
        destinationId: String
    ): Flow<Boolean> {
        return favoriteDao.isFavorite(
            userId,
            destinationId
        )
    }

    /**
     * Check favorite status immediately.
     */
    override suspend fun isFavoriteSync(
        userId: String,
        destinationId: String
    ): Boolean {
        return favoriteDao.isFavoriteSync(
            userId,
            destinationId
        )
    }

    /**
     * Toggle favorite locally.
     *
     * No Firebase network call is awaited.
     */
    override suspend fun toggleFavorite(
        userId: String,
        destinationId: String
    ): Boolean {

        val existing = favoriteDao.getFavorite(
            userId,
            destinationId
        )

        val isGuest =
            userId == Constants.GUEST_USER_ID

        if (existing != null) {

            // Record cloud deletion intent for signed-in users.
            if (!isGuest) {

                // Avoid duplicating an existing DELETE operation.
                val alreadyQueued =
                    syncQueueDao.getPendingSyncItems(userId)
                        .any {
                            it.entityType == ENTITY_FAVORITE &&
                                    it.entityId == destinationId &&
                                    it.operation == OPERATION_DELETE
                        }

                if (!alreadyQueued) {
                    syncQueueDao.insertSyncItem(
                        SyncQueueEntity(
                            id = UUID.randomUUID().toString(),
                            userId = userId,
                            entityType = ENTITY_FAVORITE,
                            entityId = destinationId,
                            operation = OPERATION_DELETE
                        )
                    )
                }
            }

            // Remove from local favorites immediately.
            favoriteDao.deleteFavoriteByUserAndDestination(
                userId,
                destinationId
            )

            if (!isGuest) {
                requestBackgroundSync()
            }

            Log.d(TAG, "Favorite removed locally: $destinationId")

            return false
        }

        // Add favorite locally.
        val now = System.currentTimeMillis()

        val favorite = FavoriteEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            destinationId = destinationId,
            createdAt = now,
            updatedAt = now,
            syncStatus = if (isGuest) {
                Constants.SYNC_STATUS_SYNCED
            } else {
                Constants.SYNC_STATUS_PENDING_CREATE
            }
        )

        favoriteDao.insertFavorite(favorite)

        if (!isGuest) {

            // User re-added the destination.
            // Cancel older pending DELETE operations.
            syncQueueDao.deletePendingOperation(
                userId = userId,
                entityType = ENTITY_FAVORITE,
                entityId = destinationId,
                operation = OPERATION_DELETE
            )

            // PENDING_CREATE is the durable upload marker.
            requestBackgroundSync()
        }

        Log.d(TAG, "Favorite added locally: $destinationId")

        return true
    }

    /**
     * Count favorites from Room.
     */
    override fun countFavorites(
        userId: String
    ): Flow<Int> {
        return favoriteDao.countUserFavorites(userId)
    }

    /**
     * Synchronize favorites with Firebase.
     *
     * Order:
     * 1. Process queued deletions.
     * 2. Upload pending favorites.
     * 3. Clean obsolete queue entries.
     * 4. Download cloud favorites.
     *
     * Local pending records are not overwritten.
     */
    override suspend fun syncFavoritesWithCloud(
        userId: String
    ): Resource<Unit> {

        if (userId == Constants.GUEST_USER_ID) {
            return Resource.Success(Unit)
        }

        return try {

            Log.d(TAG, "Favorite synchronization started")

            // ====================================
            // STEP 1: PROCESS PENDING DELETIONS
            // ====================================

            val pendingDeletes =
                syncQueueDao.getPendingSyncItems(userId)
                    .filter {
                        it.entityType == ENTITY_FAVORITE &&
                                it.operation == OPERATION_DELETE
                    }

            for (item in pendingDeletes) {

                val currentFavorite =
                    favoriteDao.getFavorite(
                        userId,
                        item.entityId
                    )

                if (currentFavorite != null) {

                    // Favorite was re-added.
                    // Ensure cloud contains the current favorite
                    // before removing the stale DELETE operation.
                    when (
                        val result =
                            firestoreManager.syncFavoriteToCloud(
                                userId,
                                currentFavorite.toDomainModel()
                            )
                    ) {

                        is Resource.Success -> {

                            favoriteDao.markFavoriteSynced(
                                favoriteId = currentFavorite.id,
                                userId = userId,
                                expectedUpdatedAt =
                                    currentFavorite.updatedAt
                            )

                            syncQueueDao.deleteSyncItem(item.id)
                        }

                        is Resource.Error -> {
                            return Resource.Error(result.message)
                        }

                        Resource.Loading -> {
                            return Resource.Error(
                                "Favorite restoration incomplete"
                            )
                        }
                    }

                    continue
                }

                // Favorite is absent locally.
                // Delete the corresponding cloud document.
                when (
                    val result =
                        firestoreManager.removeFavoriteFromCloud(
                            userId,
                            item.entityId
                        )
                ) {

                    is Resource.Success -> {

                        syncQueueDao.deleteSyncItem(item.id)

                        Log.d(
                            TAG,
                            "Cloud favorite deleted: ${item.entityId}"
                        )
                    }

                    is Resource.Error -> {
                        return Resource.Error(result.message)
                    }

                    Resource.Loading -> {
                        return Resource.Error(
                            "Favorite cloud deletion incomplete"
                        )
                    }
                }
            }

            // ====================================
            // STEP 2: UPLOAD PENDING FAVORITES
            // ====================================

            val pendingFavorites =
                favoriteDao.getPendingFavorites(userId)

            for (favorite in pendingFavorites) {

                val latest = favoriteDao.getFavorite(
                    userId,
                    favorite.destinationId
                )

                // Skip records deleted or replaced during sync.
                if (
                    latest == null ||
                    latest.id != favorite.id ||
                    latest.updatedAt != favorite.updatedAt
                ) {
                    continue
                }

                when (
                    val result =
                        firestoreManager.syncFavoriteToCloud(
                            userId,
                            favorite.toDomainModel()
                        )
                ) {

                    is Resource.Success -> {

                        val updatedRows =
                            favoriteDao.markFavoriteSynced(
                                favoriteId = favorite.id,
                                userId = userId,
                                expectedUpdatedAt =
                                    favorite.updatedAt
                            )

                        Log.d(
                            TAG,
                            "Favorite upload confirmed: " +
                                    favorite.destinationId +
                                    ", updated rows: $updatedRows"
                        )
                    }

                    is Resource.Error -> {

                        Log.e(
                            TAG,
                            "Favorite upload failed: " +
                                    result.message
                        )

                        return Resource.Error(result.message)
                    }

                    Resource.Loading -> {
                        return Resource.Error(
                            "Favorite upload incomplete"
                        )
                    }
                }
            }

            // ====================================
            // STEP 3: CLEAN OLD CREATE/UPDATE QUEUE
            // ====================================

            val pendingOperations =
                syncQueueDao.getPendingSyncItems(userId)
                    .filter {
                        it.entityType == ENTITY_FAVORITE &&
                                (
                                        it.operation == OPERATION_CREATE ||
                                                it.operation == OPERATION_UPDATE
                                        )
                    }

            for (item in pendingOperations) {

                val localFavorite =
                    favoriteDao.getFavorite(
                        userId,
                        item.entityId
                    )

                if (
                    localFavorite == null ||
                    localFavorite.syncStatus ==
                    Constants.SYNC_STATUS_SYNCED
                ) {

                    syncQueueDao.deleteSyncItem(item.id)
                }
            }

            // ====================================
            // STEP 4: DOWNLOAD CLOUD FAVORITES
            // ====================================

            when (
                val remoteResult =
                    firestoreManager.fetchCloudFavorites(userId)
            ) {

                is Resource.Success -> {

                    for (cloudFavorite in remoteResult.data) {

                        // Never import another user's private data.
                        if (cloudFavorite.userId != userId) {
                            continue
                        }

                        // Avoid restoring a favorite that has
                        // a newer pending local deletion.
                        val pendingDelete =
                            syncQueueDao.getPendingSyncItemsForEntity(
                                userId = userId,
                                entityType = ENTITY_FAVORITE,
                                entityId =
                                    cloudFavorite.destinationId
                            ).any {
                                it.operation == OPERATION_DELETE
                            }

                        if (pendingDelete) {
                            continue
                        }

                        val existing =
                            favoriteDao.getFavorite(
                                userId,
                                cloudFavorite.destinationId
                            )

                        // Local unsynchronized state has priority.
                        if (
                            existing != null &&
                            existing.syncStatus !=
                            Constants.SYNC_STATUS_SYNCED
                        ) {
                            continue
                        }

                        // Import when missing or cloud is newer.
                        if (
                            existing == null ||
                            cloudFavorite.updatedAt >
                            existing.updatedAt
                        ) {

                            favoriteDao.insertFavorite(
                                FavoriteEntity(
                                    id = existing?.id
                                        ?: cloudFavorite.id,
                                    userId = userId,
                                    destinationId =
                                        cloudFavorite.destinationId,
                                    createdAt =
                                        existing?.createdAt
                                            ?: cloudFavorite.createdAt,
                                    updatedAt =
                                        cloudFavorite.updatedAt,
                                    syncStatus =
                                        Constants.SYNC_STATUS_SYNCED
                                )
                            )
                        }
                    }

                    Log.d(
                        TAG,
                        "Favorite synchronization completed"
                    )

                    Resource.Success(Unit)
                }

                is Resource.Error -> {
                    Resource.Error(remoteResult.message)
                }

                Resource.Loading -> {
                    Resource.Error(
                        "Favorite cloud download incomplete"
                    )
                }
            }

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {

            Log.e(TAG, "Favorite synchronization failed", e)

            Resource.Error(
                "Favorite synchronization failed: " +
                        (e.localizedMessage ?: "Unknown error")
            )
        }
    }
}
