package com.ceylonexplorer.tourism.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.ceylonexplorer.tourism.domain.model.Favorite

@Entity(
    tableName = "favorites",
    indices = [
        Index(value = ["userId", "destinationId"], unique = true),
        Index(value = ["userId"]),
        Index(value = ["destinationId"])
    ]
)
data class FavoriteEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val destinationId: String,
    val createdAt: Long,
    val updatedAt: Long,
    val syncStatus: String
) {
    fun toDomainModel(): Favorite {
        return Favorite(
            id = id,
            userId = userId,
            destinationId = destinationId,
            createdAt = createdAt,
            updatedAt = updatedAt,
            syncStatus = syncStatus
        )
    }

    companion object {
        fun fromDomainModel(domain: Favorite): FavoriteEntity {
            return FavoriteEntity(
                id = domain.id,
                userId = domain.userId,
                destinationId = domain.destinationId,
                createdAt = domain.createdAt,
                updatedAt = domain.updatedAt,
                syncStatus = domain.syncStatus
            )
        }
    }
}
