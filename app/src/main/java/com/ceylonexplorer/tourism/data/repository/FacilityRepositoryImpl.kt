package com.ceylonexplorer.tourism.data.repository

import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.core.location.HaversineDistance
import com.ceylonexplorer.tourism.data.local.dao.FacilityDao
import com.ceylonexplorer.tourism.data.local.entities.TouristFacilityEntity
import com.ceylonexplorer.tourism.data.remote.firebase.FirestoreManager
import com.ceylonexplorer.tourism.domain.model.FacilityCategory
import com.ceylonexplorer.tourism.domain.model.TouristFacility
import com.ceylonexplorer.tourism.domain.repository.FacilityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FacilityRepositoryImpl(
    private val facilityDao: FacilityDao,
    private val firestoreManager: FirestoreManager
) : FacilityRepository {

    override fun getAllFacilities(userLat: Double?, userLon: Double?): Flow<List<TouristFacility>> {
        return facilityDao.getAllFacilities().map { entities ->
            mapAndSort(entities, userLat, userLon)
        }
    }

    override fun getFacilitiesForDestination(
        destinationId: String,
        destLat: Double,
        destLon: Double
    ): Flow<List<TouristFacility>> {
        return facilityDao.getAllFacilities().map { entities ->
            val mapped = entities.map { entity ->
                val distance = HaversineDistance.calculateDistanceKm(
                    destLat, destLon,
                    entity.latitude, entity.longitude
                )
                entity.toDomainModel(distanceKm = distance)
            }
            // Prioritize facilities directly linked to destination, or within 25km radius
            mapped.sortedWith(
                compareBy<TouristFacility> { it.destinationId != destinationId }
                    .thenBy { it.distanceKm ?: Double.MAX_VALUE }
            )
        }
    }

    override fun getFacilitiesByCategory(
        category: FacilityCategory,
        userLat: Double?,
        userLon: Double?
    ): Flow<List<TouristFacility>> {
        val flow = if (category == FacilityCategory.ALL) {
            facilityDao.getAllFacilities()
        } else {
            facilityDao.getFacilitiesByCategory(category.name)
        }
        return flow.map { entities ->
            mapAndSort(entities, userLat, userLon)
        }
    }

    override fun getEmergencyFacilities(userLat: Double?, userLon: Double?): Flow<List<TouristFacility>> {
        return facilityDao.getEmergencyFacilities().map { entities ->
            mapAndSort(entities, userLat, userLon)
        }
    }

    override suspend fun getFacilityById(id: String): TouristFacility? {
        return facilityDao.getFacilityById(id)?.toDomainModel()
    }

    override suspend fun syncFacilitiesFromRemote(): Resource<Unit> {
        return when (val result = firestoreManager.fetchRemoteFacilities()) {
            is Resource.Success -> {
                if (result.data.isNotEmpty()) {
                    val entities = result.data.map { TouristFacilityEntity.fromDomainModel(it) }
                    facilityDao.insertFacilities(entities)
                }
                Resource.Success(Unit)
            }
            is Resource.Error -> Resource.Error(result.message)
            Resource.Loading -> Resource.Loading
        }
    }

    private fun mapAndSort(
        entities: List<TouristFacilityEntity>,
        userLat: Double?,
        userLon: Double?
    ): List<TouristFacility> {
        val mapped = entities.map { entity ->
            val dist = if (userLat != null && userLon != null) {
                HaversineDistance.calculateDistanceKm(userLat, userLon, entity.latitude, entity.longitude)
            } else null
            entity.toDomainModel(distanceKm = dist)
        }
        return if (userLat != null && userLon != null) {
            mapped.sortedBy { it.distanceKm ?: Double.MAX_VALUE }
        } else {
            mapped.sortedBy { it.name }
        }
    }
}

