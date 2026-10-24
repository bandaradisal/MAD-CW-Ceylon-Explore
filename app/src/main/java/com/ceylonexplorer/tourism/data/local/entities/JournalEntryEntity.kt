package com.ceylonexplorer.tourism.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.ceylonexplorer.tourism.domain.model.JournalEntry

@Entity(
    tableName = "journal_entries",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["destinationId"]),
        Index(value = ["deleted"])
    ]
)
data class JournalEntryEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val destinationId: String?,
    val title: String,
    val description: String,
    val imageUri: String?,
    val remoteImagePath: String?,
    val visitDate: Long,
    val latitude: Double?,
    val longitude: Double?,
    val createdAt: Long,
    val updatedAt: Long,
    val syncStatus: String,
    val deleted: Boolean
) {
    fun toDomainModel(destinationName: String? = null): JournalEntry {
        return JournalEntry(
            id = id,
            userId = userId,
            destinationId = destinationId,
            destinationName = destinationName,
            title = title,
            description = description,
            imageUri = imageUri,
            remoteImagePath = remoteImagePath,
            visitDate = visitDate,
            latitude = latitude,
            longitude = longitude,
            createdAt = createdAt,
            updatedAt = updatedAt,
            syncStatus = syncStatus,
            deleted = deleted
        )
    }

    companion object {
        fun fromDomainModel(domain: JournalEntry): JournalEntryEntity {
            return JournalEntryEntity(
                id = domain.id,
                userId = domain.userId,
                destinationId = domain.destinationId,
                title = domain.title,
                description = domain.description,
                imageUri = domain.imageUri,
                remoteImagePath = domain.remoteImagePath,
                visitDate = domain.visitDate,
                latitude = domain.latitude,
                longitude = domain.longitude,
                createdAt = domain.createdAt,
                updatedAt = domain.updatedAt,
                syncStatus = domain.syncStatus,
                deleted = domain.deleted
            )
        }
    }
}
