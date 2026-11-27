package com.ceylonexplorer.tourism.domain.repository

import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.domain.model.Destination
import kotlinx.coroutines.flow.Flow

interface DestinationRepository {
    fun getAllDestinations(): Flow<List<Destination>>
    fun getAllDestinationsAdmin(): Flow<List<Destination>>
    fun getFeaturedDestinations(): Flow<List<Destination>>
    fun getDestinationById(id: String): Flow<Destination?>
    suspend fun getDestinationByIdSync(id: String): Destination?
    fun searchDestinations(query: String, category: String?): Flow<List<Destination>>
    fun getNearbyDestinations(latitude: Double, longitude: Double): Flow<List<Destination>>
    suspend fun syncDestinationsFromRemote(): Resource<Unit>
    suspend fun saveDestination(destination: Destination): Resource<Unit>
    suspend fun deleteDestination(destinationId: String): Resource<Unit>
    suspend fun setPublishedStatus(destinationId: String, isPublished: Boolean): Resource<Unit>
}
