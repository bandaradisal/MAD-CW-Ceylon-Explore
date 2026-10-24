package com.ceylonexplorer.tourism.core.location

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object HaversineDistance {
    private const val EARTH_RADIUS_KM = 6371.0

    /**
     * Calculates the great-circle distance between two points on Earth using the Haversine formula.
     * Returns the straight-line distance in kilometers.
     */
    fun calculateDistanceKm(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)

        val rLat1 = Math.toRadians(lat1)
        val rLat2 = Math.toRadians(lat2)

        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(rLat1) * cos(rLat2) *
                sin(dLon / 2) * sin(dLon / 2)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return EARTH_RADIUS_KM * c
    }

    /**
     * Formats distance into a clean user-facing string (e.g. "4.2 km (straight-line)").
     */
    fun formatStraightLineDistance(distanceKm: Double?): String {
        if (distanceKm == null || distanceKm < 0) return "Distance unknown"
        return if (distanceKm < 1.0) {
            val meters = (distanceKm * 1000).toInt()
            "$meters m (straight-line)"
        } else {
            String.format(java.util.Locale.US, "%.1f km (straight-line)", distanceKm)
        }
    }
}
