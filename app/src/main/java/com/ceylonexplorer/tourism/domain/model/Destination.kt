package com.ceylonexplorer.tourism.domain.model

data class Destination(
    val id: String,
    val name: String,
    val district: String,
    val province: String,
    val category: String,
    val description: String,
    val highlights: List<String>,
    val latitude: Double,
    val longitude: Double,
    val imageReference: String,
    val featured: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    val distanceKm: Double? = null,
    val isPublished: Boolean = true,
    val entryFee: String = "",
    val openingHours: String = ""
)
