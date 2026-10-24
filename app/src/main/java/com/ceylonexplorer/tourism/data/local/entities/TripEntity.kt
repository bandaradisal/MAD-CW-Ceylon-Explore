package com.ceylonexplorer.tourism.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.ceylonexplorer.tourism.domain.model.Trip

@Entity(
    tableName = "trips",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["deleted"])
    ]
)
data class TripEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val title: String,
    val description: String,
    val startDate: Long,
    val endDate: Long,
    val createdAt: Long,
    val updatedAt: Long,
    val syncStatus: String,
    val deleted: Boolean
) {
    fun toDomainModel(): Trip {
        return Trip(
            id = id,
            userId = userId,
            title = title,
            description = description,
            startDate = startDate,
            endDate = endDate,
            createdAt = createdAt,
            updatedAt = updatedAt,
            syncStatus = syncStatus,
            deleted = deleted
        )
    }

    companion object {
        fun fromDomainModel(domain: Trip): TripEntity {
            return TripEntity(
                id = domain.id,
                userId = domain.userId,
                title = domain.title,
                description = domain.description,
                startDate = domain.startDate,
                endDate = domain.endDate,
                createdAt = domain.createdAt,
                updatedAt = domain.updatedAt,
                syncStatus = domain.syncStatus,
                deleted = domain.deleted
            )
        }
    }
}
