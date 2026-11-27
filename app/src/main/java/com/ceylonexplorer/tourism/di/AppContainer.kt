package com.ceylonexplorer.tourism.di

import android.content.Context
import com.ceylonexplorer.tourism.core.location.DefaultLocationClient
import com.ceylonexplorer.tourism.core.location.LocationClient
import com.ceylonexplorer.tourism.core.network.NetworkMonitor
import com.ceylonexplorer.tourism.data.local.CeylonExplorerDatabase
import com.ceylonexplorer.tourism.data.local.DataStorePreferences
import com.ceylonexplorer.tourism.data.remote.firebase.FirebaseAuthManager
import com.ceylonexplorer.tourism.data.remote.firebase.FirebaseStorageManager
import com.ceylonexplorer.tourism.data.remote.firebase.FirestoreManager
import com.ceylonexplorer.tourism.data.repository.AuthRepositoryImpl
import com.ceylonexplorer.tourism.data.repository.BudgetRepositoryImpl
import com.ceylonexplorer.tourism.data.repository.DestinationRepositoryImpl
import com.ceylonexplorer.tourism.data.repository.FacilityRepositoryImpl
import com.ceylonexplorer.tourism.data.repository.FavoriteRepositoryImpl
import com.ceylonexplorer.tourism.data.repository.JournalRepositoryImpl
import com.ceylonexplorer.tourism.data.repository.TripRepositoryImpl
import com.ceylonexplorer.tourism.data.repository.WeatherRepositoryImpl
import com.ceylonexplorer.tourism.data.sync.SyncManager
import com.ceylonexplorer.tourism.domain.repository.AuthRepository
import com.ceylonexplorer.tourism.domain.repository.BudgetRepository
import com.ceylonexplorer.tourism.domain.repository.DestinationRepository
import com.ceylonexplorer.tourism.domain.repository.FacilityRepository
import com.ceylonexplorer.tourism.domain.repository.FavoriteRepository
import com.ceylonexplorer.tourism.domain.repository.JournalRepository
import com.ceylonexplorer.tourism.domain.repository.TripRepository
import com.ceylonexplorer.tourism.domain.repository.WeatherRepository

interface AppContainer {
    val context: Context
    val database: CeylonExplorerDatabase
    val preferences: DataStorePreferences
    val locationClient: LocationClient
    val networkMonitor: NetworkMonitor
    val destinationRepository: DestinationRepository
    val favoriteRepository: FavoriteRepository
    val tripRepository: TripRepository
    val journalRepository: JournalRepository
    val weatherRepository: WeatherRepository
    val authRepository: AuthRepository
    val budgetRepository: BudgetRepository
    val facilityRepository: FacilityRepository
    val syncManager: SyncManager
}

class DefaultAppContainer(override val context: Context) : AppContainer {

    override val database: CeylonExplorerDatabase by lazy {
        CeylonExplorerDatabase.getInstance(context)
    }

    override val preferences: DataStorePreferences by lazy {
        DataStorePreferences(context)
    }

    override val locationClient: LocationClient by lazy {
        DefaultLocationClient(context)
    }

    override val networkMonitor: NetworkMonitor by lazy {
        NetworkMonitor(context)
    }

    private val authManager: FirebaseAuthManager by lazy {
        FirebaseAuthManager(context)
    }

    private val firestoreManager: FirestoreManager by lazy {
        FirestoreManager(context)
    }

    private val storageManager: FirebaseStorageManager by lazy {
        FirebaseStorageManager(context)
    }

    override val destinationRepository: DestinationRepository by lazy {
        DestinationRepositoryImpl(
            destinationDao = database.destinationDao(),
            favoriteDao = database.favoriteDao(),
            firestoreManager = firestoreManager
        )
    }

    override val favoriteRepository: FavoriteRepository by lazy {
        FavoriteRepositoryImpl(
            favoriteDao = database.favoriteDao(),
            syncQueueDao = database.syncQueueDao(),
            firestoreManager = firestoreManager
        )
    }

    override val tripRepository: TripRepository by lazy {
        TripRepositoryImpl(
            tripDao = database.tripDao(),
            tripStopDao = database.tripStopDao(),
            destinationDao = database.destinationDao(),
            syncQueueDao = database.syncQueueDao(),
            firestoreManager = firestoreManager,
            database = database,
            syncScheduler = { syncManager.scheduleImmediateSync() }
        )
    }

    override val journalRepository: JournalRepository by lazy {
        JournalRepositoryImpl(
            context = context,
            journalDao = database.journalDao(),
            destinationDao = database.destinationDao(),
            syncQueueDao = database.syncQueueDao(),
            firestoreManager = firestoreManager,
            storageManager = storageManager
        )
    }

    override val weatherRepository: WeatherRepository by lazy {
        WeatherRepositoryImpl()
    }

    override val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(
            authManager = authManager,
            preferences = preferences
        )
    }

    override val budgetRepository: BudgetRepository by lazy {
        BudgetRepositoryImpl(
            budgetDao = database.budgetDao(),
            tripDao = database.tripDao(),
            destinationDao = database.destinationDao(),
            firestoreManager = firestoreManager,
            syncScheduler = { syncManager.scheduleImmediateSync() }
        )
    }

    override val facilityRepository: FacilityRepository by lazy {
        FacilityRepositoryImpl(
            facilityDao = database.facilityDao(),
            firestoreManager = firestoreManager
        )
    }

    override val syncManager: SyncManager by lazy {
        SyncManager(
            context = context,
            destinationRepository = destinationRepository,
            favoriteRepository = favoriteRepository,
            tripRepository = tripRepository,
            journalRepository = journalRepository,
            budgetRepository = budgetRepository,
            facilityRepository = facilityRepository
        )
    }
}
