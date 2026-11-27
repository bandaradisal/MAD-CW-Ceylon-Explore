package com.ceylonexplorer.tourism.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ceylonexplorer.tourism.data.local.entities.DestinationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DestinationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDestination(destination: DestinationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDestinations(destinations: List<DestinationEntity>): List<Long>

    @Query("SELECT * FROM destinations ORDER BY name ASC")
    fun getAllDestinations(): Flow<List<DestinationEntity>>

    @Query("SELECT * FROM destinations WHERE isPublished = 1 ORDER BY name ASC")
    fun getPublishedDestinations(): Flow<List<DestinationEntity>>

    @Query("SELECT * FROM destinations WHERE id = :id LIMIT 1")
    fun getDestinationById(id: String): Flow<DestinationEntity?>

    @Query("SELECT * FROM destinations WHERE id = :id LIMIT 1")
    suspend fun getDestinationByIdSync(id: String): DestinationEntity?

    @Query("""
        SELECT * FROM destinations 
        WHERE (:category IS NULL OR :category = 'All' OR category = :category)
        AND (name LIKE '%' || :query || '%' OR district LIKE '%' || :query || '%' OR province LIKE '%' || :query || '%')
        ORDER BY name ASC
    """)
    fun searchDestinations(query: String, category: String?): Flow<List<DestinationEntity>>

    @Query("SELECT * FROM destinations WHERE featured = 1 AND isPublished = 1 ORDER BY name ASC")
    fun getFeaturedDestinations(): Flow<List<DestinationEntity>>

    @Query("SELECT * FROM destinations WHERE category = :category AND isPublished = 1 ORDER BY name ASC")
    fun getDestinationsByCategory(category: String): Flow<List<DestinationEntity>>

    @Query("SELECT COUNT(*) FROM destinations")
    suspend fun countDestinations(): Int

    @Query("DELETE FROM destinations WHERE id = :id")
    suspend fun deleteDestinationById(id: String): Int

    @Query("UPDATE destinations SET isPublished = :isPublished, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updatePublishedStatus(id: String, isPublished: Boolean, updatedAt: Long = System.currentTimeMillis()): Int
}
