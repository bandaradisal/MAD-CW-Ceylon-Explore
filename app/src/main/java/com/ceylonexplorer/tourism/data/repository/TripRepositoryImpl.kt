package com.ceylonexplorer.tourism.data.repository

import com.ceylonexplorer.tourism.core.common.Constants
import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.data.local.dao.DestinationDao
import com.ceylonexplorer.tourism.data.local.dao.SyncQueueDao
import com.ceylonexplorer.tourism.data.local.dao.TripDao
import com.ceylonexplorer.tourism.data.local.dao.TripStopDao
import com.ceylonexplorer.tourism.data.local.entities.SyncQueueEntity
import com.ceylonexplorer.tourism.data.local.entities.TripEntity
import com.ceylonexplorer.tourism.data.local.entities.TripStopEntity
import com.ceylonexplorer.tourism.data.remote.firebase.FirestoreManager
import com.ceylonexplorer.tourism.domain.model.Trip
import com.ceylonexplorer.tourism.domain.model.TripStop
import com.ceylonexplorer.tourism.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class TripRepositoryImpl(
    private val tripDao: TripDao,
    private val tripStopDao: TripStopDao,
    private val destinationDao: DestinationDao,
    private val syncQueueDao: SyncQueueDao,
    private val firestoreManager: FirestoreManager
) : TripRepository {

    override fun getUserTrips(userId: String): Flow<List<Trip>> {
        return tripDao.getUserTripsWithStops(userId).map { list ->
            list.map { item ->
                val domainTrip = item.toDomainModel()
                // Enrich stops with destination details
                val enrichedStops = domainTrip.stops.map { stop ->
                    val dest = destinationDao.getDestinationByIdSync(stop.destinationId)?.toDomainModel()
                    stop.copy(destination = dest)
                }
                domainTrip.copy(stops = enrichedStops)
            }
        }
    }

    override fun getTripWithStops(tripId: String): Flow<Trip?> {
        return tripDao.getTripWithStops(tripId).map { item ->
            if (item == null) return@map null
            val domainTrip = item.toDomainModel()
            val enrichedStops = domainTrip.stops.map { stop ->
                val dest = destinationDao.getDestinationByIdSync(stop.destinationId)?.toDomainModel()
                stop.copy(destination = dest)
            }
            domainTrip.copy(stops = enrichedStops)
        }
    }

    override suspend fun createTrip(trip: Trip, stops: List<TripStop>): Resource<String> {
        val now = System.currentTimeMillis()
        val tripId = if (trip.id.isNotBlank()) trip.id else UUID.randomUUID().toString()

        val entity = TripEntity(
            id = tripId,
            userId = trip.userId,
            title = trip.title,
            description = trip.description,
            startDate = trip.startDate,
            endDate = trip.endDate,
            createdAt = now,
            updatedAt = now,
            syncStatus = if (trip.userId == Constants.GUEST_USER_ID) Constants.SYNC_STATUS_SYNCED else Constants.SYNC_STATUS_PENDING_CREATE,
            deleted = false
        )

        tripDao.insertTrip(entity)

        val stopEntities = stops.mapIndexed { index, stop ->
            TripStopEntity(
                id = if (stop.id.isNotBlank()) stop.id else UUID.randomUUID().toString(),
                tripId = tripId,
                destinationId = stop.destinationId,
                visitOrder = index,
                plannedDate = stop.plannedDate,
                notes = stop.notes
            )
        }
        tripStopDao.insertTripStops(stopEntities)

        if (trip.userId != Constants.GUEST_USER_ID) {
            val fullTrip = entity.toDomainModel().copy(stops = stopEntities.map { it.toDomainModel() })
            val syncResult = firestoreManager.syncTripToCloud(trip.userId, fullTrip)
            if (syncResult is Resource.Success) {
                tripDao.updateTrip(entity.copy(syncStatus = Constants.SYNC_STATUS_SYNCED))
            } else {
                syncQueueDao.insertSyncItem(
                    SyncQueueEntity(
                        id = UUID.randomUUID().toString(),
                        userId = trip.userId,
                        entityType = "TRIP",
                        entityId = tripId,
                        operation = "CREATE"
                    )
                )
            }
        }

        return Resource.Success(tripId)
    }

    override suspend fun updateTrip(trip: Trip, stops: List<TripStop>): Resource<Unit> {
        val now = System.currentTimeMillis()
        val entity = TripEntity(
            id = trip.id,
            userId = trip.userId,
            title = trip.title,
            description = trip.description,
            startDate = trip.startDate,
            endDate = trip.endDate,
            createdAt = trip.createdAt,
            updatedAt = now,
            syncStatus = if (trip.userId == Constants.GUEST_USER_ID) Constants.SYNC_STATUS_SYNCED else Constants.SYNC_STATUS_PENDING_UPDATE,
            deleted = false
        )

        tripDao.updateTrip(entity)
        tripStopDao.deleteStopsByTripId(trip.id)

        val stopEntities = stops.mapIndexed { index, stop ->
            TripStopEntity(
                id = if (stop.id.isNotBlank()) stop.id else UUID.randomUUID().toString(),
                tripId = trip.id,
                destinationId = stop.destinationId,
                visitOrder = index,
                plannedDate = stop.plannedDate,
                notes = stop.notes
            )
        }
        tripStopDao.insertTripStops(stopEntities)

        if (trip.userId != Constants.GUEST_USER_ID) {
            val fullTrip = entity.toDomainModel().copy(stops = stopEntities.map { it.toDomainModel() })
            val syncResult = firestoreManager.syncTripToCloud(trip.userId, fullTrip)
            if (syncResult is Resource.Success) {
                tripDao.updateTrip(entity.copy(syncStatus = Constants.SYNC_STATUS_SYNCED))
            } else {
                syncQueueDao.insertSyncItem(
                    SyncQueueEntity(
                        id = UUID.randomUUID().toString(),
                        userId = trip.userId,
                        entityType = "TRIP",
                        entityId = trip.id,
                        operation = "UPDATE"
                    )
                )
            }
        }

        return Resource.Success(Unit)
    }

    override suspend fun deleteTrip(tripId: String, userId: String): Resource<Unit> {
        if (userId == Constants.GUEST_USER_ID) {
            tripDao.hardDeleteTrip(tripId)
        } else {
            tripDao.softDeleteTrip(tripId)
            val result = firestoreManager.deleteTripFromCloud(userId, tripId)
            if (result is Resource.Success) {
                tripDao.hardDeleteTrip(tripId)
            } else {
                syncQueueDao.insertSyncItem(
                    SyncQueueEntity(
                        id = UUID.randomUUID().toString(),
                        userId = userId,
                        entityType = "TRIP",
                        entityId = tripId,
                        operation = "DELETE"
                    )
                )
            }
        }
        return Resource.Success(Unit)
    }

    override fun countTrips(userId: String): Flow<Int> {
        return tripDao.countUserTrips(userId)
    }

    override suspend fun syncTripsWithCloud(userId: String): Resource<Unit> {
        if (userId == Constants.GUEST_USER_ID) return Resource.Success(Unit)

        return when (val remoteTrips = firestoreManager.fetchCloudTrips(userId)) {
            is Resource.Success -> {
                for (trip in remoteTrips.data) {
                    val tripEntity = TripEntity.fromDomainModel(trip).copy(syncStatus = Constants.SYNC_STATUS_SYNCED)
                    tripDao.insertTrip(tripEntity)

                    tripStopDao.deleteStopsByTripId(trip.id)
                    val stopEntities = trip.stops.map { TripStopEntity.fromDomainModel(it) }
                    tripStopDao.insertTripStops(stopEntities)
                }
                Resource.Success(Unit)
            }
            is Resource.Error -> Resource.Error(remoteTrips.message)
            Resource.Loading -> Resource.Loading
        }
    }
}
