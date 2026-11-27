package com.ceylonexplorer.tourism.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ceylonexplorer.tourism.data.local.entities.TouristFacilityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FacilityDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFacilities(facilities: List<TouristFacilityEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFacility(facility: TouristFacilityEntity): Long

    @Query("SELECT * FROM tourist_facilities ORDER BY name ASC")
    fun getAllFacilities(): Flow<List<TouristFacilityEntity>>

    @Query("SELECT * FROM tourist_facilities ORDER BY name ASC")
    suspend fun getAllFacilitiesSync(): List<TouristFacilityEntity>

    @Query("SELECT * FROM tourist_facilities WHERE destinationId = :destinationId ORDER BY name ASC")
    fun getFacilitiesForDestination(destinationId: String): Flow<List<TouristFacilityEntity>>

    @Query("SELECT * FROM tourist_facilities WHERE category = :category ORDER BY name ASC")
    fun getFacilitiesByCategory(category: String): Flow<List<TouristFacilityEntity>>

    @Query("SELECT * FROM tourist_facilities WHERE isEmergencyService = 1 ORDER BY name ASC")
    fun getEmergencyFacilities(): Flow<List<TouristFacilityEntity>>

    @Query("SELECT * FROM tourist_facilities WHERE id = :id LIMIT 1")
    suspend fun getFacilityById(id: String): TouristFacilityEntity?

    @Query("SELECT COUNT(*) FROM tourist_facilities")
    suspend fun countFacilities(): Int
}

