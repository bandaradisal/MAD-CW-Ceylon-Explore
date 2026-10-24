package com.ceylonexplorer.tourism.data.remote.dto

import com.ceylonexplorer.tourism.domain.model.WeatherInfo
import com.google.gson.annotations.SerializedName

data class WeatherResponseDto(
    @SerializedName("latitude")
    val latitude: Double,
    @SerializedName("longitude")
    val longitude: Double,
    @SerializedName("current_weather")
    val currentWeather: CurrentWeatherDto?
) {
    fun toDomainModel(): WeatherInfo {
        val weather = currentWeather ?: return WeatherInfo(
            temperatureCelsius = 28.0,
            weatherCode = 1,
            weatherDescription = "Fair weather",
            windSpeedKmH = 12.0,
            isDay = true
        )

        return WeatherInfo(
            temperatureCelsius = weather.temperature,
            weatherCode = weather.weathercode,
            weatherDescription = WeatherInfo.descriptionFromWmoCode(weather.weathercode),
            windSpeedKmH = weather.windspeed,
            isDay = weather.isDay == 1
        )
    }
}

data class CurrentWeatherDto(
    @SerializedName("temperature")
    val temperature: Double,
    @SerializedName("windspeed")
    val windspeed: Double,
    @SerializedName("weathercode")
    val weathercode: Int,
    @SerializedName("is_day")
    val isDay: Int,
    @SerializedName("time")
    val time: String
)
