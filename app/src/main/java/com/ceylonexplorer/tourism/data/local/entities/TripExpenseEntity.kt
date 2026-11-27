package com.ceylonexplorer.tourism.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.ceylonexplorer.tourism.domain.model.ExpenseCategory
import com.ceylonexplorer.tourism.domain.model.TripExpense

@Entity(
    tableName = "trip_expenses",
    foreignKeys = [
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["tripId"]),
        Index(value = ["userId"]),
        Index(value = ["category"]),
        Index(value = ["deleted"])
    ]
)
data class TripExpenseEntity(
    @PrimaryKey
    val id: String,
    val tripId: String,
    val userId: String,
    val destinationId: String?,
    val destinationName: String?,
    val title: String,
    val category: String,
    val amountMinor: Long,
    val currencyCode: String,
    val expenseDate: Long,
    val notes: String,
    val receiptUri: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val syncStatus: String,
    val deleted: Boolean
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
            syncStatus = syncStatus,
            deleted = deleted
        )
    }

    companion object {
        fun fromDomainModel(domain: TripExpense): TripExpenseEntity {
            return TripExpenseEntity(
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
                syncStatus = domain.syncStatus,
                deleted = domain.deleted
            )
        }
    }
}

