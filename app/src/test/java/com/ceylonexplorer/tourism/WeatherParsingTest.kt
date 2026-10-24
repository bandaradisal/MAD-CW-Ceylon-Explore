package com.ceylonexplorer.tourism

import com.ceylonexplorer.tourism.data.remote.dto.CurrentWeatherDto
import com.ceylonexplorer.tourism.data.remote.dto.WeatherResponseDto
import com.ceylonexplorer.tourism.domain.model.WeatherInfo
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherParsingTest {

    @Test
    fun parseWeatherJson_validPayload_createsCorrectDomainModel() {
        val json = """
            {
                "latitude": 7.957,
                "longitude": 80.760,
                "current_weather": {
                    "temperature": 29.4,
                    "windspeed": 14.2,
                    "weathercode": 1,
                    "is_day": 1,
                    "time": "2026-10-25T12:00"
                }
            }
        """.trimIndent()

        val dto = Gson().fromJson(json, WeatherResponseDto::class.java)
        assertEquals(7.957, dto.latitude, 0.001)
        assertEquals(80.760, dto.longitude, 0.001)
        assertEquals(29.4, dto.currentWeather?.temperature ?: 0.0, 0.01)

        val domain = dto.toDomainModel()
        assertEquals(29.4, domain.temperatureCelsius, 0.01)
        assertEquals(1, domain.weatherCode)
        assertEquals("Mainly clear", domain.weatherDescription)
        assertTrue(domain.isDay)
    }

    @Test
    fun wmoCodeTranslation_allCategories_mappedCorrectly() {
        assertEquals("Clear sky", WeatherInfo.descriptionFromWmoCode(0))
        assertEquals("Mainly clear", WeatherInfo.descriptionFromWmoCode(1))
        assertEquals("Partly cloudy", WeatherInfo.descriptionFromWmoCode(2))
        assertEquals("Overcast", WeatherInfo.descriptionFromWmoCode(3))
        assertEquals("Foggy", WeatherInfo.descriptionFromWmoCode(45))
        assertEquals("Drizzle", WeatherInfo.descriptionFromWmoCode(51))
        assertEquals("Moderate rain", WeatherInfo.descriptionFromWmoCode(61))
        assertEquals("Heavy rain", WeatherInfo.descriptionFromWmoCode(65))
        assertEquals("Thunderstorm", WeatherInfo.descriptionFromWmoCode(95))
    }
}
