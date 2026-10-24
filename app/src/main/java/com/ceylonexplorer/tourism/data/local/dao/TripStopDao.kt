package com.ceylonexplorer.tourism.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ceylonexplorer.tourism.data.local.entities.TripStopEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TripStopDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTripStop(stop: TripStopEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTripStops(stops: List<TripStopEntity>): List<Long>

    @Update
    suspend fun updateTripStop(stop: TripStopEntity): Int

    @Query("DELETE FROM trip_stops WHERE id = :id")
    suspend fun deleteTripStop(id: String): Int

    @Query("DELETE FROM trip_stops WHERE tripId = :tripId")
    suspend fun deleteStopsByTripId(tripId: String): Int

    @Query("SELECT * FROM trip_stops WHERE tripId = :tripId ORDER BY visitOrder ASC")
    fun getStopsForTrip(tripId: String): Flow<List<TripStopEntity>>

    @Query("SELECT * FROM trip_stops WHERE tripId = :tripId ORDER BY visitOrder ASC")
    suspend fun getStopsForTripSync(tripId: String): List<TripStopEntity>
}
