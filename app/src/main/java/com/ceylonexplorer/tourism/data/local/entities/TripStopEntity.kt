package com.ceylonexplorer.tourism.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.ceylonexplorer.tourism.domain.model.TripStop

@Entity(
    tableName = "trip_stops",
    foreignKeys = [
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = DestinationEntity::class,
            parentColumns = ["id"],
            childColumns = ["destinationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["tripId"]),
        Index(value = ["destinationId"])
    ]
)
data class TripStopEntity(
    @PrimaryKey
    val id: String,
    val tripId: String,
    val destinationId: String,
    val visitOrder: Int,
    val plannedDate: Long?,
    val notes: String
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
        fun fromDomainModel(domain: TripStop): TripStopEntity {
            return TripStopEntity(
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
