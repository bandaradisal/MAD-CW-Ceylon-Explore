package com.ceylonexplorer.tourism.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ceylonexplorer.tourism.core.common.Constants
import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.domain.model.Destination
import com.ceylonexplorer.tourism.domain.model.Trip
import com.ceylonexplorer.tourism.domain.model.TripStop
import com.ceylonexplorer.tourism.domain.model.WeatherInfo
import com.ceylonexplorer.tourism.domain.repository.AuthRepository
import com.ceylonexplorer.tourism.domain.repository.DestinationRepository
import com.ceylonexplorer.tourism.domain.repository.FavoriteRepository
import com.ceylonexplorer.tourism.domain.repository.TripRepository
import com.ceylonexplorer.tourism.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class DestinationDetailUiState(
    val destination: Destination? = null,
    val isFavorite: Boolean = false,
    val weatherState: Resource<WeatherInfo> = Resource.Loading,
    val userTrips: List<Trip> = emptyList(),
    val isAddingToTrip: Boolean = false,
    val tripAddSuccess: Boolean = false
)

class DestinationDetailViewModel(
    private val destinationRepository: DestinationRepository,
    private val favoriteRepository: FavoriteRepository,
    private val weatherRepository: WeatherRepository,
    private val tripRepository: TripRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DestinationDetailUiState())
    val uiState: StateFlow<DestinationDetailUiState> = _uiState.asStateFlow()

    private val currentUserId: String
        get() = authRepository.currentUser?.uid ?: Constants.GUEST_USER_ID

    fun loadDestination(destinationId: String) {
        viewModelScope.launch {
            destinationRepository.getDestinationById(destinationId).collect { dest ->
                if (dest != null) {
                    val isFav = favoriteRepository.isFavoriteSync(currentUserId, destinationId)
                    _uiState.value = _uiState.value.copy(
                        destination = dest,
                        isFavorite = isFav
                    )

                    // Fetch live weather from Open-Meteo REST API
                    fetchWeather(dest.latitude, dest.longitude)

                    // Load user's trips for itinerary addition
                    loadUserTrips()
                }
            }
        }
    }

    private fun fetchWeather(lat: Double, lon: Double) {
        viewModelScope.launch {
            weatherRepository.getWeatherForLocation(lat, lon).collect { res ->
                _uiState.value = _uiState.value.copy(weatherState = res)
            }
        }
    }

    private fun loadUserTrips() {
        viewModelScope.launch {
            tripRepository.getUserTrips(currentUserId).collect { trips ->
                _uiState.value = _uiState.value.copy(userTrips = trips)
            }
        }
    }

    fun toggleFavorite() {
        val dest = _uiState.value.destination ?: return
        viewModelScope.launch {
            val newFav = favoriteRepository.toggleFavorite(currentUserId, dest.id)
            _uiState.value = _uiState.value.copy(isFavorite = newFav)
        }
    }

    fun addDestinationToTrip(tripId: String) {
        val dest = _uiState.value.destination ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isAddingToTrip = true)
            val trip = _uiState.value.userTrips.find { it.id == tripId }
            if (trip != null) {
                val newStop = TripStop(
                    id = UUID.randomUUID().toString(),
                    tripId = trip.id,
                    destinationId = dest.id,
                    visitOrder = trip.stops.size,
                    plannedDate = trip.startDate,
                    notes = "Added from destination details"
                )
                val updatedStops = trip.stops + newStop
                tripRepository.updateTrip(trip, updatedStops)
                _uiState.value = _uiState.value.copy(
                    isAddingToTrip = false,
                    tripAddSuccess = true
                )
            }
        }
    }

    fun resetTripAddSuccess() {
        _uiState.value = _uiState.value.copy(tripAddSuccess = false)
    }
}
