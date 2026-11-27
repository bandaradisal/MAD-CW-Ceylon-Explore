package com.ceylonexplorer.tourism.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ceylonexplorer.tourism.core.location.LocationClient
import com.ceylonexplorer.tourism.domain.model.FacilityCategory
import com.ceylonexplorer.tourism.domain.model.TouristFacility
import com.ceylonexplorer.tourism.domain.repository.DestinationRepository
import com.ceylonexplorer.tourism.domain.repository.FacilityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TouristFacilitiesUiState(
    val isLoading: Boolean = false,
    val facilities: List<TouristFacility> = emptyList(),
    val filteredFacilities: List<TouristFacility> = emptyList(),
    val selectedCategory: FacilityCategory = FacilityCategory.ALL,
    val searchQuery: String = "",
    val emergencyOnly: Boolean = false,
    val destinationId: String? = null,
    val destinationName: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

class TouristFacilitiesViewModel(
    private val facilityRepository: FacilityRepository,
    private val destinationRepository: DestinationRepository,
    private val locationClient: LocationClient
) : ViewModel() {

    private val _uiState = MutableStateFlow(TouristFacilitiesUiState())
    val uiState: StateFlow<TouristFacilitiesUiState> = _uiState.asStateFlow()

    fun initialize(
        destinationId: String? = null,
        initialCategory: FacilityCategory = FacilityCategory.ALL
    ) {
        _uiState.update {
            it.copy(
                isLoading = true,
                destinationId = destinationId,
                selectedCategory = initialCategory
            )
        }

        viewModelScope.launch {
            // Check if tied to a specific destination
            if (!destinationId.isNullOrBlank()) {
                val dest = destinationRepository.getDestinationByIdSync(destinationId)
                if (dest != null) {
                    _uiState.update {
                        it.copy(
                            destinationName = dest.name,
                            latitude = dest.latitude,
                            longitude = dest.longitude
                        )
                    }
                    observeDestinationFacilities(destinationId, dest.latitude, dest.longitude)
                    return@launch
                }
            }

            // Otherwise, get current GPS location if permitted
            try {
                val loc = locationClient.getCurrentLocation()
                if (loc != null) {
                    _uiState.update {
                        it.copy(latitude = loc.latitude, longitude = loc.longitude)
                    }
                    observeAllFacilities(loc.latitude, loc.longitude)
                } else {
                    observeAllFacilities(null, null)
                }
            } catch (e: Exception) {
                observeAllFacilities(null, null)
            }
        }
    }

    private fun observeDestinationFacilities(destinationId: String, lat: Double, lon: Double) {
        viewModelScope.launch {
            facilityRepository.getFacilitiesForDestination(destinationId, lat, lon).collectLatest { list ->
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        facilities = list,
                        filteredFacilities = applyFilters(list, current.selectedCategory, current.searchQuery, current.emergencyOnly)
                    )
                }
            }
        }
    }

    private fun observeAllFacilities(lat: Double?, lon: Double?) {
        viewModelScope.launch {
            facilityRepository.getAllFacilities(lat, lon).collectLatest { list ->
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        facilities = list,
                        filteredFacilities = applyFilters(list, current.selectedCategory, current.searchQuery, current.emergencyOnly)
                    )
                }
            }
        }
    }

    fun setCategory(category: FacilityCategory) {
        _uiState.update { current ->
            current.copy(
                selectedCategory = category,
                filteredFacilities = applyFilters(current.facilities, category, current.searchQuery, current.emergencyOnly)
            )
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { current ->
            current.copy(
                searchQuery = query,
                filteredFacilities = applyFilters(current.facilities, current.selectedCategory, query, current.emergencyOnly)
            )
        }
    }

    fun toggleEmergencyOnly() {
        _uiState.update { current ->
            val newEmergencyOnly = !current.emergencyOnly
            current.copy(
                emergencyOnly = newEmergencyOnly,
                filteredFacilities = applyFilters(current.facilities, current.selectedCategory, current.searchQuery, newEmergencyOnly)
            )
        }
    }

    private fun applyFilters(
        list: List<TouristFacility>,
        category: FacilityCategory,
        query: String,
        emergencyOnly: Boolean
    ): List<TouristFacility> {
        return list.filter { facility ->
            val matchesCategory = (category == FacilityCategory.ALL || facility.category == category)
            val matchesEmergency = !emergencyOnly || facility.isEmergencyService
            val matchesQuery = query.isBlank() ||
                    facility.name.contains(query, ignoreCase = true) ||
                    facility.subCategory.contains(query, ignoreCase = true) ||
                    facility.address.contains(query, ignoreCase = true) ||
                    facility.description.contains(query, ignoreCase = true)
            matchesCategory && matchesEmergency && matchesQuery
        }
    }
}

