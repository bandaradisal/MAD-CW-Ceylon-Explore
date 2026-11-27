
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

/**
 * Room DAO for Ceylon Explorer trip management.
 *
 * Supports:
 * - Creating trips
 * - Updating trips
 * - Soft and permanent deletion
 * - Retrieving trips with itinerary stops
 * - Counting trips
 * - Finding unsynchronized trips
 * - Finding pending deletions
 * - Safely updating synchronization status
 */
@Dao
interface TripDao {

    // ========================================
    // 1. CREATE TRIP
    // ========================================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(
        trip: TripEntity
    ): Long

    // ========================================
    // 2. UPDATE TRIP
    // ========================================

    @Update
    suspend fun updateTrip(
        trip: TripEntity
    ): Int

    // ========================================
    // 3. SOFT DELETE TRIP
    // ========================================

    /**
     * Marks a trip as deleted locally.
     *
     * The cloud deletion will be performed
     * later when network access is available.
     */
    @Query(
        """
        UPDATE trips
        SET deleted = 1,
            syncStatus = 'PENDING_DELETE',
            updatedAt = :timestamp
        WHERE id = :id
        """
    )
    suspend fun softDeleteTrip(
        id: String,
        timestamp: Long = System.currentTimeMillis()
    ): Int

    // ========================================
    // 4. PERMANENT DELETE
    // ========================================

    /**
     * Permanently removes a trip.
     *
     * For authenticated users, call this
     * only after successful cloud deletion.
     */
    @Query(
        """
        DELETE FROM trips
        WHERE id = :id
        """
    )
    suspend fun hardDeleteTrip(
        id: String
    ): Int

    // ========================================
    // 5. GET USER TRIPS
    // ========================================

    @Query(
        """
        SELECT *
        FROM trips
        WHERE userId = :userId
          AND deleted = 0
        ORDER BY startDate ASC
        """
    )
    fun getUserTrips(
        userId: String
    ): Flow<List<TripEntity>>

    // ========================================
    // 6. GET TRIP WITH STOPS
    // ========================================

    @Transaction
    @Query(
        """
        SELECT *
        FROM trips
        WHERE id = :tripId
          AND deleted = 0
        LIMIT 1
        """
    )
    fun getTripWithStops(
        tripId: String
    ): Flow<TripWithStops?>

    // ========================================
    // 7. GET TRIP WITH STOPS (SUSPEND)
    // ========================================

    @Transaction
    @Query(
        """
        SELECT *
        FROM trips
        WHERE id = :tripId
          AND deleted = 0
        LIMIT 1
        """
    )
    suspend fun getTripWithStopsSync(
        tripId: String
    ): TripWithStops?

    // ========================================
    // 8. GET ALL USER TRIPS WITH STOPS
    // ========================================

    @Transaction
    @Query(
        """
        SELECT *
        FROM trips
        WHERE userId = :userId
          AND deleted = 0
        ORDER BY startDate ASC
        """
    )
    fun getUserTripsWithStops(
        userId: String
    ): Flow<List<TripWithStops>>

    // ========================================
    // 9. COUNT USER TRIPS
    // ========================================

    @Query(
        """
        SELECT COUNT(*)
        FROM trips
        WHERE userId = :userId
          AND deleted = 0
        """
    )
    fun countUserTrips(
        userId: String
    ): Flow<Int>

    // ========================================
    // 10. FIND TRIP BY ID
    // ========================================

    @Query(
        """
        SELECT *
        FROM trips
        WHERE id = :id
        LIMIT 1
        """
    )
    suspend fun getTripById(
        id: String
    ): TripEntity?

    // ========================================
    // 11. GET TRIP ENTITY BY ID
    // ========================================

    /**
     * Used by TripRepositoryImpl when
     * updating or synchronizing a trip.
     *
     * Includes soft-deleted records.
     */
    @Query(
        """
        SELECT *
        FROM trips
        WHERE id = :tripId
        LIMIT 1
        """
    )
    suspend fun getTripEntityById(
        tripId: String
    ): TripEntity?

    // ========================================
    // 12. GET PENDING CREATE/UPDATE TRIPS
    // ========================================

    /**
     * Finds local trips that need uploading.
     *
     * PENDING_CREATE:
     * Trip created locally but not yet uploaded.
     *
     * PENDING_UPDATE:
     * Existing trip modified locally.
     */
    @Query(
        """
        SELECT *
        FROM trips
        WHERE userId = :userId
          AND deleted = 0
          AND syncStatus IN (
              'PENDING_CREATE',
              'PENDING_UPDATE'
          )
        ORDER BY updatedAt ASC
        """
    )
    suspend fun getPendingTripEntities(
        userId: String
    ): List<TripEntity>

    // ========================================
    // 13. GET PENDING DELETED TRIPS
    // ========================================

    /**
     * Finds trips deleted locally but
     * not yet deleted from Firestore.
     */
    @Query(
        """
        SELECT *
        FROM trips
        WHERE userId = :userId
          AND deleted = 1
          AND syncStatus = 'PENDING_DELETE'
        ORDER BY updatedAt ASC
        """
    )
    suspend fun getPendingDeletedTripEntities(
        userId: String
    ): List<TripEntity>

    // ========================================
    // 14. MARK TRIP AS SYNCHRONIZED
    // ========================================

    /**
     * Marks a trip as SYNCED only if its
     * update timestamp remains unchanged.
     *
     * This helps prevent an upload of an
     * older version from marking a newer
     * local edit as synchronized.
     *
     * Returns the number of affected rows.
     */
    @Query(
        """
        UPDATE trips
        SET syncStatus = 'SYNCED'
        WHERE id = :tripId
          AND updatedAt = :expectedUpdatedAt
          AND deleted = 0
          AND syncStatus IN (
              'PENDING_CREATE',
              'PENDING_UPDATE'
          )
        """
    )
    suspend fun markTripSyncedIfUnchanged(
        tripId: String,
        expectedUpdatedAt: Long
    ): Int

}
