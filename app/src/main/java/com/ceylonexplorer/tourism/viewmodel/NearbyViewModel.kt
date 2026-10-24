package com.ceylonexplorer.tourism.viewmodel

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ceylonexplorer.tourism.core.common.Constants
import com.ceylonexplorer.tourism.core.location.LocationClient
import com.ceylonexplorer.tourism.domain.model.Destination
import com.ceylonexplorer.tourism.domain.repository.AuthRepository
import com.ceylonexplorer.tourism.domain.repository.DestinationRepository
import com.ceylonexplorer.tourism.domain.repository.FavoriteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NearbyUiState(
    val isLoading: Boolean = false,
    val hasPermission: Boolean = false,
    val isGpsEnabled: Boolean = true,
    val userLocation: Location? = null,
    val errorMessage: String? = null
)

class NearbyViewModel(
    private val destinationRepository: DestinationRepository,
    private val favoriteRepository: FavoriteRepository,
    private val locationClient: LocationClient,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NearbyUiState())
    val uiState: StateFlow<NearbyUiState> = _uiState.asStateFlow()

    private val currentUserId: String
        get() = authRepository.currentUser?.uid ?: Constants.GUEST_USER_ID

    private val _rawNearbyDestinations = MutableStateFlow<List<Destination>>(emptyList())

    val nearbyDestinations: StateFlow<List<Destination>> = _rawNearbyDestinations
        .combine(favoriteRepository.getUserFavoriteDestinations(currentUserId)) { dests, favorites ->
            val favIds = favorites.map { it.id }.toSet()
            dests.map { it.copy(isFavorite = favIds.contains(it.id)) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        checkPermissionsAndFetchLocation()
    }

    fun checkPermissionsAndFetchLocation() {
        val hasPerm = locationClient.hasLocationPermission()
        val gpsEnabled = locationClient.isGpsEnabled()

        _uiState.value = _uiState.value.copy(
            hasPermission = hasPerm,
            isGpsEnabled = gpsEnabled
        )

        if (hasPerm && gpsEnabled) {
            fetchLocation()
        } else if (!hasPerm) {
            // Provide fallback by loading all destinations
            loadFallbackDestinations()
        }
    }

    fun fetchLocation() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val location = locationClient.getCurrentLocation()

            if (location != null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    userLocation = location
                )
                destinationRepository.getNearbyDestinations(location.latitude, location.longitude)
                    .collect { list ->
                        _rawNearbyDestinations.value = list
                    }
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Unable to retrieve device GPS. Ensure GPS is enabled."
                )
                loadFallbackDestinations()
            }
        }
    }

    private fun loadFallbackDestinations() {
        viewModelScope.launch {
            destinationRepository.getAllDestinations().collect { list ->
                _rawNearbyDestinations.value = list
            }
        }
    }

    fun toggleFavorite(destinationId: String) {
        viewModelScope.launch {
            favoriteRepository.toggleFavorite(currentUserId, destinationId)
        }
    }
}
