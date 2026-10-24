package com.ceylonexplorer.tourism.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ceylonexplorer.tourism.core.common.Constants
import com.ceylonexplorer.tourism.data.local.dao.DestinationDao
import com.ceylonexplorer.tourism.data.local.dao.FavoriteDao
import com.ceylonexplorer.tourism.data.local.dao.JournalDao
import com.ceylonexplorer.tourism.data.local.dao.SyncQueueDao
import com.ceylonexplorer.tourism.data.local.dao.TripDao
import com.ceylonexplorer.tourism.data.local.dao.TripStopDao
import com.ceylonexplorer.tourism.data.local.entities.DestinationEntity
import com.ceylonexplorer.tourism.data.local.entities.FavoriteEntity
import com.ceylonexplorer.tourism.data.local.entities.JournalEntryEntity
import com.ceylonexplorer.tourism.data.local.entities.SyncQueueEntity
import com.ceylonexplorer.tourism.data.local.entities.TripEntity
import com.ceylonexplorer.tourism.data.local.entities.TripStopEntity

@Database(
    entities = [
        DestinationEntity::class,
        FavoriteEntity::class,
        TripEntity::class,
        TripStopEntity::class,
        JournalEntryEntity::class,
        SyncQueueEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class CeylonExplorerDatabase : RoomDatabase() {

    abstract fun destinationDao(): DestinationDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun tripDao(): TripDao
    abstract fun tripStopDao(): TripStopDao
    abstract fun journalDao(): JournalDao
    abstract fun syncQueueDao(): SyncQueueDao

    companion object {
        @Volatile
        private var INSTANCE: CeylonExplorerDatabase? = null

        // Example migration definition for future schema evolution without data loss
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Future migration instructions
            }
        }

        fun getInstance(context: Context): CeylonExplorerDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CeylonExplorerDatabase::class.java,
                    Constants.DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
