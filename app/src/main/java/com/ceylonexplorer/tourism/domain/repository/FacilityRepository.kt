package com.ceylonexplorer.tourism.domain.repository

import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.domain.model.FacilityCategory
import com.ceylonexplorer.tourism.domain.model.TouristFacility
import kotlinx.coroutines.flow.Flow

interface FacilityRepository {
    fun getAllFacilities(userLat: Double? = null, userLon: Double? = null): Flow<List<TouristFacility>>
    fun getFacilitiesForDestination(destinationId: String, destLat: Double, destLon: Double): Flow<List<TouristFacility>>
    fun getFacilitiesByCategory(category: FacilityCategory, userLat: Double? = null, userLon: Double? = null): Flow<List<TouristFacility>>
    fun getEmergencyFacilities(userLat: Double? = null, userLon: Double? = null): Flow<List<TouristFacility>>
    suspend fun getFacilityById(id: String): TouristFacility?
    suspend fun syncFacilitiesFromRemote(): Resource<Unit>
}

