package com.ceylonexplorer.tourism.domain.repository

import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.domain.model.Trip
import com.ceylonexplorer.tourism.domain.model.TripStop
import kotlinx.coroutines.flow.Flow

interface TripRepository {
    fun getUserTrips(userId: String): Flow<List<Trip>>
    fun getTripWithStops(tripId: String): Flow<Trip?>
    suspend fun createTrip(trip: Trip, stops: List<TripStop>): Resource<String>
    suspend fun updateTrip(trip: Trip, stops: List<TripStop>): Resource<Unit>
    suspend fun deleteTrip(tripId: String, userId: String): Resource<Unit>
    fun countTrips(userId: String): Flow<Int>
    suspend fun syncTripsWithCloud(userId: String): Resource<Unit>
}
