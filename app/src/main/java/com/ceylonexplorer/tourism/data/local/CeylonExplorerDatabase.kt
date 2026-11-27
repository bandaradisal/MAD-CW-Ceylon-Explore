package com.ceylonexplorer.tourism.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ceylonexplorer.tourism.core.common.Constants
import com.ceylonexplorer.tourism.data.local.dao.BudgetDao
import com.ceylonexplorer.tourism.data.local.dao.DestinationDao
import com.ceylonexplorer.tourism.data.local.dao.FacilityDao
import com.ceylonexplorer.tourism.data.local.dao.FavoriteDao
import com.ceylonexplorer.tourism.data.local.dao.JournalDao
import com.ceylonexplorer.tourism.data.local.dao.SyncQueueDao
import com.ceylonexplorer.tourism.data.local.dao.TripDao
import com.ceylonexplorer.tourism.data.local.dao.TripStopDao
import com.ceylonexplorer.tourism.data.local.entities.DestinationEntity
import com.ceylonexplorer.tourism.data.local.entities.FavoriteEntity
import com.ceylonexplorer.tourism.data.local.entities.JournalEntryEntity
import com.ceylonexplorer.tourism.data.local.entities.SyncQueueEntity
import com.ceylonexplorer.tourism.data.local.entities.TouristFacilityEntity
import com.ceylonexplorer.tourism.data.local.entities.TripBudgetEntity
import com.ceylonexplorer.tourism.data.local.entities.TripEntity
import com.ceylonexplorer.tourism.data.local.entities.TripExpenseEntity
import com.ceylonexplorer.tourism.data.local.entities.TripStopEntity

@Database(
    entities = [
        DestinationEntity::class,
        FavoriteEntity::class,
        TripEntity::class,
        TripStopEntity::class,
        JournalEntryEntity::class,
        SyncQueueEntity::class,
        TripBudgetEntity::class,
        TripExpenseEntity::class,
        TouristFacilityEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class CeylonExplorerDatabase : RoomDatabase() {

    abstract fun destinationDao(): DestinationDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun tripDao(): TripDao
    abstract fun tripStopDao(): TripStopDao
    abstract fun journalDao(): JournalDao
    abstract fun syncQueueDao(): SyncQueueDao
    abstract fun budgetDao(): BudgetDao
    abstract fun facilityDao(): FacilityDao

    companion object {
        @Volatile
        private var INSTANCE: CeylonExplorerDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 1. Extend destinations table with publishing and operating detail columns
                db.execSQL("ALTER TABLE destinations ADD COLUMN isPublished INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE destinations ADD COLUMN entryFee TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE destinations ADD COLUMN openingHours TEXT NOT NULL DEFAULT ''")

                // 2. Create trip_budgets table
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `trip_budgets` (
                        `tripId` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `totalBudgetMinor` INTEGER NOT NULL,
                        `currencyCode` TEXT NOT NULL,
                        `numberOfTravellers` INTEGER NOT NULL,
                        `notes` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        `syncStatus` TEXT NOT NULL,
                        PRIMARY KEY(`tripId`),
                        FOREIGN KEY(`tripId`) REFERENCES `trips`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_trip_budgets_tripId` ON `trip_budgets` (`tripId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_trip_budgets_userId` ON `trip_budgets` (`userId`)")

                // 3. Create trip_expenses table
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `trip_expenses` (
                        `id` TEXT NOT NULL,
                        `tripId` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `destinationId` TEXT,
                        `destinationName` TEXT,
                        `title` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `amountMinor` INTEGER NOT NULL,
                        `currencyCode` TEXT NOT NULL,
                        `expenseDate` INTEGER NOT NULL,
                        `notes` TEXT NOT NULL,
                        `receiptUri` TEXT,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        `syncStatus` TEXT NOT NULL,
                        `deleted` INTEGER NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`tripId`) REFERENCES `trips`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_trip_expenses_tripId` ON `trip_expenses` (`tripId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_trip_expenses_userId` ON `trip_expenses` (`userId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_trip_expenses_category` ON `trip_expenses` (`category`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_trip_expenses_deleted` ON `trip_expenses` (`deleted`)")

                // 4. Create tourist_facilities table
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `tourist_facilities` (
                        `id` TEXT NOT NULL,
                        `destinationId` TEXT,
                        `name` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `subCategory` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `latitude` REAL NOT NULL,
                        `longitude` REAL NOT NULL,
                        `address` TEXT NOT NULL,
                        `contactNumber` TEXT NOT NULL,
                        `openingHours` TEXT NOT NULL,
                        `isEmergencyService` INTEGER NOT NULL,
                        `rating` REAL NOT NULL,
                        `priceRange` TEXT NOT NULL,
                        `websiteUrl` TEXT NOT NULL,
                        `verified` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_tourist_facilities_destinationId` ON `tourist_facilities` (`destinationId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_tourist_facilities_category` ON `tourist_facilities` (`category`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_tourist_facilities_isEmergencyService` ON `tourist_facilities` (`isEmergencyService`)")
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
