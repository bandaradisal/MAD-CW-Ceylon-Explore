package com.ceylonexplorer.tourism

import android.app.Application
import com.ceylonexplorer.tourism.data.local.SeedDataImporter
import com.ceylonexplorer.tourism.di.AppContainer
import com.ceylonexplorer.tourism.di.DefaultAppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CeylonExplorerApplication : Application() {

    lateinit var appContainer: AppContainer
        private set

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        appContainer = DefaultAppContainer(this)

        // Prepopulate Room database with Sri Lanka destination and facility seed data
        applicationScope.launch {
            SeedDataImporter.seedDestinationsIfEmpty(
                this@CeylonExplorerApplication,
                appContainer.database.destinationDao()
            )
            SeedDataImporter.seedFacilitiesIfEmpty(
                this@CeylonExplorerApplication,
                appContainer.database.facilityDao()
            )
            // Schedule background synchronization worker
            appContainer.syncManager.schedulePeriodicSync()
        }
    }
}
