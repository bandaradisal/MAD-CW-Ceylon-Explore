package com.ceylonexplorer.tourism.data.repository

import android.util.Log
import androidx.room.withTransaction
import com.ceylonexplorer.tourism.core.common.Constants
import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.data.local.CeylonExplorerDatabase
import com.ceylonexplorer.tourism.data.local.dao.DestinationDao
import com.ceylonexplorer.tourism.data.local.dao.SyncQueueDao
import com.ceylonexplorer.tourism.data.local.dao.TripDao
import com.ceylonexplorer.tourism.data.local.dao.TripStopDao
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
    private val firestoreManager: FirestoreManager,
    private val database: CeylonExplorerDatabase? = null,
    private val syncScheduler: () -> Unit = {}
) : TripRepository {

    companion object {
        private const val TAG = "TripRepositoryImpl"
    }

    private suspend fun <T> runInTransaction(block: suspend () -> T): T {
        return database?.withTransaction { block() } ?: block()
    }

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
        return try {
            val now = System.currentTimeMillis()
            val tripId = if (trip.id.isNotBlank()) trip.id else UUID.randomUUID().toString()

            val entity = TripEntity(
                id = tripId,
                userId = trip.userId,
                title = trip.title,
                description = trip.description,
                startDate = trip.startDate,
                endDate = trip.endDate,
                createdAt = if (trip.createdAt > 0) trip.createdAt else now,
                updatedAt = now,
                syncStatus = if (trip.userId == Constants.GUEST_USER_ID) {
                    Constants.SYNC_STATUS_SYNCED
                } else {
                    Constants.SYNC_STATUS_PENDING_CREATE
                },
                deleted = false
            )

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

            runInTransaction {
                tripDao.insertTrip(entity)
                tripStopDao.deleteStopsByTripId(tripId)
                if (stopEntities.isNotEmpty()) {
                    tripStopDao.insertTripStops(stopEntities)
                }
            }

            Log.d(TAG, "Trip $tripId created locally with status ${entity.syncStatus}")

            // Trigger background sync if authenticated
            if (trip.userId != Constants.GUEST_USER_ID) {
                try {
                    syncScheduler()
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to schedule sync for new trip $tripId", e)
                }
            }

            Resource.Success(tripId)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create trip locally", e)
            Resource.Error(e.localizedMessage ?: "Failed to save trip locally.")
        }
    }

    override suspend fun updateTrip(trip: Trip, stops: List<TripStop>): Resource<Unit> {
        return try {
            val now = System.currentTimeMillis()
            val existing = tripDao.getTripEntityById(trip.id)

            val syncStatus = if (trip.userId == Constants.GUEST_USER_ID) {
                Constants.SYNC_STATUS_SYNCED
            } else if (existing?.syncStatus == Constants.SYNC_STATUS_PENDING_CREATE) {
                Constants.SYNC_STATUS_PENDING_CREATE
            } else {
                Constants.SYNC_STATUS_PENDING_UPDATE
            }

            val entity = TripEntity(
                id = trip.id,
                userId = existing?.userId ?: trip.userId,
                title = trip.title,
                description = trip.description,
                startDate = trip.startDate,
                endDate = trip.endDate,
                createdAt = existing?.createdAt ?: (if (trip.createdAt > 0) trip.createdAt else now),
                updatedAt = now,
                syncStatus = syncStatus,
                deleted = false
            )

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

            runInTransaction {
                tripDao.updateTrip(entity)
                tripStopDao.deleteStopsByTripId(trip.id)
                if (stopEntities.isNotEmpty()) {
                    tripStopDao.insertTripStops(stopEntities)
                }
            }

            Log.d(TAG, "Trip ${trip.id} updated locally with status ${entity.syncStatus}")

            // Trigger background sync if authenticated
            if (trip.userId != Constants.GUEST_USER_ID) {
                try {
                    syncScheduler()
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to schedule sync for updated trip ${trip.id}", e)
                }
            }

            Resource.Success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update trip locally", e)
            Resource.Error(e.localizedMessage ?: "Failed to update trip locally.")
        }
    }

    override suspend fun deleteTrip(tripId: String, userId: String): Resource<Unit> {
        return try {
            if (userId == Constants.GUEST_USER_ID) {
                runInTransaction {
                    tripDao.hardDeleteTrip(tripId)
                    tripStopDao.deleteStopsByTripId(tripId)
                }
            } else {
                val existing = tripDao.getTripEntityById(tripId)
                if (existing?.syncStatus == Constants.SYNC_STATUS_PENDING_CREATE) {
                    // Created offline and never reached cloud: hard delete locally
                    runInTransaction {
                        tripDao.hardDeleteTrip(tripId)
                        tripStopDao.deleteStopsByTripId(tripId)
                    }
                } else {
                    // Soft delete locally and mark for cloud deletion
                    tripDao.softDeleteTrip(tripId)
                    try {
                        syncScheduler()
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed to schedule sync for deleted trip $tripId", e)
                    }
                }
            }
            Resource.Success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete trip locally", e)
            Resource.Error(e.localizedMessage ?: "Failed to delete trip locally.")
        }
    }

    override fun countTrips(userId: String): Flow<Int> {
        return tripDao.countUserTrips(userId)
    }

    override suspend fun syncTripsWithCloud(userId: String): Resource<Unit> {
        if (userId.isBlank() || userId == Constants.GUEST_USER_ID) {
            return Resource.Success(Unit)
        }

        Log.d(TAG, "Starting trip cloud synchronization for user: $userId")
        var hasError = false
        var errorMessage: String? = null

        // 1. Process pending deleted trips first
        try {
            val pendingDeletes = tripDao.getPendingDeletedTripEntities(userId)
            for (delTrip in pendingDeletes) {
                if (delTrip.userId != userId) continue
                Log.d(TAG, "Deleting trip ${delTrip.id} from cloud")
                val delResult = firestoreManager.deleteTripFromCloud(userId, delTrip.id)
                if (delResult is Resource.Success) {
                    runInTransaction {
                        tripDao.hardDeleteTrip(delTrip.id)
                        tripStopDao.deleteStopsByTripId(delTrip.id)
                    }
                    Log.d(TAG, "Trip ${delTrip.id} hard deleted after cloud confirmation")
                } else if (delResult is Resource.Error) {
                    Log.e(TAG, "Cloud delete failed for ${delTrip.id}: ${delResult.message}")
                    hasError = true
                    errorMessage = delResult.message
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception processing pending deleted trips", e)
            hasError = true
            errorMessage = e.localizedMessage
        }

        // 2. Process pending creates and updates
        try {
            val pendingTrips = tripDao.getPendingTripEntities(userId)
            for (pendingTrip in pendingTrips) {
                if (pendingTrip.userId != userId) continue
                Log.d(TAG, "Uploading pending trip ${pendingTrip.id} (status: ${pendingTrip.syncStatus})")
                val stops = tripStopDao.getStopsForTripSync(pendingTrip.id)
                val domainTrip = pendingTrip.toDomainModel().copy(
                    stops = stops.map { it.toDomainModel() }
                )

                val uploadResult = firestoreManager.syncTripToCloud(userId, domainTrip)
                if (uploadResult is Resource.Success) {
                    val updatedRows = tripDao.markTripSyncedIfUnchanged(pendingTrip.id, pendingTrip.updatedAt)
                    if (updatedRows > 0) {
                        Log.d(TAG, "Trip ${pendingTrip.id} marked as SYNCED")
                    } else {
                        Log.w(TAG, "Trip ${pendingTrip.id} was updated locally during upload, keeping pending status")
                    }
                } else if (uploadResult is Resource.Error) {
                    Log.e(TAG, "Failed to upload trip ${pendingTrip.id}: ${uploadResult.message}")
                    hasError = true
                    errorMessage = uploadResult.message
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception processing pending trip uploads", e)
            hasError = true
            errorMessage = e.localizedMessage
        }

        // 3. Download cloud trips and merge into Room safely
        try {
            when (val remoteTripsResult = firestoreManager.fetchCloudTrips(userId)) {
                is Resource.Success -> {
                    val remoteTrips = remoteTripsResult.data
                    runInTransaction {
                        for (remoteTrip in remoteTrips) {
                            val local = tripDao.getTripEntityById(remoteTrip.id)
                            // If local trip has pending changes or was soft-deleted, do not overwrite
                            if (local != null) {
                                if (local.deleted) {
                                    Log.d(TAG, "Skipping cloud trip ${remoteTrip.id} because locally deleted")
                                    continue
                                }
                                if (local.syncStatus in listOf(
                                        Constants.SYNC_STATUS_PENDING_CREATE,
                                        Constants.SYNC_STATUS_PENDING_UPDATE,
                                        Constants.SYNC_STATUS_PENDING_DELETE
                                    )
                                ) {
                                    Log.d(TAG, "Skipping cloud overwrite for locally modified trip ${remoteTrip.id}")
                                    continue
                                }
                                if (local.updatedAt > remoteTrip.updatedAt) {
                                    Log.d(TAG, "Skipping cloud overwrite because local is newer for ${remoteTrip.id}")
                                    continue
                                }
                            }

                            // Safe to insert/update from cloud
                            val entity = TripEntity.fromDomainModel(remoteTrip).copy(
                                syncStatus = Constants.SYNC_STATUS_SYNCED
                            )
                            tripDao.insertTrip(entity)
                            tripStopDao.deleteStopsByTripId(remoteTrip.id)
                            val stopEntities = remoteTrip.stops.map { TripStopEntity.fromDomainModel(it) }
                            if (stopEntities.isNotEmpty()) {
                                tripStopDao.insertTripStops(stopEntities)
                            }
                        }
                    }
                    Log.d(TAG, "Downloaded and merged ${remoteTrips.size} cloud trips")
                }
                is Resource.Error -> {
                    Log.e(TAG, "Failed to fetch cloud trips: ${remoteTripsResult.message}")
                    hasError = true
                    errorMessage = remoteTripsResult.message
                }
                Resource.Loading -> Unit
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception downloading cloud trips", e)
            hasError = true
            errorMessage = e.localizedMessage
        }

        return if (hasError) {
            Resource.Error(errorMessage ?: "Trip cloud synchronization encountered errors")
        } else {
            Resource.Success(Unit)
        }
    }
}

