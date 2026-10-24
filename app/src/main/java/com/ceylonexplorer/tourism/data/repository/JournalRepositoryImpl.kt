package com.ceylonexplorer.tourism.data.repository

import android.content.Context
import android.net.Uri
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class JournalRepositoryImpl(
    private val context: Context,
    private val journalDao: JournalDao,
    private val destinationDao: DestinationDao,
    private val syncQueueDao: SyncQueueDao,
    private val firestoreManager: FirestoreManager,
    private val storageManager: FirebaseStorageManager
) : JournalRepository {

    override fun getUserJournals(userId: String): Flow<List<JournalEntry>> {
        return journalDao.getUserJournalEntries(userId).map { list ->
            list.map { entity ->
                val destinationName = entity.destinationId?.let {
                    destinationDao.getDestinationByIdSync(it)?.name
                }
                entity.toDomainModel(destinationName)
            }
        }
    }

    override fun getJournalById(id: String): Flow<JournalEntry?> {
        return journalDao.getJournalEntryById(id).map { entity ->
            if (entity == null) return@map null
            val destinationName = entity.destinationId?.let {
                destinationDao.getDestinationByIdSync(it)?.name
            }
            entity.toDomainModel(destinationName)
        }
    }

    private suspend fun copyImageToInternalStorage(sourceUri: Uri): String? {
        return withContext(Dispatchers.IO) {
            try {
                val imagesDir = File(context.filesDir, "images")
                if (!imagesDir.exists()) imagesDir.mkdirs()

                val fileName = "journal_${System.currentTimeMillis()}_${UUID.randomUUID()}.jpg"
                val destFile = File(imagesDir, fileName)

                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                }
                Uri.fromFile(destFile).toString()
            } catch (e: Exception) {
                e.printStackTrace()
                sourceUri.toString()
            }
        }
    }

    override suspend fun createJournal(entry: JournalEntry, localImageUri: Uri?): Resource<String> {
        val now = System.currentTimeMillis()
        val journalId = if (entry.id.isNotBlank()) entry.id else UUID.randomUUID().toString()

        val savedImageUriString = localImageUri?.let { copyImageToInternalStorage(it) } ?: entry.imageUri

        var remoteUrl: String? = null
        if (entry.userId != Constants.GUEST_USER_ID && localImageUri != null) {
            val uploadResult = storageManager.uploadJournalImage(entry.userId, journalId, localImageUri)
            if (uploadResult is Resource.Success) {
                remoteUrl = uploadResult.data
            }
        }

        val entity = JournalEntryEntity(
            id = journalId,
            userId = entry.userId,
            destinationId = entry.destinationId,
            title = entry.title,
            description = entry.description,
            imageUri = savedImageUriString,
            remoteImagePath = remoteUrl ?: entry.remoteImagePath,
            visitDate = entry.visitDate,
            latitude = entry.latitude,
            longitude = entry.longitude,
            createdAt = now,
            updatedAt = now,
            syncStatus = if (entry.userId == Constants.GUEST_USER_ID) Constants.SYNC_STATUS_SYNCED else Constants.SYNC_STATUS_PENDING_CREATE,
            deleted = false
        )

        journalDao.insertJournalEntry(entity)

        if (entry.userId != Constants.GUEST_USER_ID) {
            val syncResult = firestoreManager.syncJournalToCloud(entry.userId, entity.toDomainModel())
            if (syncResult is Resource.Success) {
                journalDao.updateJournalEntry(entity.copy(syncStatus = Constants.SYNC_STATUS_SYNCED))
            } else {
                syncQueueDao.insertSyncItem(
                    SyncQueueEntity(
                        id = UUID.randomUUID().toString(),
                        userId = entry.userId,
                        entityType = "JOURNAL",
                        entityId = journalId,
                        operation = "CREATE"
                    )
                )
            }
        }

        return Resource.Success(journalId)
    }

    override suspend fun updateJournal(entry: JournalEntry, localImageUri: Uri?): Resource<Unit> {
        val now = System.currentTimeMillis()
        val savedImageUriString = localImageUri?.let { copyImageToInternalStorage(it) } ?: entry.imageUri

        var remoteUrl = entry.remoteImagePath
        if (entry.userId != Constants.GUEST_USER_ID && localImageUri != null) {
            val uploadResult = storageManager.uploadJournalImage(entry.userId, entry.id, localImageUri)
            if (uploadResult is Resource.Success) {
                remoteUrl = uploadResult.data
            }
        }

        val entity = JournalEntryEntity(
            id = entry.id,
            userId = entry.userId,
            destinationId = entry.destinationId,
            title = entry.title,
            description = entry.description,
            imageUri = savedImageUriString,
            remoteImagePath = remoteUrl,
            visitDate = entry.visitDate,
            latitude = entry.latitude,
            longitude = entry.longitude,
            createdAt = entry.createdAt,
            updatedAt = now,
            syncStatus = if (entry.userId == Constants.GUEST_USER_ID) Constants.SYNC_STATUS_SYNCED else Constants.SYNC_STATUS_PENDING_UPDATE,
            deleted = false
        )

        journalDao.updateJournalEntry(entity)

        if (entry.userId != Constants.GUEST_USER_ID) {
            val syncResult = firestoreManager.syncJournalToCloud(entry.userId, entity.toDomainModel())
            if (syncResult is Resource.Success) {
                journalDao.updateJournalEntry(entity.copy(syncStatus = Constants.SYNC_STATUS_SYNCED))
            } else {
                syncQueueDao.insertSyncItem(
                    SyncQueueEntity(
                        id = UUID.randomUUID().toString(),
                        userId = entry.userId,
                        entityType = "JOURNAL",
                        entityId = entry.id,
                        operation = "UPDATE"
                    )
                )
            }
        }

        return Resource.Success(Unit)
    }

    override suspend fun deleteJournal(id: String, userId: String): Resource<Unit> {
        if (userId == Constants.GUEST_USER_ID) {
            journalDao.hardDeleteJournalEntry(id)
        } else {
            journalDao.softDeleteJournalEntry(id)
            val result = firestoreManager.deleteJournalFromCloud(userId, id)
            if (result is Resource.Success) {
                journalDao.hardDeleteJournalEntry(id)
            } else {
                syncQueueDao.insertSyncItem(
                    SyncQueueEntity(
                        id = UUID.randomUUID().toString(),
                        userId = userId,
                        entityType = "JOURNAL",
                        entityId = id,
                        operation = "DELETE"
                    )
                )
            }
        }
        return Resource.Success(Unit)
    }

    override fun countJournals(userId: String): Flow<Int> {
        return journalDao.countUserJournals(userId)
    }

    override suspend fun syncJournalsWithCloud(userId: String): Resource<Unit> {
        if (userId == Constants.GUEST_USER_ID) return Resource.Success(Unit)

        return when (val remoteJournals = firestoreManager.fetchCloudJournals(userId)) {
            is Resource.Success -> {
                for (journal in remoteJournals.data) {
                    val entity = JournalEntryEntity.fromDomainModel(journal).copy(syncStatus = Constants.SYNC_STATUS_SYNCED)
                    journalDao.insertJournalEntry(entity)
                }
                Resource.Success(Unit)
            }
            is Resource.Error -> Resource.Error(remoteJournals.message)
            Resource.Loading -> Resource.Loading
        }
    }
}
