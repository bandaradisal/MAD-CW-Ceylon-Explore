package com.ceylonexplorer.tourism.data.local.entities

import androidx.room.Embedded
import androidx.room.Relation
import com.ceylonexplorer.tourism.domain.model.Trip

data class TripWithStops(
    @Embedded
    val trip: TripEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "tripId"
    )
    val stops: List<TripStopEntity>
) {
    fun toDomainModel(): Trip {
        val domainTrip = trip.toDomainModel()
        return domainTrip.copy(
            stops = stops.sortedBy { it.visitOrder }.map { it.toDomainModel() }
        )
    }
}
