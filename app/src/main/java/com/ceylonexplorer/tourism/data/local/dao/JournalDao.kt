
package com.ceylonexplorer.tourism.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ceylonexplorer.tourism.data.local.entities.JournalEntryEntity
import kotlinx.coroutines.flow.Flow

/**
 * Room DAO for Travel Journal entries.
 *
 * Supports:
 * - Offline journal creation
 * - Offline journal updates
 * - Soft deletion
 * - Pending Firebase synchronization
 * - Safe synchronization acknowledgments
 * - Cloud deletion confirmation
 */
@Dao
interface JournalDao {

    // ========================================
    // 1. INSERT JOURNAL
    // ========================================

    @Insert(
        onConflict = OnConflictStrategy.REPLACE
    )
    suspend fun insertJournalEntry(
        entry: JournalEntryEntity
    ): Long

    // ========================================
    // 2. UPDATE JOURNAL
    // ========================================

    @Update
    suspend fun updateJournalEntry(
        entry: JournalEntryEntity
    ): Int

    // ========================================
    // 3. SOFT DELETE JOURNAL
    // ========================================

    /**
     * Marks a journal as deleted locally.
     *
     * The record remains in Room so Firebase
     * deletion can be retried when online.
     *
     * Kept for compatibility with existing code.
     */
    @Query("""
        UPDATE journal_entries
        SET
            deleted = 1,
            syncStatus = 'PENDING_DELETE',
            updatedAt = :timestamp
        WHERE id = :id
    """)
    suspend fun softDeleteJournalEntry(
        id: String,
        timestamp: Long = System.currentTimeMillis()
    ): Int

    /**
     * Safer user-scoped soft delete.
     *
     * Use this in the updated repository.
     */
    @Query("""
        UPDATE journal_entries
        SET
            deleted = 1,
            syncStatus = 'PENDING_DELETE',
            updatedAt = :timestamp
        WHERE id = :id
        AND userId = :userId
        AND deleted = 0
    """)
    suspend fun softDeleteJournalForUser(
        id: String,
        userId: String,
        timestamp: Long = System.currentTimeMillis()
    ): Int

    // ========================================
    // 4. HARD DELETE JOURNAL
    // ========================================

    /**
     * Original hard-delete method.
     *
     * Keep for compatibility and guest records.
     * Do not use for signed-in offline deletion
     * before Firebase confirms success.
     */
    @Query("""
        DELETE FROM journal_entries
        WHERE id = :id
    """)
    suspend fun hardDeleteJournalEntry(
        id: String
    ): Int

    /**
     * Permanently delete a local tombstone
     * after successful Firebase deletion.
     *
     * The timestamp guard protects a newer
     * version of the journal record.
     */
    @Query("""
        DELETE FROM journal_entries
        WHERE id = :id
        AND userId = :userId
        AND deleted = 1
        AND syncStatus = 'PENDING_DELETE'
        AND updatedAt = :expectedUpdatedAt
    """)
    suspend fun hardDeleteConfirmedJournal(
        id: String,
        userId: String,
        expectedUpdatedAt: Long
    ): Int

    // ========================================
    // 5. GET USER JOURNALS
    // ========================================

    /**
     * Observe active journals.
     *
     * Deleted journals are hidden immediately
     * from the application UI.
     */
    @Query("""
        SELECT *
        FROM journal_entries
        WHERE userId = :userId
        AND deleted = 0
        ORDER BY visitDate DESC
    """)
    fun getUserJournalEntries(
        userId: String
    ): Flow<List<JournalEntryEntity>>

    // ========================================
    // 6. GET JOURNAL BY ID
    // ========================================

    @Query("""
        SELECT *
        FROM journal_entries
        WHERE id = :id
        AND deleted = 0
        LIMIT 1
    """)
    fun getJournalEntryById(
        id: String
    ): Flow<JournalEntryEntity?>

    @Query("""
        SELECT *
        FROM journal_entries
        WHERE id = :id
        AND deleted = 0
        LIMIT 1
    """)
    suspend fun getJournalEntryByIdSync(
        id: String
    ): JournalEntryEntity?

    // ========================================
    // 7. COUNT ACTIVE JOURNALS
    // ========================================

    @Query("""
        SELECT COUNT(*)
        FROM journal_entries
        WHERE userId = :userId
        AND deleted = 0
    """)
    fun countUserJournals(
        userId: String
    ): Flow<Int>

    // ========================================
    // 8. GET JOURNAL INCLUDING DELETED
    // ========================================

    /**
     * Retrieve a journal even if deleted = 1.
     *
     * Needed by synchronization logic to
     * detect local deletion tombstones.
     */
    @Query("""
        SELECT *
        FROM journal_entries
        WHERE id = :id
        AND userId = :userId
        LIMIT 1
    """)
    suspend fun getJournalIncludingDeleted(
        id: String,
        userId: String
    ): JournalEntryEntity?

    // ========================================
    // 9. GET PENDING JOURNAL UPLOADS
    // ========================================

    /**
     * Find journals waiting for cloud upload.
     *
     * Deleted records are excluded.
     */
    @Query("""
        SELECT *
        FROM journal_entries
        WHERE userId = :userId
        AND deleted = 0
        AND syncStatus IN (
            'PENDING_CREATE',
            'PENDING_UPDATE'
        )
        ORDER BY updatedAt ASC
    """)
    suspend fun getPendingJournals(
        userId: String
    ): List<JournalEntryEntity>

    // ========================================
    // 10. GET PENDING JOURNAL DELETIONS
    // ========================================

    /**
     * Find journals waiting for Firebase
     * deletion confirmation.
     */
    @Query("""
        SELECT *
        FROM journal_entries
        WHERE userId = :userId
        AND deleted = 1
        AND syncStatus = 'PENDING_DELETE'
        ORDER BY updatedAt ASC
    """)
    suspend fun getPendingDeletedJournals(
        userId: String
    ): List<JournalEntryEntity>

    // ========================================
    // 11. MARK UPLOAD AS SYNCED
    // ========================================

    /**
     * Mark the uploaded version as SYNCED.
     *
     * Only succeeds when:
     * - The same journal still exists
     * - The journal has not been deleted
     * - The timestamp has not changed
     * - The record is still pending upload
     *
     * Returns 1 if updated, otherwise 0.
     */
    @Query("""
        UPDATE journal_entries
        SET syncStatus = 'SYNCED'
        WHERE id = :id
        AND userId = :userId
        AND deleted = 0
        AND updatedAt = :expectedUpdatedAt
        AND syncStatus IN (
            'PENDING_CREATE',
            'PENDING_UPDATE'
        )
    """)
    suspend fun markJournalSynced(
        id: String,
        userId: String,
        expectedUpdatedAt: Long
    ): Int

    // ========================================
    // 12. GET ALL JOURNALS FOR RECONCILIATION
    // ========================================

    /**
     * Includes active and deleted journals.
     *
     * Useful when comparing Room state with
     * remote Firestore records.
     */
    @Query("""
        SELECT *
        FROM journal_entries
        WHERE userId = :userId
        ORDER BY updatedAt DESC
    """)
    suspend fun getAllUserJournalsForSync(
        userId: String
    ): List<JournalEntryEntity>

    // ========================================
    // 13. COUNT PENDING CHANGES
    // ========================================

    /**
     * Count journals requiring synchronization.
     */
    @Query("""
        SELECT COUNT(*)
        FROM journal_entries
        WHERE userId = :userId
        AND syncStatus IN (
            'PENDING_CREATE',
            'PENDING_UPDATE',
            'PENDING_DELETE'
        )
    """)
    suspend fun countPendingJournalChanges(
        userId: String
    ): Int
}
