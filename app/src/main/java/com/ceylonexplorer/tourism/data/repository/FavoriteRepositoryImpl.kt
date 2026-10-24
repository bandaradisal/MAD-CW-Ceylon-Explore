package com.ceylonexplorer.tourism.data.repository

import com.ceylonexplorer.tourism.core.common.Constants
import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.data.local.dao.FavoriteDao
import com.ceylonexplorer.tourism.data.local.dao.SyncQueueDao
import com.ceylonexplorer.tourism.data.local.entities.FavoriteEntity
import com.ceylonexplorer.tourism.data.local.entities.SyncQueueEntity
import com.ceylonexplorer.tourism.data.remote.firebase.FirestoreManager
import com.ceylonexplorer.tourism.domain.model.Destination
import com.ceylonexplorer.tourism.domain.model.Favorite
import com.ceylonexplorer.tourism.domain.repository.FavoriteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class FavoriteRepositoryImpl(
    private val favoriteDao: FavoriteDao,
    private val syncQueueDao: SyncQueueDao,
    private val firestoreManager: FirestoreManager
) : FavoriteRepository {

    override fun getUserFavoriteDestinations(userId: String): Flow<List<Destination>> {
        return favoriteDao.getUserFavoriteDestinations(userId).map { entities ->
            entities.map { it.toDomainModel(isFavorite = true) }
        }
    }

    override fun isFavorite(userId: String, destinationId: String): Flow<Boolean> {
        return favoriteDao.isFavorite(userId, destinationId)
    }

    override suspend fun isFavoriteSync(userId: String, destinationId: String): Boolean {
        return favoriteDao.isFavoriteSync(userId, destinationId)
    }

    override suspend fun toggleFavorite(userId: String, destinationId: String): Boolean {
        val currentlyFavorite = favoriteDao.isFavoriteSync(userId, destinationId)
        val now = System.currentTimeMillis()

        if (currentlyFavorite) {
            favoriteDao.deleteFavoriteByUserAndDestination(userId, destinationId)
            if (userId != Constants.GUEST_USER_ID) {
                // Queue for sync or remove directly
                firestoreManager.removeFavoriteFromCloud(userId, destinationId)
                syncQueueDao.insertSyncItem(
                    SyncQueueEntity(
                        id = UUID.randomUUID().toString(),
                        userId = userId,
                        entityType = "FAVORITE",
                        entityId = destinationId,
                        operation = "DELETE"
                    )
                )
            }
            return false
        } else {
            val favId = UUID.randomUUID().toString()
            val entity = FavoriteEntity(
                id = favId,
                userId = userId,
                destinationId = destinationId,
                createdAt = now,
                updatedAt = now,
                syncStatus = if (userId == Constants.GUEST_USER_ID) Constants.SYNC_STATUS_SYNCED else Constants.SYNC_STATUS_PENDING_CREATE
            )
            favoriteDao.insertFavorite(entity)

            if (userId != Constants.GUEST_USER_ID) {
                val syncResult = firestoreManager.syncFavoriteToCloud(userId, entity.toDomainModel())
                if (syncResult is Resource.Success) {
                    favoriteDao.insertFavorite(entity.copy(syncStatus = Constants.SYNC_STATUS_SYNCED))
                } else {
                    syncQueueDao.insertSyncItem(
                        SyncQueueEntity(
                            id = UUID.randomUUID().toString(),
                            userId = userId,
                            entityType = "FAVORITE",
                            entityId = destinationId,
                            operation = "CREATE"
                        )
                    )
                }
            }
            return true
        }
    }

    override fun countFavorites(userId: String): Flow<Int> {
        return favoriteDao.countUserFavorites(userId)
    }

    override suspend fun syncFavoritesWithCloud(userId: String): Resource<Unit> {
        if (userId == Constants.GUEST_USER_ID) return Resource.Success(Unit)

        return when (val remote = firestoreManager.fetchCloudFavorites(userId)) {
            is Resource.Success -> {
                val entities = remote.data.map {
                    FavoriteEntity(
                        id = it.id,
                        userId = it.userId,
                        destinationId = it.destinationId,
                        createdAt = it.createdAt,
                        updatedAt = it.updatedAt,
                        syncStatus = Constants.SYNC_STATUS_SYNCED
                    )
                }
                favoriteDao.insertFavorites(entities)
                Resource.Success(Unit)
            }
            is Resource.Error -> Resource.Error(remote.message)
            Resource.Loading -> Resource.Loading
        }
    }
}
