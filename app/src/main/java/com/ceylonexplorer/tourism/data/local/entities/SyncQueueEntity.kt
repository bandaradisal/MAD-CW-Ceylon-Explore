package com.ceylonexplorer.tourism.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sync_queue",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["entityType", "entityId"])
    ]
)
data class SyncQueueEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val entityType: String, // "FAVORITE", "TRIP", "JOURNAL"
    val entityId: String,
    val operation: String, // "CREATE", "UPDATE", "DELETE"
    val createdAt: Long = System.currentTimeMillis(),
    val attemptCount: Int = 0,
    val lastError: String? = null
)
