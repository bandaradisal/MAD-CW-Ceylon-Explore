
package com.ceylonexplorer.tourism.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ceylonexplorer.tourism.data.local.entities.SyncQueueEntity

@Dao
interface SyncQueueDao {

    // Add a new synchronization operation
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyncItem(
        item: SyncQueueEntity
    ): Long

    // Update an existing synchronization operation
    @Update
    suspend fun updateSyncItem(
        item: SyncQueueEntity
    ): Int

    // Retrieve all pending operations for a user
    @Query("""
        SELECT * FROM sync_queue
        WHERE userId = :userId
        ORDER BY createdAt ASC
    """)
    suspend fun getPendingSyncItems(
        userId: String
    ): List<SyncQueueEntity>

    // NEW: Retrieve operations for a specific entity type
    @Query("""
        SELECT * FROM sync_queue
        WHERE userId = :userId
        AND entityType = :entityType
        ORDER BY createdAt ASC
    """)
    suspend fun getPendingSyncItemsByType(
        userId: String,
        entityType: String
    ): List<SyncQueueEntity>

    // NEW: Find operations for a specific entity
    @Query("""
        SELECT * FROM sync_queue
        WHERE userId = :userId
        AND entityType = :entityType
        AND entityId = :entityId
        ORDER BY createdAt ASC
    """)
    suspend fun getPendingSyncItemsForEntity(
        userId: String,
        entityType: String,
        entityId: String
    ): List<SyncQueueEntity>

    // Remove a processed queue item
    @Query("""
        DELETE FROM sync_queue
        WHERE id = :id
    """)
    suspend fun deleteSyncItem(
        id: String
    ): Int

    // NEW: Remove matching operations after reconciliation
    @Query("""
        DELETE FROM sync_queue
        WHERE userId = :userId
        AND entityType = :entityType
        AND entityId = :entityId
        AND operation = :operation
    """)
    suspend fun deletePendingOperation(
        userId: String,
        entityType: String,
        entityId: String,
        operation: String
    ): Int

    // Clear all operations for a user
    @Query("""
        DELETE FROM sync_queue
        WHERE userId = :userId
    """)
    suspend fun clearSyncQueueForUser(
        userId: String
    ): Int

    // Count pending operations
    @Query("""
        SELECT COUNT(*) FROM sync_queue
        WHERE userId = :userId
    """)
    suspend fun countPendingItems(
        userId: String
    ): Int
}
