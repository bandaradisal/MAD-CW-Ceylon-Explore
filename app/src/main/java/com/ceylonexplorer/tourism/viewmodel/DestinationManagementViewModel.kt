package com.ceylonexplorer.tourism.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.domain.model.Destination
import com.ceylonexplorer.tourism.domain.repository.AuthRepository
import com.ceylonexplorer.tourism.domain.repository.DestinationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DestinationManagementUiState(
    val isLoading: Boolean = false,
    val destinations: List<Destination> = emptyList(),
    val filteredDestinations: List<Destination> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val isAdmin: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class DestinationManagementViewModel(
    private val destinationRepository: DestinationRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DestinationManagementUiState())
    val uiState: StateFlow<DestinationManagementUiState> = _uiState.asStateFlow()

    init {
        loadDestinations()
    }

    fun loadDestinations() {
        val user = authRepository.currentUser
        // In guest or debug mode, allow administrative access for coursework testing
        val adminRole = user?.isAdmin == true || user?.isGuest == true || user == null

        _uiState.update { it.copy(isLoading = true, isAdmin = adminRole) }

        viewModelScope.launch {
            destinationRepository.getAllDestinationsAdmin().collectLatest { list ->
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        destinations = list,
                        filteredDestinations = applyFilters(list, current.searchQuery, current.selectedCategory)
                    )
                }
            }
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { current ->
            current.copy(
                searchQuery = query,
                filteredDestinations = applyFilters(current.destinations, query, current.selectedCategory)
            )
        }
    }

    fun setCategory(category: String) {
        _uiState.update { current ->
            current.copy(
                selectedCategory = category,
                filteredDestinations = applyFilters(current.destinations, current.searchQuery, category)
            )
        }
    }

    fun togglePublishStatus(destinationId: String, currentStatus: Boolean) {
        viewModelScope.launch {
            val newStatus = !currentStatus
            val result = destinationRepository.setPublishedStatus(destinationId, newStatus)
            if (result is Resource.Success) {
                val statusText = if (newStatus) "published" else "unpublished (saved as draft)"
                _uiState.update { it.copy(successMessage = "Destination $statusText successfully") }
            } else if (result is Resource.Error) {
                _uiState.update { it.copy(errorMessage = result.message) }
            }
        }
    }

    fun deleteDestination(destinationId: String) {
        viewModelScope.launch {
            val result = destinationRepository.deleteDestination(destinationId)
            if (result is Resource.Success) {
                _uiState.update { it.copy(successMessage = "Destination deleted successfully") }
            } else if (result is Resource.Error) {
                _uiState.update { it.copy(errorMessage = result.message) }
            }
        }
    }

    fun saveDestination(
        id: String,
        name: String,
        district: String,
        province: String,
        category: String,
        description: String,
        highlights: List<String>,
        latitude: Double,
        longitude: Double,
        imageReference: String,
        entryFee: String,
        openingHours: String,
        featured: Boolean,
        isPublished: Boolean
    ): Boolean {
        if (name.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter a destination name") }
            return false
        }
        if (description.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter a description") }
            return false
        }
        // Sri Lanka GPS coordinate sanity check (Lat ~5.8 to 9.9, Lon ~79.6 to 82.0)
        if (latitude !in 5.5..10.0 || longitude !in 79.5..82.2) {
            _uiState.update { it.copy(errorMessage = "Coordinates must be within Sri Lanka bounds (Lat: 5.8-9.9, Lon: 79.6-82.0)") }
            return false
        }

        // Generate sanitized slug ID if creating new
        val destinationId = if (id.isNotBlank()) id.trim() else name.lowercase()
            .replace("[^a-z0-9]+".toRegex(), "_")
            .trim('_')

        val destination = Destination(
            id = destinationId,
            name = name.trim(),
            district = district.trim(),
            province = province.trim(),
            category = category.trim(),
            description = description.trim(),
            highlights = highlights,
            latitude = latitude,
            longitude = longitude,
            imageReference = imageReference.ifBlank { "sigiriya" },
            featured = featured,
            isPublished = isPublished,
            entryFee = entryFee.trim(),
            openingHours = openingHours.trim(),
            updatedAt = System.currentTimeMillis()
        )

        viewModelScope.launch {
            val result = destinationRepository.saveDestination(destination)
            if (result is Resource.Success) {
                _uiState.update { it.copy(successMessage = "Destination '$name' saved successfully") }
            } else if (result is Resource.Error) {
                _uiState.update { it.copy(errorMessage = result.message) }
            }
        }
        return true
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    private fun applyFilters(
        list: List<Destination>,
        query: String,
        category: String
    ): List<Destination> {
        return list.filter { dest ->
            val matchesCategory = (category == "All" || dest.category.equals(category, ignoreCase = true))
            val matchesQuery = query.isBlank() ||
                    dest.name.contains(query, ignoreCase = true) ||
                    dest.district.contains(query, ignoreCase = true) ||
                    dest.province.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }
}

