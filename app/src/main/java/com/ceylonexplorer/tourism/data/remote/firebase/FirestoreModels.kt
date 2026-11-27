package com.ceylonexplorer.tourism.data.remote.firebase

import com.ceylonexplorer.tourism.domain.model.Destination
import com.ceylonexplorer.tourism.domain.model.ExpenseCategory
import com.ceylonexplorer.tourism.domain.model.FacilityCategory
import com.ceylonexplorer.tourism.domain.model.Favorite
import com.ceylonexplorer.tourism.domain.model.JournalEntry
import com.ceylonexplorer.tourism.domain.model.TouristFacility
import com.ceylonexplorer.tourism.domain.model.Trip
import com.ceylonexplorer.tourism.domain.model.TripBudget
import com.ceylonexplorer.tourism.domain.model.TripExpense
import com.ceylonexplorer.tourism.domain.model.TripStop

data class FirestoreDestinationDto(
    val id: String = "",
    val name: String = "",
    val district: String = "",
    val province: String = "",
    val category: String = "",
    val description: String = "",
    val highlights: List<String> = emptyList(),
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val imageReference: String = "",
    val featured: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val isPublished: Boolean = true,
    val entryFee: String = "",
    val openingHours: String = ""
) {
    fun toDomainModel(): Destination {
        return Destination(
            id = id,
            name = name,
            district = district,
            province = province,
            category = category,
            description = description,
            highlights = highlights,
            latitude = latitude,
            longitude = longitude,
            imageReference = imageReference,
            featured = featured,
            createdAt = if (createdAt <= 0) System.currentTimeMillis() else createdAt,
            updatedAt = if (updatedAt <= 0) System.currentTimeMillis() else updatedAt,
            isPublished = isPublished,
            entryFee = entryFee,
            openingHours = openingHours
        )
    }

    companion object {
        fun fromDomain(domain: Destination): FirestoreDestinationDto {
            return FirestoreDestinationDto(
                id = domain.id,
                name = domain.name,
                district = domain.district,
                province = domain.province,
                category = domain.category,
                description = domain.description,
                highlights = domain.highlights,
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

data class FirestoreFavoriteDto(
    val id: String = "",
    val userId: String = "",
    val destinationId: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
) {
    fun toDomainModel(): Favorite {
        return Favorite(
            id = id,
            userId = userId,
            destinationId = destinationId,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    companion object {
        fun fromDomain(domain: Favorite): FirestoreFavoriteDto {
            return FirestoreFavoriteDto(
                id = domain.id,
                userId = domain.userId,
                destinationId = domain.destinationId,
                createdAt = domain.createdAt,
                updatedAt = domain.updatedAt
            )
        }
    }
}

data class FirestoreTripDto(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val startDate: Long = 0L,
    val endDate: Long = 0L,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val deleted: Boolean = false
) {
    fun toDomainModel(stops: List<TripStop> = emptyList()): Trip {
        return Trip(
            id = id,
            userId = userId,
            title = title,
            description = description,
            startDate = startDate,
            endDate = endDate,
            createdAt = createdAt,
            updatedAt = updatedAt,
            deleted = deleted,
            stops = stops
        )
    }

    companion object {
        fun fromDomain(domain: Trip): FirestoreTripDto {
            return FirestoreTripDto(
                id = domain.id,
                userId = domain.userId,
                title = domain.title,
                description = domain.description,
                startDate = domain.startDate,
                endDate = domain.endDate,
                createdAt = domain.createdAt,
                updatedAt = domain.updatedAt,
                deleted = domain.deleted
            )
        }
    }
}

data class FirestoreTripStopDto(
    val id: String = "",
    val tripId: String = "",
    val destinationId: String = "",
    val visitOrder: Int = 0,
    val plannedDate: Long? = null,
    val notes: String = ""
) {
    fun toDomainModel(): TripStop {
        return TripStop(
            id = id,
            tripId = tripId,
            destinationId = destinationId,
            visitOrder = visitOrder,
            plannedDate = plannedDate,
            notes = notes
        )
    }

    companion object {
        fun fromDomain(domain: TripStop): FirestoreTripStopDto {
            return FirestoreTripStopDto(
                id = domain.id,
                tripId = domain.tripId,
                destinationId = domain.destinationId,
                visitOrder = domain.visitOrder,
                plannedDate = domain.plannedDate,
                notes = domain.notes
            )
        }
    }
}

data class FirestoreJournalDto(
    val id: String = "",
    val userId: String = "",
    val destinationId: String? = null,
    val title: String = "",
    val description: String = "",
    val imageUri: String? = null,
    val remoteImagePath: String? = null,
    val visitDate: Long = 0L,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val deleted: Boolean = false
) {
    fun toDomainModel(): JournalEntry {
        return JournalEntry(
            id = id,
            userId = userId,
            destinationId = destinationId,
            title = title,
            description = description,
            imageUri = imageUri,
            remoteImagePath = remoteImagePath,
            visitDate = visitDate,
            latitude = latitude,
            longitude = longitude,
            createdAt = createdAt,
            updatedAt = updatedAt,
            deleted = deleted
        )
    }

    companion object {
        fun fromDomain(domain: JournalEntry): FirestoreJournalDto {
            return FirestoreJournalDto(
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
                deleted = domain.deleted
            )
        }
    }
}

data class FirestoreBudgetDto(
    val tripId: String = "",
    val userId: String = "",
    val totalBudgetMinor: Long = 0L,
    val currencyCode: String = "LKR",
    val numberOfTravellers: Int = 1,
    val notes: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
) {
    fun toDomainModel(): TripBudget {
        return TripBudget(
            tripId = tripId,
            userId = userId,
            totalBudgetMinor = totalBudgetMinor,
            currencyCode = currencyCode,
            numberOfTravellers = numberOfTravellers,
            notes = notes,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    companion object {
        fun fromDomain(domain: TripBudget): FirestoreBudgetDto {
            return FirestoreBudgetDto(
                tripId = domain.tripId,
                userId = domain.userId,
                totalBudgetMinor = domain.totalBudgetMinor,
                currencyCode = domain.currencyCode,
                numberOfTravellers = domain.numberOfTravellers,
                notes = domain.notes,
                createdAt = domain.createdAt,
                updatedAt = domain.updatedAt
            )
        }
    }
}

data class FirestoreExpenseDto(
    val id: String = "",
    val tripId: String = "",
    val userId: String = "",
    val destinationId: String? = null,
    val destinationName: String? = null,
    val title: String = "",
    val category: String = "",
    val amountMinor: Long = 0L,
    val currencyCode: String = "LKR",
    val expenseDate: Long = 0L,
    val notes: String = "",
    val receiptUri: String? = null,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val deleted: Boolean = false
) {
    fun toDomainModel(): TripExpense {
        return TripExpense(
            id = id,
            tripId = tripId,
            userId = userId,
            destinationId = destinationId,
            destinationName = destinationName,
            title = title,
            category = ExpenseCategory.fromString(category),
            amountMinor = amountMinor,
            currencyCode = currencyCode,
            expenseDate = expenseDate,
            notes = notes,
            receiptUri = receiptUri,
            createdAt = createdAt,
            updatedAt = updatedAt,
            deleted = deleted
        )
    }

    companion object {
        fun fromDomain(domain: TripExpense): FirestoreExpenseDto {
            return FirestoreExpenseDto(
                id = domain.id,
                tripId = domain.tripId,
                userId = domain.userId,
                destinationId = domain.destinationId,
                destinationName = domain.destinationName,
                title = domain.title,
                category = domain.category.name,
                amountMinor = domain.amountMinor,
                currencyCode = domain.currencyCode,
                expenseDate = domain.expenseDate,
                notes = domain.notes,
                receiptUri = domain.receiptUri,
                createdAt = domain.createdAt,
                updatedAt = domain.updatedAt,
                deleted = domain.deleted
            )
        }
    }
}

data class FirestoreFacilityDto(
    val id: String = "",
    val destinationId: String? = null,
    val name: String = "",
    val category: String = "",
    val subCategory: String = "",
    val description: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String = "",
    val contactNumber: String = "",
    val openingHours: String = "",
    val isEmergencyService: Boolean = false,
    val rating: Double = 4.5,
    val priceRange: String = "",
    val websiteUrl: String = "",
    val verified: Boolean = true
) {
    fun toDomainModel(): TouristFacility {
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
            verified = verified
        )
    }

    companion object {
        fun fromDomain(domain: TouristFacility): FirestoreFacilityDto {
            return FirestoreFacilityDto(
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
                verified = domain.verified
            )
        }
    }
}
