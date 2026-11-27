package com.ceylonexplorer.tourism.data.local

import android.content.Context
import com.ceylonexplorer.tourism.data.local.dao.DestinationDao
import com.ceylonexplorer.tourism.data.local.dao.FacilityDao
import com.ceylonexplorer.tourism.data.local.entities.DestinationEntity
import com.ceylonexplorer.tourism.data.local.entities.TouristFacilityEntity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStreamReader

data class SeedDestinationDto(
    val id: String,
    val name: String,
    val district: String,
    val province: String,
    val category: String,
    val description: String,
    val highlights: List<String>,
    val latitude: Double,
    val longitude: Double,
    val imageReference: String,
    val featured: Boolean
)

data class SeedFacilityDto(
    val id: String,
    val destinationId: String?,
    val name: String,
    val category: String,
    val subCategory: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val contactNumber: String,
    val openingHours: String,
    val isEmergencyService: Boolean,
    val rating: Double,
    val priceRange: String,
    val websiteUrl: String,
    val verified: Boolean
)

object SeedDataImporter {

    suspend fun seedDestinationsIfEmpty(context: Context, destinationDao: DestinationDao) {
        withContext(Dispatchers.IO) {
            try {
                val currentCount = destinationDao.countDestinations()
                if (currentCount > 0) {
                    return@withContext
                }

                val assetManager = context.assets
                val inputStream = assetManager.open("seed/destinations.json")
                val reader = InputStreamReader(inputStream)
                val type = object : TypeToken<List<SeedDestinationDto>>() {}.type
                val seedList: List<SeedDestinationDto> = Gson().fromJson(reader, type)
                reader.close()

                val now = System.currentTimeMillis()
                val entities = seedList.map { dto ->
                    DestinationEntity(
                        id = dto.id,
                        name = dto.name,
                        district = dto.district,
                        province = dto.province,
                        category = dto.category,
                        description = dto.description,
                        highlights = dto.highlights.joinToString("||"),
                        latitude = dto.latitude,
                        longitude = dto.longitude,
                        imageReference = dto.imageReference,
                        featured = dto.featured,
                        createdAt = now,
                        updatedAt = now,
                        isPublished = true,
                        entryFee = "",
                        openingHours = ""
                    )
                }

                destinationDao.insertDestinations(entities)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun seedFacilitiesIfEmpty(context: Context, facilityDao: FacilityDao) {
        withContext(Dispatchers.IO) {
            try {
                val currentCount = facilityDao.countFacilities()
                if (currentCount > 0) {
                    return@withContext
                }

                val assetManager = context.assets
                val inputStream = assetManager.open("seed/facilities.json")
                val reader = InputStreamReader(inputStream)
                val type = object : TypeToken<List<SeedFacilityDto>>() {}.type
                val seedList: List<SeedFacilityDto> = Gson().fromJson(reader, type)
                reader.close()

                val now = System.currentTimeMillis()
                val entities = seedList.map { dto ->
                    TouristFacilityEntity(
                        id = dto.id,
                        destinationId = dto.destinationId,
                        name = dto.name,
                        category = dto.category,
                        subCategory = dto.subCategory,
                        description = dto.description,
                        latitude = dto.latitude,
                        longitude = dto.longitude,
                        address = dto.address,
                        contactNumber = dto.contactNumber,
                        openingHours = dto.openingHours,
                        isEmergencyService = dto.isEmergencyService,
                        rating = dto.rating,
                        priceRange = dto.priceRange,
                        websiteUrl = dto.websiteUrl,
                        verified = dto.verified,
                        createdAt = now,
                        updatedAt = now
                    )
                }

                facilityDao.insertFacilities(entities)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
