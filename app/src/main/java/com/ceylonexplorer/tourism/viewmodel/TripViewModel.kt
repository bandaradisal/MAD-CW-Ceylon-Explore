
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * UI state for creating and editing trip itineraries.
 */
data class TripPlannerUiState(
    val title: String = "",
    val description: String = "",
    val startDate: Long = System.currentTimeMillis(),
    val endDate: Long =
        System.currentTimeMillis() +
                (3 * 24 * 60 * 60 * 1000L),
    val stops: List<TripStop> = emptyList(),
    val availableDestinations: List<Destination> = emptyList(),
    val errorMessage: String? = null,
    val isSaved: Boolean = false,
    val isLoading: Boolean = false
)

/**
 * ViewModel for Ceylon Explorer trip management.
 *
 * Features:
 * - Local-first trip creation and editing
 * - Trip loading without repeated form overwrites
 * - Form validation
 * - Trip stop management
 * - Consistent saving and error states
 *
 * Firestore synchronization is handled separately
 * by the repository and WorkManager.
 */
class TripViewModel(
    private val tripRepository: TripRepository,
    private val destinationRepository: DestinationRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val currentUserId: String
        get() = authRepository.currentUser?.uid
            ?: Constants.GUEST_USER_ID

    /**
     * Observe locally saved trips.
     */
    val userTrips: StateFlow<List<Trip>> =
        tripRepository
            .getUserTrips(currentUserId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(
                    5000
                ),
                initialValue = emptyList()
            )

    private val _plannerState =
        MutableStateFlow(TripPlannerUiState())

    val plannerState: StateFlow<TripPlannerUiState> =
        _plannerState.asStateFlow()

    private val _saveEvent = Channel<Unit>(Channel.BUFFERED)
    val saveEvent: Flow<Unit> = _saveEvent.receiveAsFlow()

    private var isSaving = false
    private var tripLoadJob: Job? = null
    private var loadingTripId: String? = null
    private var loadedTripId: String? = null

    init {
        loadAvailableDestinations()
    }

    /**
     * Observe available tourism destinations.
     */
    private fun loadAvailableDestinations() {

        viewModelScope.launch {

            try {
                destinationRepository
                    .getAllDestinations()
                    .collect { destinations ->

                        _plannerState.update { state ->
                            state.copy(
                                availableDestinations =
                                    destinations
                            )
                        }
                    }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _plannerState.update { state ->
                    state.copy(
                        errorMessage =
                            "Unable to load destinations: " +
                                    (e.localizedMessage
                                        ?: "Unknown error")
                    )
                }
            }
        }
    }

    /**
     * Load a trip once for editing.
     *
     * IMPORTANT:
     * Using first() instead of collect()
     * prevents later Room updates from
     * overwriting form state or clearing
     * the save-success event.
     */
    fun loadTripForEditing(tripId: String) {

        if (tripId.isBlank()) return

        if (
            loadedTripId == tripId ||
            loadingTripId == tripId
        ) {
            return
        }

        tripLoadJob?.cancel()

        loadingTripId = tripId

        tripLoadJob = viewModelScope.launch {

            try {
                val trip =
                    tripRepository
                        .getTripWithStops(tripId)
                        .first()

                if (trip == null) {

                    _plannerState.update { state ->
                        state.copy(
                            errorMessage =
                                "Trip could not be found.",
                            isSaved = false
                        )
                    }

                    return@launch
                }

                _plannerState.update { state ->
                    state.copy(
                        title = trip.title,
                        description = trip.description,
                        startDate = trip.startDate,
                        endDate = trip.endDate,
                        stops = trip.stops,
                        errorMessage = null,
                        isSaved = false,
                        isLoading = false
                    )
                }

                loadedTripId = tripId

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _plannerState.update { state ->
                    state.copy(
                        errorMessage =
                            "Unable to load trip: " +
                                    (e.localizedMessage
                                        ?: "Unknown error"),
                        isLoading = false
                    )
                }

            } finally {
                if (loadingTripId == tripId) {
                    loadingTripId = null
                }
            }
        }
    }

    /**
     * Update trip title.
     */
    fun onTitleChange(title: String) {

        _plannerState.update { state ->
            state.copy(
                title = title,
                errorMessage = null
            )
        }
    }

    /**
     * Update trip description.
     */
    fun onDescriptionChange(desc: String) {

        _plannerState.update { state ->
            state.copy(
                description = desc,
                errorMessage = null
            )
        }
    }

    /**
     * Update travel dates with validation.
     */
    fun onDatesChange(
        startDate: Long,
        endDate: Long
    ) {

        if (endDate < startDate) {

            _plannerState.update { state ->
                state.copy(
                    errorMessage =
                        "End date cannot be earlier " +
                                "than start date."
                )
            }

            return
        }

        _plannerState.update { state ->
            state.copy(
                startDate = startDate,
                endDate = endDate,
                errorMessage = null
            )
        }
    }

    /**
     * Add a destination to the trip.
     */
    fun addStop(destinationId: String) {

        if (destinationId.isBlank()) return

        _plannerState.update { state ->

            val destination =
                state.availableDestinations.find {
                    it.id == destinationId
                }

            val newStop = TripStop(
                id = UUID.randomUUID().toString(),
                tripId = "",
                destinationId = destinationId,
                visitOrder = state.stops.size,
                plannedDate = state.startDate,
                notes = "",
                destination = destination
            )

            state.copy(
                stops = state.stops + newStop,
                errorMessage = null
            )
        }
    }

    /**
     * Remove a stop and reorder remaining stops.
     */
    fun removeStop(index: Int) {

        _plannerState.update { state ->

            if (index !in state.stops.indices) {
                return@update state
            }

            val updatedStops =
                state.stops.toMutableList()

            updatedStops.removeAt(index)

            val reindexedStops =
                updatedStops.mapIndexed {
                        newIndex, stop ->

                    stop.copy(
                        visitOrder = newIndex
                    )
                }

            state.copy(
                stops = reindexedStops
            )
        }
    }

    /**
     * Reorder trip stops.
     */
    fun moveStop(
        fromIndex: Int,
        toIndex: Int
    ) {

        _plannerState.update { state ->

            if (
                fromIndex !in state.stops.indices ||
                toIndex !in state.stops.indices
            ) {
                return@update state
            }

            if (fromIndex == toIndex) {
                return@update state
            }

            val updatedStops =
                state.stops.toMutableList()

            val movedStop =
                updatedStops.removeAt(fromIndex)

            updatedStops.add(
                toIndex,
                movedStop
            )

            val reindexedStops =
                updatedStops.mapIndexed {
                        index, stop ->

                    stop.copy(
                        visitOrder = index
                    )
                }

            state.copy(
                stops = reindexedStops
            )
        }
    }

    /**
     * Save a new or existing trip.
     *
     * With the updated TripRepositoryImpl,
     * this method waits for Room persistence,
     * not for a Firebase network operation.
     */
    fun saveTrip(
        existingTripId: String? = null
    ) {

        // Prevent repeated taps during saving.
        if (isSaving || _plannerState.value.isLoading) {
            return
        }

        val state = _plannerState.value

        // Validate title.
        if (state.title.trim().isBlank()) {

            _plannerState.update {
                it.copy(
                    errorMessage =
                        "Trip title is required.",
                    isSaved = false
                )
            }

            return
        }

        // Validate dates.
        if (state.endDate < state.startDate) {

            _plannerState.update {
                it.copy(
                    errorMessage =
                        "End date cannot precede " +
                                "start date.",
                    isSaved = false
                )
            }

            return
        }

        val userId = currentUserId

        isSaving = true
        _plannerState.update {
            it.copy(
                isLoading = true,
                isSaved = false,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            try {
                val effectiveExistingId = if (!existingTripId.isNullOrBlank()) existingTripId else null
                val tripId =
                    effectiveExistingId
                        ?: UUID.randomUUID().toString()

                val trip = Trip(
                    id = tripId,
                    userId = userId,
                    title = state.title.trim(),
                    description =
                        state.description.trim(),
                    startDate = state.startDate,
                    endDate = state.endDate
                )

                val result =
                    if (effectiveExistingId != null) {

                        tripRepository.updateTrip(
                            trip,
                            state.stops
                        )

                    } else {

                        tripRepository.createTrip(
                            trip,
                            state.stops
                        )
                    }

                when (result) {

                    is Resource.Success -> {

                        _plannerState.update {
                            it.copy(
                                isSaved = true,
                                isLoading = false,
                                errorMessage = null
                            )
                        }
                        _saveEvent.send(Unit)
                    }

                    is Resource.Error -> {

                        _plannerState.update {
                            it.copy(
                                isSaved = false,
                                isLoading = false,
                                errorMessage =
                                    result.message
                            )
                        }
                    }

                    Resource.Loading -> {

                        _plannerState.update {
                            it.copy(
                                isSaved = false,
                                isLoading = false,
                                errorMessage =
                                    "Trip save is incomplete."
                            )
                        }
                    }
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _plannerState.update {
                    it.copy(
                        isSaved = false,
                        isLoading = false,
                        errorMessage =
                            "Unable to save trip: " +
                                    (e.localizedMessage
                                        ?: "Unknown error")
                    )
                }

            } finally {
                isSaving = false
                // Always clear the spinner.
                _plannerState.update {
                    it.copy(
                        isLoading = false
                    )
                }
            }
        }
    }

    /**
     * Delete a trip.
     *
     * Repository handles local-first deletion
     * and schedules cloud synchronization.
     */
    fun deleteTrip(tripId: String) {

        viewModelScope.launch {

            try {

                when (
                    val result =
                        tripRepository.deleteTrip(
                            tripId,
                            currentUserId
                        )
                ) {

                    is Resource.Success -> Unit

                    is Resource.Error -> {
                        _plannerState.update {
                            it.copy(
                                errorMessage =
                                    result.message
                            )
                        }
                    }

                    Resource.Loading -> Unit
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _plannerState.update {
                    it.copy(
                        errorMessage =
                            "Unable to delete trip: " +
                                    (e.localizedMessage
                                        ?: "Unknown error")
                    )
                }
            }
        }
    }

    /**
     * Reset the planner before creating or
     * editing a different trip.
     */
    fun resetPlanner() {

        tripLoadJob?.cancel()
        tripLoadJob = null
        loadingTripId = null
        loadedTripId = null
        isSaving = false

        val destinations =
            _plannerState.value.availableDestinations

        _plannerState.value =
            TripPlannerUiState(
                availableDestinations = destinations
            )
    }
}
