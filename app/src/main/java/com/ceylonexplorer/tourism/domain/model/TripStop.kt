package com.ceylonexplorer.tourism.domain.model

data class TripStop(
    val id: String,
    val tripId: String,
    val destinationId: String,
    val visitOrder: Int,
    val plannedDate: Long? = null,
    val notes: String = "",
    val destination: Destination? = null
)
