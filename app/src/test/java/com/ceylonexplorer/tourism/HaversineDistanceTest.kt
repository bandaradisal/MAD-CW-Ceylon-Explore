package com.ceylonexplorer.tourism

import com.ceylonexplorer.tourism.core.location.HaversineDistance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HaversineDistanceTest {

    @Test
    fun calculateDistanceKm_sigiriyaToDambulla_isAccurate() {
        // Sigiriya: 7.9570, 80.7603
        // Dambulla Cave Temple: 7.8567, 80.6483
        val distance = HaversineDistance.calculateDistanceKm(
            lat1 = 7.9570, lon1 = 80.7603,
            lat2 = 7.8567, lon2 = 80.6483
        )

        // Expected straight-line distance is approximately 16.6 km
        assertTrue("Distance should be between 16.0 and 17.0 km", distance in 16.0..17.0)
    }

    @Test
    fun calculateDistanceKm_colomboToKandy_isAccurate() {
        // Colombo: 6.9271, 79.8612
        // Kandy: 7.2936, 80.6413
        val distance = HaversineDistance.calculateDistanceKm(
            lat1 = 6.9271, lon1 = 79.8612,
            lat2 = 7.2936, lon2 = 80.6413
        )

        // Expected straight-line distance is approximately 95-97 km
        assertTrue("Distance should be between 94.0 and 98.0 km", distance in 94.0..98.0)
    }

    @Test
    fun calculateDistanceKm_samePoint_isZero() {
        val distance = HaversineDistance.calculateDistanceKm(
            lat1 = 6.8768, lon1 = 81.0608,
            lat2 = 6.8768, lon2 = 81.0608
        )
        assertEquals(0.0, distance, 0.001)
    }

    @Test
    fun formatStraightLineDistance_underOneKm_showsMeters() {
        val formatted = HaversineDistance.formatStraightLineDistance(0.45)
        assertEquals("450 m (straight-line)", formatted)
    }

    @Test
    fun formatStraightLineDistance_overOneKm_showsKilometers() {
        val formatted = HaversineDistance.formatStraightLineDistance(16.58)
        assertEquals("16.6 km (straight-line)", formatted)
    }

    @Test
    fun formatStraightLineDistance_null_showsUnknown() {
        val formatted = HaversineDistance.formatStraightLineDistance(null)
        assertEquals("Distance unknown", formatted)
    }
}
