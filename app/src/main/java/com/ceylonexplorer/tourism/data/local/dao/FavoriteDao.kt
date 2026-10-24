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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorites(favorites: List<FavoriteEntity>): List<Long>

    @Query("SELECT * FROM favorites WHERE userId = :userId ORDER BY createdAt DESC")
    fun getUserFavorites(userId: String): Flow<List<FavoriteEntity>>

    @Query("""
        SELECT d.* FROM destinations d
        INNER JOIN favorites f ON d.id = f.destinationId
        WHERE f.userId = :userId
        ORDER BY f.createdAt DESC
    """)
    fun getUserFavoriteDestinations(userId: String): Flow<List<DestinationEntity>>

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun deleteFavorite(id: String): Int

    @Query("DELETE FROM favorites WHERE userId = :userId AND destinationId = :destinationId")
    suspend fun deleteFavoriteByUserAndDestination(userId: String, destinationId: String): Int

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND destinationId = :destinationId LIMIT 1)")
    fun isFavorite(userId: String, destinationId: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND destinationId = :destinationId LIMIT 1)")
    suspend fun isFavoriteSync(userId: String, destinationId: String): Boolean

    @Query("SELECT COUNT(*) FROM favorites WHERE userId = :userId")
    fun countUserFavorites(userId: String): Flow<Int>

    @Query("SELECT * FROM favorites WHERE userId = :userId AND destinationId = :destinationId LIMIT 1")
    suspend fun getFavorite(userId: String, destinationId: String): FavoriteEntity?
}
