package com.ceylonexplorer.tourism.data.local

import android.content.Context
import com.ceylonexplorer.tourism.data.local.dao.DestinationDao
import com.ceylonexplorer.tourism.data.local.entities.DestinationEntity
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
                        updatedAt = now
                    )
                }

                destinationDao.insertDestinations(entities)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
