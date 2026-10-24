package com.ceylonexplorer.tourism.domain.model

data class Favorite(
    val id: String,
    val userId: String,
    val destinationId: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: String = "SYNCED"
)
