package com.ceylonexplorer.tourism.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ceylonexplorer.tourism.domain.model.Destination

@Entity(tableName = "destinations")
data class DestinationEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val district: String,
    val province: String,
    val category: String,
    val description: String,
    val highlights: String, // Comma or newline separated
    val latitude: Double,
    val longitude: Double,
    val imageReference: String,
    val featured: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
    val isPublished: Boolean = true,
    val entryFee: String = "",
    val openingHours: String = ""
) {
    fun toDomainModel(isFavorite: Boolean = false, distanceKm: Double? = null): Destination {
        val highlightList = highlights.split("||")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        return Destination(
            id = id,
            name = name,
            district = district,
            province = province,
            category = category,
            description = description,
            highlights = highlightList,
            latitude = latitude,
            longitude = longitude,
            imageReference = imageReference,
            featured = featured,
            createdAt = createdAt,
            updatedAt = updatedAt,
            isFavorite = isFavorite,
            distanceKm = distanceKm,
            isPublished = isPublished,
            entryFee = entryFee,
            openingHours = openingHours
        )
    }

    companion object {
        fun fromDomainModel(domain: Destination): DestinationEntity {
            return DestinationEntity(
                id = domain.id,
                name = domain.name,
                district = domain.district,
                province = domain.province,
                category = domain.category,
                description = domain.description,
                highlights = domain.highlights.joinToString("||"),
                latitude = domain.latitude,
                longitude = domain.longitude,
                imageReference = domain.imageReference,
                featured = domain.featured,
                createdAt = domain.createdAt,
                updatedAt = domain.updatedAt,
                isPublished = domain.isPublished,
                entryFee = domain.entryFee,
                openingHours = domain.openingHours
            )
        }
    }
}
