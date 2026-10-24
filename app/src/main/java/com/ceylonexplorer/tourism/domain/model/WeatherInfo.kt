package com.ceylonexplorer.tourism.domain.model

data class WeatherInfo(
    val temperatureCelsius: Double,
    val weatherCode: Int,
    val weatherDescription: String,
    val windSpeedKmH: Double,
    val isDay: Boolean = true,
    val relativeHumidity: Int? = null,
    val lastUpdated: Long = System.currentTimeMillis()
) {
    companion object {
        fun descriptionFromWmoCode(code: Int): String {
            return when (code) {
                0 -> "Clear sky"
                1 -> "Mainly clear"
                2 -> "Partly cloudy"
                3 -> "Overcast"
                45, 48 -> "Foggy"
                51, 53, 55 -> "Drizzle"
                61, 63 -> "Moderate rain"
                65 -> "Heavy rain"
                71, 73, 75 -> "Snow fall"
                80, 81, 82 -> "Rain showers"
                95 -> "Thunderstorm"
                96, 99 -> "Thunderstorm with hail"
                else -> "Fair weather"
            }
        }
    }
}
