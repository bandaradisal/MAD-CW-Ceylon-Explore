package com.ceylonexplorer.tourism.data.repository

import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.data.remote.api.WeatherNetworkClient
import com.ceylonexplorer.tourism.domain.model.WeatherInfo
import com.ceylonexplorer.tourism.domain.repository.WeatherRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.util.concurrent.ConcurrentHashMap

class WeatherRepositoryImpl : WeatherRepository {

    private val cache = ConcurrentHashMap<String, Pair<Long, WeatherInfo>>()
    private val cacheDurationMs = 10 * 60 * 1000L // 10 minutes

    override fun getWeatherForLocation(latitude: Double, longitude: Double): Flow<Resource<WeatherInfo>> = flow {
        emit(Resource.Loading)

        val cacheKey = "${String.format(java.util.Locale.US, "%.3f", latitude)}_${String.format(java.util.Locale.US, "%.3f", longitude)}"
        val cached = cache[cacheKey]

        if (cached != null && (System.currentTimeMillis() - cached.first) < cacheDurationMs) {
            emit(Resource.Success(cached.second))
            return@flow
        }

        try {
            val response = WeatherNetworkClient.apiService.getCurrentWeather(
                latitude = latitude,
                longitude = longitude,
                currentWeather = true
            )
            val domainModel = response.toDomainModel()
            cache[cacheKey] = Pair(System.currentTimeMillis(), domainModel)
            emit(Resource.Success(domainModel))
        } catch (e: Exception) {
            if (cached != null) {
                // Graceful fallback to cached data if network failed
                emit(Resource.Success(cached.second))
            } else {
                emit(Resource.Error("Could not retrieve live weather: ${e.localizedMessage ?: "Network error"}"))
            }
        }
    }.flowOn(Dispatchers.IO)

    override fun clearCache(): Boolean {
        cache.clear()
        return true
    }
}
