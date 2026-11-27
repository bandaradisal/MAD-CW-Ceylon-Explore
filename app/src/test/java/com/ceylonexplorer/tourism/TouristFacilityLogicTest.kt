package com.ceylonexplorer.tourism

import com.ceylonexplorer.tourism.core.location.HaversineDistance
import com.ceylonexplorer.tourism.domain.model.FacilityCategory
import com.ceylonexplorer.tourism.domain.model.TouristFacility
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TouristFacilityLogicTest {

    @Test
    fun emergencyFacilities_filtersCorrectly() {
        val list = listOf(
            TouristFacility(
                id = "fac_1",
                name = "1990 Suwa Seriya",
                category = FacilityCategory.HEALTHCARE_EMERGENCY,
                subCategory = "Ambulance",
                description = "",
                latitude = 6.9271,
                longitude = 79.8612,
                address = "",
                contactNumber = "1990",
                openingHours = "24/7",
                isEmergencyService = true
            ),
            TouristFacility(
                id = "fac_2",
                name = "Heritance Kandalama",
                category = FacilityCategory.ACCOMMODATION,
                subCategory = "Resort",
                description = "",
                latitude = 7.8744,
                longitude = 80.7094,
                address = "",
                contactNumber = "",
                openingHours = "24/7",
                isEmergencyService = false
            )
        )

        val emergencyOnly = list.filter { it.isEmergencyService }
        assertEquals(1, emergencyOnly.size)
        assertEquals("1990 Suwa Seriya", emergencyOnly.first().name)
    }

    @Test
    fun facilityDistanceCalculation_sortsClosestFacilitiesFirst() {
        // Sigiriya coordinates
        val sigiriyaLat = 7.9570
        val sigiriyaLon = 80.7603

        // Facility near Sigiriya (Hotel Sigiriya ~1.1km)
        val hotelSigiriyaLat = 7.9525
        val hotelSigiriyaLon = 80.7550
        val dist1 = HaversineDistance.calculateDistanceKm(sigiriyaLat, sigiriyaLon, hotelSigiriyaLat, hotelSigiriyaLon)

        // Facility in Kandy (~75km)
        val kandyHospitalLat = 7.2882
        val kandyHospitalLon = 80.6293
        val dist2 = HaversineDistance.calculateDistanceKm(sigiriyaLat, sigiriyaLon, kandyHospitalLat, kandyHospitalLon)

        assertTrue("Hotel Sigiriya must be closer than Kandy Hospital", dist1 < dist2)
        assertTrue("Distance to Hotel Sigiriya should be less than 5km", dist1 < 5.0)
    }

    @Test
    fun facilityCategory_fromString_fallsBackToAllWhenUnknown() {
        val cat = FacilityCategory.fromString("UNKNOWN_SERVICE")
        assertEquals(FacilityCategory.ALL, cat)

        val valid = FacilityCategory.fromString("ACCOMMODATION")
        assertEquals(FacilityCategory.ACCOMMODATION, valid)
    }
}
