package com.ceylonexplorer.tourism.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ceylonexplorer.tourism.data.local.entities.SyncQueueEntity

@Dao
interface SyncQueueDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyncItem(item: SyncQueueEntity): Long

    @Update
    suspend fun updateSyncItem(item: SyncQueueEntity): Int

    @Query("SELECT * FROM sync_queue WHERE userId = :userId ORDER BY createdAt ASC")
    suspend fun getPendingSyncItems(userId: String): List<SyncQueueEntity>

    @Query("DELETE FROM sync_queue WHERE id = :id")
    suspend fun deleteSyncItem(id: String): Int

    @Query("DELETE FROM sync_queue WHERE userId = :userId")
    suspend fun clearSyncQueueForUser(userId: String): Int

    @Query("SELECT COUNT(*) FROM sync_queue WHERE userId = :userId")
    suspend fun countPendingItems(userId: String): Int
}
