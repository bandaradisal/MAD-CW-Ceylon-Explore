package com.ceylonexplorer.tourism.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.ceylonexplorer.tourism.data.local.entities.TripEntity
import com.ceylonexplorer.tourism.data.local.entities.TripWithStops
import kotlinx.coroutines.flow.Flow

@Dao
interface TripDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: TripEntity): Long

    @Update
    suspend fun updateTrip(trip: TripEntity): Int

    @Query("UPDATE trips SET deleted = 1, syncStatus = 'PENDING_DELETE', updatedAt = :timestamp WHERE id = :id")
    suspend fun softDeleteTrip(id: String, timestamp: Long = System.currentTimeMillis()): Int

    @Query("DELETE FROM trips WHERE id = :id")
    suspend fun hardDeleteTrip(id: String): Int

    @Query("SELECT * FROM trips WHERE userId = :userId AND deleted = 0 ORDER BY startDate ASC")
    fun getUserTrips(userId: String): Flow<List<TripEntity>>

    @Transaction
    @Query("SELECT * FROM trips WHERE id = :tripId AND deleted = 0 LIMIT 1")
    fun getTripWithStops(tripId: String): Flow<TripWithStops?>

    @Transaction
    @Query("SELECT * FROM trips WHERE id = :tripId AND deleted = 0 LIMIT 1")
    suspend fun getTripWithStopsSync(tripId: String): TripWithStops?

    @Transaction
    @Query("SELECT * FROM trips WHERE userId = :userId AND deleted = 0 ORDER BY startDate ASC")
    fun getUserTripsWithStops(userId: String): Flow<List<TripWithStops>>

    @Query("SELECT COUNT(*) FROM trips WHERE userId = :userId AND deleted = 0")
    fun countUserTrips(userId: String): Flow<Int>

    @Query("SELECT * FROM trips WHERE id = :id LIMIT 1")
    suspend fun getTripById(id: String): TripEntity?
}
