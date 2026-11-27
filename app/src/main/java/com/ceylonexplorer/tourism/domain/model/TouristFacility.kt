package com.ceylonexplorer.tourism.domain.model

enum class FacilityCategory(val displayName: String, val iconKey: String) {
    ALL("All Services", "apps"),
    ACCOMMODATION("Hotels & Stays", "hotel"),
    FOOD_AND_DINING("Food & Dining", "restaurant"),
    HEALTHCARE_EMERGENCY("Hospitals & Police", "local_hospital"),
    FINANCIAL_SERVICES("ATMs & Banks", "local_atm"),
    TRANSPORT_FUEL("Fuel & Transport", "local_gas_station"),
    TRAVEL_ESSENTIALS("Supermarkets & SIMs", "local_grocery_store");

    companion object {
        fun fromString(value: String): FacilityCategory =
            entries.firstOrNull {
                it.name.equals(value, ignoreCase = true) ||
                it.displayName.equals(value, ignoreCase = true)
            } ?: ALL
    }
}

data class TouristFacility(
    val id: String,
    val destinationId: String? = null,
    val name: String,
    val category: FacilityCategory,
    val subCategory: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val contactNumber: String,
    val openingHours: String,
    val isEmergencyService: Boolean = false,
    val rating: Double = 4.5,
    val priceRange: String = "",
    val websiteUrl: String = "",
    val verified: Boolean = true,
    val distanceKm: Double? = null
)

