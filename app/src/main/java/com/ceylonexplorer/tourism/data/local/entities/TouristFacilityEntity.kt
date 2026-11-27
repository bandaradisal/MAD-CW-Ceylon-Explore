package com.ceylonexplorer.tourism.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.ceylonexplorer.tourism.domain.model.FacilityCategory
import com.ceylonexplorer.tourism.domain.model.TouristFacility

@Entity(
    tableName = "tourist_facilities",
    indices = [
        Index(value = ["destinationId"]),
        Index(value = ["category"]),
        Index(value = ["isEmergencyService"])
    ]
)
data class TouristFacilityEntity(
    @PrimaryKey
    val id: String,
    val destinationId: String?,
    val name: String,
    val category: String,
    val subCategory: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val contactNumber: String,
    val openingHours: String,
    val isEmergencyService: Boolean,
    val rating: Double,
    val priceRange: String,
    val websiteUrl: String,
    val verified: Boolean,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomainModel(distanceKm: Double? = null): TouristFacility {
        return TouristFacility(
            id = id,
            destinationId = destinationId,
            name = name,
            category = FacilityCategory.fromString(category),
            subCategory = subCategory,
            description = description,
            latitude = latitude,
            longitude = longitude,
            address = address,
            contactNumber = contactNumber,
            openingHours = openingHours,
            isEmergencyService = isEmergencyService,
            rating = rating,
            priceRange = priceRange,
            websiteUrl = websiteUrl,
            verified = verified,
            distanceKm = distanceKm
        )
    }

    companion object {
        fun fromDomainModel(domain: TouristFacility): TouristFacilityEntity {
            return TouristFacilityEntity(
                id = domain.id,
                destinationId = domain.destinationId,
                name = domain.name,
                category = domain.category.name,
                subCategory = domain.subCategory,
                description = domain.description,
                latitude = domain.latitude,
                longitude = domain.longitude,
                address = domain.address,
                contactNumber = domain.contactNumber,
                openingHours = domain.openingHours,
                isEmergencyService = domain.isEmergencyService,
                rating = domain.rating,
                priceRange = domain.priceRange,
                websiteUrl = domain.websiteUrl,
                verified = domain.verified,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
        }
    }
}

