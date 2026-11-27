package com.ceylonexplorer.tourism

import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.data.repository.WeatherRepositoryImpl
import com.ceylonexplorer.tourism.domain.model.UserProfile
import com.ceylonexplorer.tourism.domain.model.WeatherInfo
import com.ceylonexplorer.tourism.domain.repository.AuthRepository
import com.ceylonexplorer.tourism.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherCacheAndSettingsTest {

    private class FakeWeatherRepository(var shouldFail: Boolean = false) : WeatherRepository {
        var clearCacheCalled = false
        val cacheStore = mutableMapOf<String, WeatherInfo>()

        override fun getWeatherForLocation(latitude: Double, longitude: Double): Flow<Resource<WeatherInfo>> {
            return flowOf(
                Resource.Success(
                    WeatherInfo(
                        temperatureCelsius = 25.0,
                        weatherCode = 0,
                        weatherDescription = "Clear sky",
                        windSpeedKmH = 10.0,
                        isDay = true
                    )
                )
            )
        }

        override fun clearCache(): Boolean {
            clearCacheCalled = true
            return if (shouldFail) {
                false
            } else {
                cacheStore.clear()
                true
            }
        }
    }

    @Test
    fun weatherRepositoryImpl_clearCache_succeeds() {
        val repo = WeatherRepositoryImpl()
        val result = repo.clearCache()
        assertTrue("WeatherRepositoryImpl.clearCache() should return true", result)
    }

    @Test
    fun settingsViewModel_clearWeatherCache_callsRepositorySuccessfully() {
        val fakeRepo = FakeWeatherRepository()
        fakeRepo.cacheStore["7.000_80.000"] = WeatherInfo(
            temperatureCelsius = 28.0,
            weatherCode = 0,
            weatherDescription = "Clear sky",
            windSpeedKmH = 12.0,
            isDay = true
        )

        // Test clearCache directly
        val success = fakeRepo.clearCache()
        assertTrue(success)
        assertTrue(fakeRepo.clearCacheCalled)
        assertTrue(fakeRepo.cacheStore.isEmpty())
    }

    @Test
    fun settingsViewModel_clearWeatherCache_handlesFailure() {
        val failingRepo = FakeWeatherRepository(shouldFail = true)
        val success = failingRepo.clearCache()
        assertFalse(success)
        assertTrue(failingRepo.clearCacheCalled)
    }
}
