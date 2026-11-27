
package com.ceylonexplorer.tourism.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ceylonexplorer.tourism.data.local.entities.DestinationEntity
import com.ceylonexplorer.tourism.data.local.entities.FavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    // Insert one favorite
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(
        favorite: FavoriteEntity
    ): Long

    // Insert multiple favorites
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorites(
        favorites: List<FavoriteEntity>
    ): List<Long>

    // Observe favorites belonging to the user
    @Query("""
        SELECT * FROM favorites
        WHERE userId = :userId
        ORDER BY createdAt DESC
    """)
    fun getUserFavorites(
        userId: String
    ): Flow<List<FavoriteEntity>>

    // Get favorite destinations with their details
    @Query("""
        SELECT d.* FROM destinations d
        INNER JOIN favorites f
            ON d.id = f.destinationId
        WHERE f.userId = :userId
        ORDER BY f.createdAt DESC
    """)
    fun getUserFavoriteDestinations(
        userId: String
    ): Flow<List<DestinationEntity>>

    // Delete favorite by ID
    @Query("""
        DELETE FROM favorites
        WHERE id = :id
    """)
    suspend fun deleteFavorite(
        id: String
    ): Int

    // Delete favorite by user and destination
    @Query("""
        DELETE FROM favorites
        WHERE userId = :userId
        AND destinationId = :destinationId
    """)
    suspend fun deleteFavoriteByUserAndDestination(
        userId: String,
        destinationId: String
    ): Int

    // Observe whether destination is a favorite
    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM favorites
            WHERE userId = :userId
            AND destinationId = :destinationId
            LIMIT 1
        )
    """)
    fun isFavorite(
        userId: String,
        destinationId: String
    ): Flow<Boolean>

    // Check favorite immediately
    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM favorites
            WHERE userId = :userId
            AND destinationId = :destinationId
            LIMIT 1
        )
    """)
    suspend fun isFavoriteSync(
        userId: String,
        destinationId: String
    ): Boolean

    // Count user favorites
    @Query("""
        SELECT COUNT(*) FROM favorites
        WHERE userId = :userId
    """)
    fun countUserFavorites(
        userId: String
    ): Flow<Int>

    // Find favorite by destination
    @Query("""
        SELECT * FROM favorites
        WHERE userId = :userId
        AND destinationId = :destinationId
        LIMIT 1
    """)
    suspend fun getFavorite(
        userId: String,
        destinationId: String
    ): FavoriteEntity?

    // NEW: Retrieve pending favorites for cloud upload
    @Query("""
        SELECT * FROM favorites
        WHERE userId = :userId
        AND syncStatus IN (
            'PENDING_CREATE',
            'PENDING_UPDATE'
        )
        ORDER BY updatedAt ASC
    """)
    suspend fun getPendingFavorites(
        userId: String
    ): List<FavoriteEntity>

    // NEW: Mark an uploaded version as synchronized
    // Only if it has not changed since upload started
    @Query("""
        UPDATE favorites
        SET syncStatus = 'SYNCED'
        WHERE id = :favoriteId
        AND userId = :userId
        AND updatedAt = :expectedUpdatedAt
        AND syncStatus IN (
            'PENDING_CREATE',
            'PENDING_UPDATE'
        )
    """)
    suspend fun markFavoriteSynced(
        favoriteId: String,
        userId: String,
        expectedUpdatedAt: Long
    ): Int
}
