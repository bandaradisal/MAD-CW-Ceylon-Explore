
package com.ceylonexplorer.tourism.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.ceylonexplorer.tourism.CeylonExplorerApplication
import com.ceylonexplorer.tourism.core.common.Constants
import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.data.local.dao.DestinationDao
import com.ceylonexplorer.tourism.data.local.dao.JournalDao
import com.ceylonexplorer.tourism.data.local.dao.SyncQueueDao
import com.ceylonexplorer.tourism.data.local.entities.JournalEntryEntity
import com.ceylonexplorer.tourism.data.local.entities.SyncQueueEntity
import com.ceylonexplorer.tourism.data.remote.firebase.FirebaseStorageManager
import com.ceylonexplorer.tourism.data.remote.firebase.FirestoreManager
import com.ceylonexplorer.tourism.domain.model.JournalEntry
import com.ceylonexplorer.tourism.domain.repository.JournalRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.UUID

/**
 * Ceylon Explorer - Offline First Journal Repository
 *
 * OPTION 1:
 * - Photos remain in Android private storage.
 * - Journal metadata syncs to Firebase Firestore.
 * - Firebase Storage uploads are disabled.
 * - Room remains the local source of truth.
 */
class JournalRepositoryImpl(
    private val context: Context,
    private val journalDao: JournalDao,
    private val destinationDao: DestinationDao,
    private val syncQueueDao: SyncQueueDao,
    private val firestoreManager: FirestoreManager,

    // Kept for compatibility with existing AppContainer.
    @Suppress("UNUSED_PARAMETER")
    private val storageManager: FirebaseStorageManager
) : JournalRepository {

    companion object {
        private const val TAG = "JournalRepository"

        private const val ENTITY_JOURNAL = "JOURNAL"

        private const val OPERATION_CREATE = "CREATE"
        private const val OPERATION_UPDATE = "UPDATE"
        private const val OPERATION_DELETE = "DELETE"
    }

    private val localMutex = Mutex()
    private val syncMutex = Mutex()

    // ==========================================
    // 1. REQUEST BACKGROUND SYNC
    // ==========================================

    private fun requestBackgroundSync() {
        try {
            val application =
                context.applicationContext
                        as? CeylonExplorerApplication

            if (application != null) {

                application.appContainer.syncManager
                    .scheduleImmediateSync()

                Log.d(
                    TAG,
                    "Background journal sync requested"
                )

            } else {

                Log.w(
                    TAG,
                    "Unable to access SyncManager"
                )
            }

        } catch (e: Exception) {

            Log.e(
                TAG,
                "Unable to schedule journal sync",
                e
            )
        }
    }

    // ==========================================
    // 2. GET USER JOURNALS
    // ==========================================

    override fun getUserJournals(
        userId: String
    ): Flow<List<JournalEntry>> {

        return journalDao.getUserJournalEntries(userId)
            .map { entries ->

                entries.map { entity ->

                    val destinationName =
                        entity.destinationId?.let {
                            destinationDao
                                .getDestinationByIdSync(it)
                                ?.name
                        }

                    entity.toDomainModel(destinationName)
                }
            }
    }

    // ==========================================
    // 3. GET JOURNAL BY ID
    // ==========================================

    override fun getJournalById(
        id: String
    ): Flow<JournalEntry?> {

        return journalDao.getJournalEntryById(id)
            .map { entity ->

                entity?.let {

                    val destinationName =
                        it.destinationId?.let { destinationId ->

                            destinationDao
                                .getDestinationByIdSync(
                                    destinationId
                                )
                                ?.name
                        }

                    it.toDomainModel(destinationName)
                }
            }
    }

    // ==========================================
    // 4. COPY PHOTO TO INTERNAL STORAGE
    // ==========================================

    /**
     * Copies a selected image into private app storage.
     *
     * Works without internet.
     * Firebase Storage is never used here.
     */
    private suspend fun copyImageToInternalStorage(
        sourceUri: Uri
    ): String = withContext(Dispatchers.IO) {

        val imagesDir = File(
            context.filesDir,
            "images"
        )

        if (
            !imagesDir.exists() &&
            !imagesDir.mkdirs()
        ) {
            throw IOException(
                "Unable to create journal image directory"
            )
        }

        val fileName =
            "journal_${UUID.randomUUID()}.jpg"

        val destinationFile = File(
            imagesDir,
            fileName
        )

        try {
            val inputStream =
                context.contentResolver
                    .openInputStream(sourceUri)
                    ?: throw IOException(
                        "Unable to read selected photo"
                    )

            inputStream.use { input ->

                FileOutputStream(destinationFile).use {
                        output ->

                    input.copyTo(output)
                }
            }

            Uri.fromFile(destinationFile).toString()

        } catch (e: CancellationException) {
            destinationFile.delete()
            throw e

        } catch (e: Exception) {

            destinationFile.delete()

            Log.e(
                TAG,
                "Failed to copy image locally",
                e
            )

            throw e
        }
    }

    // ==========================================
    // 5. CREATE JOURNAL OFFLINE
    // ==========================================

    override suspend fun createJournal(
        entry: JournalEntry,
        localImageUri: Uri?
    ): Resource<String> = withContext(Dispatchers.IO) {

        try {
            val now = System.currentTimeMillis()

            val journalId =
                entry.id.takeIf { it.isNotBlank() }
                    ?: UUID.randomUUID().toString()

            val isGuest =
                entry.userId == Constants.GUEST_USER_ID

            // Photo is copied locally.
            // No Firebase Storage request.
            val savedImageUri =
                localImageUri?.let {
                    copyImageToInternalStorage(it)
                } ?: entry.imageUri

            val entity = JournalEntryEntity(
                id = journalId,
                userId = entry.userId,
                destinationId = entry.destinationId,
                title = entry.title,
                description = entry.description,

                // Available only on this Android device.
                imageUri = savedImageUri,

                // Cloud photo storage is disabled.
                remoteImagePath = null,

                visitDate = entry.visitDate,
                latitude = entry.latitude,
                longitude = entry.longitude,

                createdAt = now,
                updatedAt = now,

                syncStatus = if (isGuest) {
                    Constants.SYNC_STATUS_SYNCED
                } else {
                    Constants.SYNC_STATUS_PENDING_CREATE
                },

                deleted = false
            )

            localMutex.withLock {
                journalDao.insertJournalEntry(entity)
            }

            Log.d(
                TAG,
                "Journal created locally: $journalId"
            )

            if (!isGuest) {
                requestBackgroundSync()
            }

            Resource.Success(journalId)

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {

            Log.e(
                TAG,
                "Journal creation failed",
                e
            )

            Resource.Error(
                "Journal creation failed: " +
                        (e.localizedMessage ?: "Unknown error")
            )
        }
    }

    // ==========================================
    // 6. UPDATE JOURNAL OFFLINE
    // ==========================================

    override suspend fun updateJournal(
        entry: JournalEntry,
        localImageUri: Uri?
    ): Resource<Unit> = withContext(Dispatchers.IO) {

        try {
            val newImageUri =
                localImageUri?.let {
                    copyImageToInternalStorage(it)
                }

            val isGuest =
                entry.userId == Constants.GUEST_USER_ID

            val updated = localMutex.withLock {

                val existing =
                    journalDao.getJournalIncludingDeleted(
                        entry.id,
                        entry.userId
                    ) ?: return@withLock false

                if (existing.deleted) {
                    return@withLock false
                }

                val now = maxOf(
                    System.currentTimeMillis(),
                    existing.updatedAt + 1
                )

                val newSyncStatus = when {

                    isGuest ->
                        Constants.SYNC_STATUS_SYNCED

                    existing.syncStatus ==
                            Constants.SYNC_STATUS_PENDING_CREATE ->
                        Constants.SYNC_STATUS_PENDING_CREATE

                    else ->
                        Constants.SYNC_STATUS_PENDING_UPDATE
                }

                val updatedEntity = existing.copy(
                    destinationId = entry.destinationId,
                    title = entry.title,
                    description = entry.description,

                    imageUri = newImageUri
                        ?: entry.imageUri
                        ?: existing.imageUri,

                    // Photos are not stored in Firebase.
                    remoteImagePath = null,

                    visitDate = entry.visitDate,
                    latitude = entry.latitude,
                    longitude = entry.longitude,

                    updatedAt = now,
                    syncStatus = newSyncStatus,
                    deleted = false
                )

                journalDao.updateJournalEntry(
                    updatedEntity
                ) > 0
            }

            if (!updated) {

                Resource.Error(
                    "Journal not found or already deleted"
                )

            } else {

                Log.d(
                    TAG,
                    "Journal updated locally: ${entry.id}"
                )

                if (!isGuest) {
                    requestBackgroundSync()
                }

                Resource.Success(Unit)
            }

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {

            Log.e(
                TAG,
                "Journal update failed",
                e
            )

            Resource.Error(
                "Journal update failed: " +
                        (e.localizedMessage ?: "Unknown error")
            )
        }
    }

    // ==========================================
    // 7. DELETE JOURNAL OFFLINE
    // ==========================================

    override suspend fun deleteJournal(
        id: String,
        userId: String
    ): Resource<Unit> = withContext(Dispatchers.IO) {

        try {
            val isGuest =
                userId == Constants.GUEST_USER_ID

            val deletedLocally = localMutex.withLock {

                val existing =
                    journalDao.getJournalIncludingDeleted(
                        id,
                        userId
                    ) ?: return@withLock false

                if (isGuest) {

                    journalDao.hardDeleteJournalEntry(id) > 0

                } else if (existing.deleted) {

                    true

                } else {

                    val timestamp = maxOf(
                        System.currentTimeMillis(),
                        existing.updatedAt + 1
                    )

                    // Keep the tombstone until Firebase
                    // confirms successful deletion.
                    val changed =
                        journalDao.softDeleteJournalForUser(
                            id = id,
                            userId = userId,
                            timestamp = timestamp
                        )

                    if (changed <= 0) {

                        false

                    } else {

                        val alreadyQueued =
                            syncQueueDao
                                .getPendingSyncItems(userId)
                                .any {
                                    it.entityType ==
                                            ENTITY_JOURNAL &&
                                            it.entityId == id &&
                                            it.operation ==
                                            OPERATION_DELETE
                                }

                        if (!alreadyQueued) {

                            syncQueueDao.insertSyncItem(
                                SyncQueueEntity(
                                    id = UUID.randomUUID().toString(),
                                    userId = userId,
                                    entityType = ENTITY_JOURNAL,
                                    entityId = id,
                                    operation = OPERATION_DELETE
                                )
                            )
                        }

                        true
                    }
                }
            }

            if (!deletedLocally) {

                Resource.Error(
                    "Journal not found or deletion failed"
                )

            } else {

                Log.d(
                    TAG,
                    "Journal deleted locally: $id"
                )

                if (!isGuest) {
                    requestBackgroundSync()
                }

                Resource.Success(Unit)
            }

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {

            Log.e(
                TAG,
                "Journal deletion failed",
                e
            )

            Resource.Error(
                "Journal deletion failed: " +
                        (e.localizedMessage ?: "Unknown error")
            )
        }
    }

    // ==========================================
    // 8. COUNT JOURNALS
    // ==========================================

    override fun countJournals(
        userId: String
    ): Flow<Int> {

        return journalDao.countUserJournals(userId)
    }

    // ==========================================
    // 9. REMOVE COMPLETED QUEUE OPERATIONS
    // ==========================================

    private suspend fun removeQueueOperations(
        userId: String,
        journalId: String,
        operations: Set<String>
    ) {

        val queueItems =
            syncQueueDao.getPendingSyncItems(userId)

        queueItems
            .filter {
                it.entityType == ENTITY_JOURNAL &&
                        it.entityId == journalId &&
                        it.operation in operations
            }
            .forEach {
                syncQueueDao.deleteSyncItem(it.id)
            }
    }

    // ==========================================
    // 10. SYNCHRONIZE JOURNALS WITH FIREBASE
    // ==========================================

    override suspend fun syncJournalsWithCloud(
        userId: String
    ): Resource<Unit> = withContext(Dispatchers.IO) {

        if (userId == Constants.GUEST_USER_ID) {
            return@withContext Resource.Success(Unit)
        }

        syncMutex.withLock {

            try {

                Log.d(
                    TAG,
                    "Journal synchronization started"
                )

                // Tracks deletions handled during this pass.
                val deletedIds = mutableSetOf<String>()

                // ==================================
                // A. PROCESS PENDING DELETIONS
                // ==================================

                val pendingDeleteIds =
                    localMutex.withLock {

                        val tombstones =
                            journalDao
                                .getPendingDeletedJournals(userId)
                                .map { it.id }

                        val queuedDeletes =
                            syncQueueDao
                                .getPendingSyncItems(userId)
                                .filter {
                                    it.entityType ==
                                            ENTITY_JOURNAL &&
                                            it.operation ==
                                            OPERATION_DELETE
                                }
                                .map { it.entityId }

                        (tombstones + queuedDeletes)
                            .toSet()
                    }

                deletedIds.addAll(pendingDeleteIds)

                for (journalId in pendingDeleteIds) {

                    val local =
                        localMutex.withLock {
                            journalDao
                                .getJournalIncludingDeleted(
                                    journalId,
                                    userId
                                )
                        }

                    // Protect active journals from
                    // obsolete queued DELETE operations.
                    if (local != null && !local.deleted) {

                        localMutex.withLock {
                            removeQueueOperations(
                                userId,
                                journalId,
                                setOf(OPERATION_DELETE)
                            )
                        }

                        deletedIds.remove(journalId)
                        continue
                    }

                    when (
                        val result =
                            firestoreManager
                                .deleteJournalFromCloud(
                                    userId,
                                    journalId
                                )
                    ) {

                        is Resource.Success -> {

                            localMutex.withLock {

                                val latest =
                                    journalDao
                                        .getJournalIncludingDeleted(
                                            journalId,
                                            userId
                                        )

                                if (
                                    latest != null &&
                                    latest.deleted
                                ) {

                                    journalDao
                                        .hardDeleteConfirmedJournal(
                                            id = journalId,
                                            userId = userId,
                                            expectedUpdatedAt =
                                                latest.updatedAt
                                        )
                                }

                                removeQueueOperations(
                                    userId,
                                    journalId,
                                    setOf(
                                        OPERATION_CREATE,
                                        OPERATION_UPDATE,
                                        OPERATION_DELETE
                                    )
                                )
                            }

                            Log.d(
                                TAG,
                                "Cloud journal deleted: $journalId"
                            )
                        }

                        is Resource.Error -> {
                            return@withLock Resource.Error(
                                result.message
                            )
                        }

                        Resource.Loading -> {
                            return@withLock Resource.Error(
                                "Journal deletion incomplete"
                            )
                        }
                    }
                }

                // ==================================
                // B. UPLOAD PENDING METADATA
                // ==================================

                val pendingJournals =
                    localMutex.withLock {
                        journalDao.getPendingJournals(userId)
                    }

                for (snapshot in pendingJournals) {

                    val current =
                        localMutex.withLock {

                            journalDao
                                .getJournalIncludingDeleted(
                                    snapshot.id,
                                    userId
                                )
                        }

                    if (
                        current == null ||
                        current.deleted ||
                        current.updatedAt != snapshot.updatedAt ||
                        current.syncStatus !in setOf(
                            Constants.SYNC_STATUS_PENDING_CREATE,
                            Constants.SYNC_STATUS_PENDING_UPDATE
                        )
                    ) {
                        continue
                    }

                    // IMPORTANT:
                    // Send metadata only.
                    //
                    // Do not upload the photo.
                    // Do not send file:// imageUri
                    // to Firebase Firestore.
                    //
                    // The Room imageUri is unchanged.
                    val cloudEntity = current.copy(
                        imageUri = null,
                        remoteImagePath = null
                    )

                    val result =
                        firestoreManager.syncJournalToCloud(
                            userId,
                            cloudEntity.toDomainModel()
                        )

                    when (result) {

                        is Resource.Success -> {

                            val updatedRows =
                                localMutex.withLock {

                                    journalDao.markJournalSynced(
                                        id = current.id,
                                        userId = userId,
                                        expectedUpdatedAt =
                                            current.updatedAt
                                    )
                                }

                            Log.d(
                                TAG,
                                "Journal metadata upload confirmed: " +
                                        "${current.id}, " +
                                        "updated rows: $updatedRows"
                            )
                        }

                        is Resource.Error -> {

                            Log.e(
                                TAG,
                                "Journal metadata upload failed: " +
                                        result.message
                            )

                            return@withLock Resource.Error(
                                result.message
                            )
                        }

                        Resource.Loading -> {
                            return@withLock Resource.Error(
                                "Journal metadata upload incomplete"
                            )
                        }
                    }
                }

                // ==================================
                // C. CLEAN COMPLETED QUEUE ITEMS
                // ==================================

                localMutex.withLock {

                    val pendingOperations =
                        syncQueueDao
                            .getPendingSyncItems(userId)

                    for (item in pendingOperations) {

                        if (
                            item.entityType != ENTITY_JOURNAL ||
                            item.operation !in setOf(
                                OPERATION_CREATE,
                                OPERATION_UPDATE
                            )
                        ) {
                            continue
                        }

                        val local =
                            journalDao
                                .getJournalIncludingDeleted(
                                    item.entityId,
                                    userId
                                )

                        if (
                            local == null ||
                            local.deleted ||
                            local.syncStatus ==
                            Constants.SYNC_STATUS_SYNCED
                        ) {

                            syncQueueDao.deleteSyncItem(item.id)
                        }
                    }
                }

                // ==================================
                // D. DOWNLOAD CLOUD METADATA
                // ==================================

                when (
                    val remoteResult =
                        firestoreManager.fetchCloudJournals(
                            userId
                        )
                ) {

                    is Resource.Success -> {

                        for (remoteJournal in remoteResult.data) {

                            val remoteEntity =
                                JournalEntryEntity
                                    .fromDomainModel(
                                        remoteJournal
                                    )

                            if (
                                remoteEntity.userId != userId ||
                                remoteEntity.deleted ||
                                remoteEntity.id in deletedIds
                            ) {
                                continue
                            }

                            localMutex.withLock {

                                val local =
                                    journalDao
                                        .getJournalIncludingDeleted(
                                            remoteEntity.id,
                                            userId
                                        )

                                // Do not overwrite pending
                                // local changes or tombstones.
                                if (
                                    local != null &&
                                    (
                                            local.deleted ||
                                                    local.syncStatus !=
                                                    Constants.SYNC_STATUS_SYNCED
                                            )
                                ) {
                                    return@withLock
                                }

                                if (
                                    local == null ||
                                    remoteEntity.updatedAt >
                                    local.updatedAt
                                ) {

                                    journalDao.insertJournalEntry(
                                        remoteEntity.copy(

                                            // Preserve local photo
                                            // if already on this device.
                                            imageUri =
                                                local?.imageUri,

                                            // No Firebase photo path.
                                            remoteImagePath = null,

                                            syncStatus =
                                                Constants.SYNC_STATUS_SYNCED
                                        )
                                    )
                                }
                            }
                        }

                        Log.d(
                            TAG,
                            "Journal metadata synchronization completed"
                        )

                        Resource.Success(Unit)
                    }

                    is Resource.Error -> {
                        Resource.Error(
                            remoteResult.message
                        )
                    }

                    Resource.Loading -> {
                        Resource.Error(
                            "Journal metadata download incomplete"
                        )
                    }
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                Log.e(
                    TAG,
                    "Journal synchronization failed",
                    e
                )

                Resource.Error(
                    "Journal synchronization failed: " +
                            (e.localizedMessage ?: "Unknown error")
                )
            }
        }
    }
}
