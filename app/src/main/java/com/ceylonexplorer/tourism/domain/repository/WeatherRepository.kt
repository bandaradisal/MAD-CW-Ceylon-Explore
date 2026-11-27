package com.ceylonexplorer.tourism.domain.repository

import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.domain.model.WeatherInfo
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {
    fun getWeatherForLocation(latitude: Double, longitude: Double): Flow<Resource<WeatherInfo>>
    fun clearCache(): Boolean
}
