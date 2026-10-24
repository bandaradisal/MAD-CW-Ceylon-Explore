package com.ceylonexplorer.tourism.domain.model

data class JournalEntry(
    val id: String,
    val userId: String,
    val destinationId: String? = null,
    val destinationName: String? = null,
    val title: String,
    val description: String,
    val imageUri: String? = null,
    val remoteImagePath: String? = null,
    val visitDate: Long,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: String = "SYNCED",
    val deleted: Boolean = false
)
