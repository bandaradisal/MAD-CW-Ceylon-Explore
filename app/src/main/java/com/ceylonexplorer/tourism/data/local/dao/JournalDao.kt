package com.ceylonexplorer.tourism.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ceylonexplorer.tourism.data.local.entities.JournalEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface JournalDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournalEntry(entry: JournalEntryEntity): Long

    @Update
    suspend fun updateJournalEntry(entry: JournalEntryEntity): Int

    @Query("UPDATE journal_entries SET deleted = 1, syncStatus = 'PENDING_DELETE', updatedAt = :timestamp WHERE id = :id")
    suspend fun softDeleteJournalEntry(id: String, timestamp: Long = System.currentTimeMillis()): Int

    @Query("DELETE FROM journal_entries WHERE id = :id")
    suspend fun hardDeleteJournalEntry(id: String): Int

    @Query("SELECT * FROM journal_entries WHERE userId = :userId AND deleted = 0 ORDER BY visitDate DESC")
    fun getUserJournalEntries(userId: String): Flow<List<JournalEntryEntity>>

    @Query("SELECT * FROM journal_entries WHERE id = :id AND deleted = 0 LIMIT 1")
    fun getJournalEntryById(id: String): Flow<JournalEntryEntity?>

    @Query("SELECT * FROM journal_entries WHERE id = :id AND deleted = 0 LIMIT 1")
    suspend fun getJournalEntryByIdSync(id: String): JournalEntryEntity?

    @Query("SELECT COUNT(*) FROM journal_entries WHERE userId = :userId AND deleted = 0")
    fun countUserJournals(userId: String): Flow<Int>
}
