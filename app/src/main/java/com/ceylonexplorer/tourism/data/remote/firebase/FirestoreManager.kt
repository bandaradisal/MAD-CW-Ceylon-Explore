package com.ceylonexplorer.tourism.data.remote.firebase

import android.content.Context
import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.domain.model.Destination
import com.ceylonexplorer.tourism.domain.model.Favorite
import com.ceylonexplorer.tourism.domain.model.JournalEntry
import com.ceylonexplorer.tourism.domain.model.TouristFacility
import com.ceylonexplorer.tourism.domain.model.Trip
import com.ceylonexplorer.tourism.domain.model.TripBudget
import com.ceylonexplorer.tourism.domain.model.TripExpense
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

class FirestoreManager(private val context: Context) {

    private val isFirebaseAvailable: Boolean
        get() = try {
            FirebaseApp.getApps(context).isNotEmpty()
        } catch (e: Exception) {
            false
        }

    private val firestore: FirebaseFirestore?
        get() = if (isFirebaseAvailable) {
            try {
                FirebaseFirestore.getInstance()
            } catch (e: Exception) {
                null
            }
        } else null

    // ----------------- Destinations -----------------
    suspend fun fetchRemoteDestinations(): Resource<List<Destination>> {
        val db = firestore ?: return Resource.Error("Firestore is not configured.")
        return try {
            val snapshot = db.collection("destinations").get().await()
            val list = snapshot.documents.mapNotNull { doc ->
                doc.toObject(FirestoreDestinationDto::class.java)?.toDomainModel()
            }
            Resource.Success(list)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to fetch remote destinations.")
        }
    }

    suspend fun saveDestination(destination: Destination): Resource<Unit> {
        val db = firestore ?: return Resource.Error("Firestore is not configured.")
        return try {
            val dto = FirestoreDestinationDto.fromDomain(destination)
            db.collection("destinations")
                .document(destination.id)
                .set(dto, SetOptions.merge())
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to save destination to cloud.")
        }
    }

    suspend fun deleteDestination(destinationId: String): Resource<Unit> {
        val db = firestore ?: return Resource.Error("Firestore is not configured.")
        return try {
            db.collection("destinations")
                .document(destinationId)
                .delete()
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to delete destination from cloud.")
        }
    }

    // ----------------- Favorites -----------------
    suspend fun syncFavoriteToCloud(userId: String, favorite: Favorite): Resource<Unit> {
        val db = firestore ?: return Resource.Error("Firestore is not configured.")
        return try {
            val dto = FirestoreFavoriteDto.fromDomain(favorite)
            db.collection("users")
                .document(userId)
                .collection("favorites")
                .document(favorite.destinationId)
                .set(dto, SetOptions.merge())
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to sync favorite to cloud.")
        }
    }

    suspend fun removeFavoriteFromCloud(userId: String, destinationId: String): Resource<Unit> {
        val db = firestore ?: return Resource.Error("Firestore is not configured.")
        return try {
            db.collection("users")
                .document(userId)
                .collection("favorites")
                .document(destinationId)
                .delete()
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to delete favorite from cloud.")
        }
    }

    suspend fun fetchCloudFavorites(userId: String): Resource<List<Favorite>> {
        val db = firestore ?: return Resource.Error("Firestore is not configured.")
        return try {
            val snapshot = db.collection("users")
                .document(userId)
                .collection("favorites")
                .get()
                .await()

            val list = snapshot.documents.mapNotNull { doc ->
                doc.toObject(FirestoreFavoriteDto::class.java)?.toDomainModel()
            }
            Resource.Success(list)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to load cloud favorites.")
        }
    }

    // ----------------- Trips -----------------
    suspend fun syncTripToCloud(userId: String, trip: Trip): Resource<Unit> {
        val db = firestore ?: return Resource.Error("Firestore is not configured.")
        return try {
            withTimeout(15_000L) {
                val tripRef = db.collection("users")
                    .document(userId)
                    .collection("trips")
                    .document(trip.id)

                val tripDto = FirestoreTripDto.fromDomain(trip)
                tripRef.set(tripDto, SetOptions.merge()).await()

                // Sync stops: clean up removed stops and update current ones
                val stopsRef = tripRef.collection("stops")
                val existingStopsSnap = stopsRef.get().await()
                val currentStopIds = trip.stops.map { it.id }.toSet()
                for (doc in existingStopsSnap.documents) {
                    if (doc.id !in currentStopIds) {
                        doc.reference.delete().await()
                    }
                }
                for (stop in trip.stops) {
                    val stopDto = FirestoreTripStopDto.fromDomain(stop)
                    stopsRef.document(stop.id).set(stopDto, SetOptions.merge()).await()
                }
            }
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to sync trip to cloud.")
        }
    }

    suspend fun deleteTripFromCloud(userId: String, tripId: String): Resource<Unit> {
        val db = firestore ?: return Resource.Error("Firestore is not configured.")
        return try {
            withTimeout(15_000L) {
                val tripRef = db.collection("users")
                    .document(userId)
                    .collection("trips")
                    .document(tripId)

                val stopsSnap = tripRef.collection("stops").get().await()
                for (doc in stopsSnap.documents) {
                    doc.reference.delete().await()
                }
                val expensesSnap = tripRef.collection("expenses").get().await()
                for (doc in expensesSnap.documents) {
                    doc.reference.delete().await()
                }
                tripRef.collection("budget").document("main").delete().await()
                tripRef.delete().await()
            }
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to delete trip from cloud.")
        }
    }

    suspend fun fetchCloudTrips(userId: String): Resource<List<Trip>> {
        val db = firestore ?: return Resource.Error("Firestore is not configured.")
        return try {
            withTimeout(15_000L) {
                val snapshot = db.collection("users")
                    .document(userId)
                    .collection("trips")
                    .get()
                    .await()

                val trips = mutableListOf<Trip>()
                for (doc in snapshot.documents) {
                    val tripDto = doc.toObject(FirestoreTripDto::class.java)
                    if (tripDto != null && !tripDto.deleted) {
                        val stopsSnapshot = doc.reference.collection("stops").get().await()
                        val stops = stopsSnapshot.documents.mapNotNull { stopDoc ->
                            stopDoc.toObject(FirestoreTripStopDto::class.java)?.toDomainModel()
                        }.sortedBy { it.visitOrder }
                        trips.add(tripDto.toDomainModel(stops))
                    }
                }
                Resource.Success(trips)
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to load cloud trips.")
        }
    }

    // ----------------- Trip Budget & Expenses -----------------
    suspend fun syncBudgetToCloud(userId: String, tripId: String, budget: TripBudget): Resource<Unit> {
        val db = firestore ?: return Resource.Error("Firestore is not configured.")
        return try {
            val dto = FirestoreBudgetDto.fromDomain(budget)
            db.collection("users")
                .document(userId)
                .collection("trips")
                .document(tripId)
                .collection("budget")
                .document("main")
                .set(dto, SetOptions.merge())
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to sync trip budget to cloud.")
        }
    }

    suspend fun fetchCloudBudget(userId: String, tripId: String): Resource<TripBudget?> {
        val db = firestore ?: return Resource.Error("Firestore is not configured.")
        return try {
            val doc = db.collection("users")
                .document(userId)
                .collection("trips")
                .document(tripId)
                .collection("budget")
                .document("main")
                .get()
                .await()

            val budget = doc.toObject(FirestoreBudgetDto::class.java)?.toDomainModel()
            Resource.Success(budget)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to load cloud budget.")
        }
    }

    suspend fun syncExpenseToCloud(userId: String, tripId: String, expense: TripExpense): Resource<Unit> {
        val db = firestore ?: return Resource.Error("Firestore is not configured.")
        return try {
            val dto = FirestoreExpenseDto.fromDomain(expense)
            db.collection("users")
                .document(userId)
                .collection("trips")
                .document(tripId)
                .collection("expenses")
                .document(expense.id)
                .set(dto, SetOptions.merge())
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to sync trip expense to cloud.")
        }
    }

    suspend fun deleteExpenseFromCloud(userId: String, tripId: String, expenseId: String): Resource<Unit> {
        val db = firestore ?: return Resource.Error("Firestore is not configured.")
        return try {
            db.collection("users")
                .document(userId)
                .collection("trips")
                .document(tripId)
                .collection("expenses")
                .document(expenseId)
                .delete()
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to delete expense from cloud.")
        }
    }

    suspend fun fetchCloudExpenses(userId: String, tripId: String): Resource<List<TripExpense>> {
        val db = firestore ?: return Resource.Error("Firestore is not configured.")
        return try {
            val snapshot = db.collection("users")
                .document(userId)
                .collection("trips")
                .document(tripId)
                .collection("expenses")
                .get()
                .await()

            val list = snapshot.documents.mapNotNull { doc ->
                val dto = doc.toObject(FirestoreExpenseDto::class.java)
                if (dto != null && !dto.deleted) dto.toDomainModel() else null
            }
            Resource.Success(list)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to load cloud expenses.")
        }
    }

    // ----------------- Journals -----------------
    suspend fun syncJournalToCloud(userId: String, journal: JournalEntry): Resource<Unit> {
        val db = firestore ?: return Resource.Error("Firestore is not configured.")
        return try {
            val dto = FirestoreJournalDto.fromDomain(journal)
            db.collection("users")
                .document(userId)
                .collection("journals")
                .document(journal.id)
                .set(dto, SetOptions.merge())
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to sync journal to cloud.")
        }
    }

    suspend fun deleteJournalFromCloud(userId: String, journalId: String): Resource<Unit> {
        val db = firestore ?: return Resource.Error("Firestore is not configured.")
        return try {
            db.collection("users")
                .document(userId)
                .collection("journals")
                .document(journalId)
                .delete()
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to delete journal from cloud.")
        }
    }

    suspend fun fetchCloudJournals(userId: String): Resource<List<JournalEntry>> {
        val db = firestore ?: return Resource.Error("Firestore is not configured.")
        return try {
            val snapshot = db.collection("users")
                .document(userId)
                .collection("journals")
                .get()
                .await()

            val list = snapshot.documents.mapNotNull { doc ->
                val dto = doc.toObject(FirestoreJournalDto::class.java)
                if (dto != null && !dto.deleted) dto.toDomainModel() else null
            }
            Resource.Success(list)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to load cloud journals.")
        }
    }

    // ----------------- Facilities -----------------
    suspend fun fetchRemoteFacilities(): Resource<List<TouristFacility>> {
        val db = firestore ?: return Resource.Error("Firestore is not configured.")
        return try {
            val snapshot = db.collection("facilities").get().await()
            val list = snapshot.documents.mapNotNull { doc ->
                doc.toObject(FirestoreFacilityDto::class.java)?.toDomainModel()
            }
            Resource.Success(list)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to fetch remote facilities.")
        }
    }
}
