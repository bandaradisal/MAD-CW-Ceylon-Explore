package com.ceylonexplorer.tourism.domain.repository

import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.domain.model.Destination
import kotlinx.coroutines.flow.Flow

interface FavoriteRepository {
    fun getUserFavoriteDestinations(userId: String): Flow<List<Destination>>
    fun isFavorite(userId: String, destinationId: String): Flow<Boolean>
    suspend fun isFavoriteSync(userId: String, destinationId: String): Boolean
    suspend fun toggleFavorite(userId: String, destinationId: String): Boolean
    fun countFavorites(userId: String): Flow<Int>
    suspend fun syncFavoritesWithCloud(userId: String): Resource<Unit>
}
