package com.ceylonexplorer.tourism.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.ceylonexplorer.tourism.domain.model.TripBudget

@Entity(
    tableName = "trip_budgets",
    foreignKeys = [
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["tripId"], unique = true),
        Index(value = ["userId"])
    ]
)
data class TripBudgetEntity(
    @PrimaryKey
    val tripId: String,
    val userId: String,
    val totalBudgetMinor: Long,
    val currencyCode: String,
    val numberOfTravellers: Int,
    val notes: String,
    val createdAt: Long,
    val updatedAt: Long,
    val syncStatus: String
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
            updatedAt = updatedAt,
            syncStatus = syncStatus
        )
    }

    companion object {
        fun fromDomainModel(domain: TripBudget): TripBudgetEntity {
            return TripBudgetEntity(
                tripId = domain.tripId,
                userId = domain.userId,
                totalBudgetMinor = domain.totalBudgetMinor,
                currencyCode = domain.currencyCode,
                numberOfTravellers = domain.numberOfTravellers,
                notes = domain.notes,
                createdAt = domain.createdAt,
                updatedAt = domain.updatedAt,
                syncStatus = domain.syncStatus
            )
        }
    }
}

