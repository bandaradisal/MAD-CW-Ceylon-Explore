package com.ceylonexplorer.tourism.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ceylonexplorer.tourism.core.common.Constants
import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.domain.model.Destination
import com.ceylonexplorer.tourism.domain.model.Trip
import com.ceylonexplorer.tourism.domain.model.TripStop
import com.ceylonexplorer.tourism.domain.repository.AuthRepository
import com.ceylonexplorer.tourism.domain.repository.DestinationRepository
import com.ceylonexplorer.tourism.domain.repository.TripRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class TripPlannerUiState(
    val title: String = "",
    val description: String = "",
    val startDate: Long = System.currentTimeMillis(),
    val endDate: Long = System.currentTimeMillis() + (3 * 24 * 60 * 60 * 1000L),
    val stops: List<TripStop> = emptyList(),
    val availableDestinations: List<Destination> = emptyList(),
    val errorMessage: String? = null,
    val isSaved: Boolean = false,
    val isLoading: Boolean = false
)

class TripViewModel(
    private val tripRepository: TripRepository,
    private val destinationRepository: DestinationRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val currentUserId: String
        get() = authRepository.currentUser?.uid ?: Constants.GUEST_USER_ID

    val userTrips: StateFlow<List<Trip>> = tripRepository
        .getUserTrips(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _plannerState = MutableStateFlow(TripPlannerUiState())
    val plannerState: StateFlow<TripPlannerUiState> = _plannerState.asStateFlow()

    init {
        loadAvailableDestinations()
    }

    private fun loadAvailableDestinations() {
        viewModelScope.launch {
            destinationRepository.getAllDestinations().collect { dests ->
                _plannerState.value = _plannerState.value.copy(availableDestinations = dests)
            }
        }
    }

    fun loadTripForEditing(tripId: String) {
        viewModelScope.launch {
            tripRepository.getTripWithStops(tripId).collect { trip ->
                if (trip != null) {
                    _plannerState.value = _plannerState.value.copy(
                        title = trip.title,
                        description = trip.description,
                        startDate = trip.startDate,
                        endDate = trip.endDate,
                        stops = trip.stops,
                        isSaved = false
                    )
                }
            }
        }
    }

    fun onTitleChange(title: String) {
        _plannerState.value = _plannerState.value.copy(title = title, errorMessage = null)
    }

    fun onDescriptionChange(desc: String) {
        _plannerState.value = _plannerState.value.copy(description = desc)
    }

    fun onDatesChange(startDate: Long, endDate: Long) {
        if (endDate < startDate) {
            _plannerState.value = _plannerState.value.copy(errorMessage = "End date cannot be earlier than start date.")
            return
        }
        _plannerState.value = _plannerState.value.copy(startDate = startDate, endDate = endDate, errorMessage = null)
    }

    fun addStop(destinationId: String) {
        val dest = _plannerState.value.availableDestinations.find { it.id == destinationId }
        val currentStops = _plannerState.value.stops
        val newStop = TripStop(
            id = UUID.randomUUID().toString(),
            tripId = "",
            destinationId = destinationId,
            visitOrder = currentStops.size,
            plannedDate = _plannerState.value.startDate,
            notes = "",
            destination = dest
        )
        _plannerState.value = _plannerState.value.copy(stops = currentStops + newStop)
    }

    fun removeStop(index: Int) {
        val currentStops = _plannerState.value.stops.toMutableList()
        if (index in currentStops.indices) {
            currentStops.removeAt(index)
            // Re-index visit orders
            val reindexed = currentStops.mapIndexed { idx, stop -> stop.copy(visitOrder = idx) }
            _plannerState.value = _plannerState.value.copy(stops = reindexed)
        }
    }

    fun moveStop(fromIndex: Int, toIndex: Int) {
        val currentStops = _plannerState.value.stops.toMutableList()
        if (fromIndex in currentStops.indices && toIndex in currentStops.indices) {
            val item = currentStops.removeAt(fromIndex)
            currentStops.add(toIndex, item)
            val reindexed = currentStops.mapIndexed { idx, stop -> stop.copy(visitOrder = idx) }
            _plannerState.value = _plannerState.value.copy(stops = reindexed)
        }
    }

    fun saveTrip(existingTripId: String? = null) {
        val state = _plannerState.value
        if (state.title.trim().isEmpty()) {
            _plannerState.value = state.copy(errorMessage = "Trip title is required.")
            return
        }
        if (state.endDate < state.startDate) {
            _plannerState.value = state.copy(errorMessage = "End date cannot precede start date.")
            return
        }

        viewModelScope.launch {
            _plannerState.value = state.copy(isLoading = true)

            val tripId = existingTripId ?: UUID.randomUUID().toString()
            val trip = Trip(
                id = tripId,
                userId = currentUserId,
                title = state.title.trim(),
                description = state.description.trim(),
                startDate = state.startDate,
                endDate = state.endDate
            )

            val result = if (existingTripId != null) {
                tripRepository.updateTrip(trip, state.stops)
            } else {
                tripRepository.createTrip(trip, state.stops)
            }

            if (result is Resource.Success) {
                _plannerState.value = state.copy(isLoading = false, isSaved = true)
            } else {
                _plannerState.value = state.copy(
                    isLoading = false,
                    errorMessage = (result as? Resource.Error)?.message ?: "Failed to save trip."
                )
            }
        }
    }

    fun deleteTrip(tripId: String) {
        viewModelScope.launch {
            tripRepository.deleteTrip(tripId, currentUserId)
        }
    }

    fun resetPlanner() {
        _plannerState.value = TripPlannerUiState(
            availableDestinations = _plannerState.value.availableDestinations
        )
    }
}
