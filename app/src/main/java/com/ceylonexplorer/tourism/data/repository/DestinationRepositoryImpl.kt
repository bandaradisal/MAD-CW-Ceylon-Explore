package com.ceylonexplorer.tourism.data.repository

import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.core.location.HaversineDistance
import com.ceylonexplorer.tourism.data.local.dao.DestinationDao
import com.ceylonexplorer.tourism.data.local.dao.FavoriteDao
import com.ceylonexplorer.tourism.data.local.entities.DestinationEntity
import com.ceylonexplorer.tourism.data.remote.firebase.FirestoreManager
import com.ceylonexplorer.tourism.domain.model.Destination
import com.ceylonexplorer.tourism.domain.repository.DestinationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DestinationRepositoryImpl(
    private val destinationDao: DestinationDao,
    private val favoriteDao: FavoriteDao,
    private val firestoreManager: FirestoreManager
) : DestinationRepository {

    override fun getAllDestinations(): Flow<List<Destination>> {
        return destinationDao.getPublishedDestinations().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun getAllDestinationsAdmin(): Flow<List<Destination>> {
        return destinationDao.getAllDestinations().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun getFeaturedDestinations(): Flow<List<Destination>> {
        return destinationDao.getFeaturedDestinations().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun getDestinationById(id: String): Flow<Destination?> {
        return destinationDao.getDestinationById(id).map { entity ->
            entity?.toDomainModel()
        }
    }

    override suspend fun getDestinationByIdSync(id: String): Destination? {
        return destinationDao.getDestinationByIdSync(id)?.toDomainModel()
    }

    override fun searchDestinations(query: String, category: String?): Flow<List<Destination>> {
        val cat = if (category.isNullOrBlank() || category == "All") null else category
        return destinationDao.searchDestinations(query, cat).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun getNearbyDestinations(latitude: Double, longitude: Double): Flow<List<Destination>> {
        return destinationDao.getPublishedDestinations().map { entities ->
            entities.map { entity ->
                val distance = HaversineDistance.calculateDistanceKm(
                    latitude, longitude,
                    entity.latitude, entity.longitude
                )
                entity.toDomainModel(distanceKm = distance)
            }.sortedBy { it.distanceKm ?: Double.MAX_VALUE }
        }
    }

    override suspend fun syncDestinationsFromRemote(): Resource<Unit> {
        return when (val result = firestoreManager.fetchRemoteDestinations()) {
            is Resource.Success -> {
                if (result.data.isNotEmpty()) {
                    val entities = result.data.map { DestinationEntity.fromDomainModel(it) }
                    destinationDao.insertDestinations(entities)
                }
                Resource.Success(Unit)
            }
            is Resource.Error -> Resource.Error(result.message)
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun saveDestination(destination: Destination): Resource<Unit> {
        val entity = DestinationEntity.fromDomainModel(destination)
        destinationDao.insertDestination(entity)
        return firestoreManager.saveDestination(destination)
    }

    override suspend fun deleteDestination(destinationId: String): Resource<Unit> {
        destinationDao.deleteDestinationById(destinationId)
        return firestoreManager.deleteDestination(destinationId)
    }

    override suspend fun setPublishedStatus(destinationId: String, isPublished: Boolean): Resource<Unit> {
        destinationDao.updatePublishedStatus(destinationId, isPublished)
        val entity = destinationDao.getDestinationByIdSync(destinationId)
        return if (entity != null) {
            firestoreManager.saveDestination(entity.toDomainModel())
        } else {
            Resource.Success(Unit)
        }
    }
}
