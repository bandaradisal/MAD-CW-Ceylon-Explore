package com.ceylonexplorer.tourism.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ceylonexplorer.tourism.core.common.Constants
import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.core.location.LocationClient
import com.ceylonexplorer.tourism.domain.model.Destination
import com.ceylonexplorer.tourism.domain.model.JournalEntry
import com.ceylonexplorer.tourism.domain.repository.AuthRepository
import com.ceylonexplorer.tourism.domain.repository.DestinationRepository
import com.ceylonexplorer.tourism.domain.repository.JournalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class AddEditJournalUiState(
    val title: String = "",
    val description: String = "",
    val visitDate: Long = System.currentTimeMillis(),
    val selectedDestinationId: String? = null,
    val capturedImageUri: Uri? = null,
    val existingImageUri: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val availableDestinations: List<Destination> = emptyList(),
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val errorMessage: String? = null
)

class JournalViewModel(
    private val journalRepository: JournalRepository,
    private val destinationRepository: DestinationRepository,
    private val authRepository: AuthRepository,
    private val locationClient: LocationClient
) : ViewModel() {

    private val currentUserId: String
        get() = authRepository.currentUser?.uid ?: Constants.GUEST_USER_ID

    val userJournals: StateFlow<List<JournalEntry>> = journalRepository
        .getUserJournals(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _editorState = MutableStateFlow(AddEditJournalUiState())
    val editorState: StateFlow<AddEditJournalUiState> = _editorState.asStateFlow()

    init {
        loadDestinations()
    }

    private fun loadDestinations() {
        viewModelScope.launch {
            destinationRepository.getAllDestinations().collect { list ->
                _editorState.value = _editorState.value.copy(availableDestinations = list)
            }
        }
    }

    fun loadJournalForEdit(journalId: String) {
        viewModelScope.launch {
            journalRepository.getJournalById(journalId).collect { entry ->
                if (entry != null) {
                    _editorState.value = _editorState.value.copy(
                        title = entry.title,
                        description = entry.description,
                        visitDate = entry.visitDate,
                        selectedDestinationId = entry.destinationId,
                        existingImageUri = entry.imageUri ?: entry.remoteImagePath,
                        latitude = entry.latitude,
                        longitude = entry.longitude,
                        isSaved = false
                    )
                }
            }
        }
    }

    fun prefillDestination(destId: String) {
        _editorState.value = _editorState.value.copy(selectedDestinationId = destId)
    }

    fun onTitleChange(title: String) {
        _editorState.value = _editorState.value.copy(title = title, errorMessage = null)
    }

    fun onDescriptionChange(desc: String) {
        _editorState.value = _editorState.value.copy(description = desc)
    }

    fun onVisitDateChange(date: Long) {
        _editorState.value = _editorState.value.copy(visitDate = date)
    }

    fun onDestinationSelected(destId: String?) {
        _editorState.value = _editorState.value.copy(selectedDestinationId = destId)
    }

    fun onImageCaptured(uri: Uri) {
        _editorState.value = _editorState.value.copy(capturedImageUri = uri)
    }

    fun captureCurrentLocation() {
        viewModelScope.launch {
            val loc = locationClient.getCurrentLocation()
            if (loc != null) {
                _editorState.value = _editorState.value.copy(
                    latitude = loc.latitude,
                    longitude = loc.longitude
                )
            }
        }
    }

    fun saveJournal(existingId: String? = null) {
        val state = _editorState.value
        if (state.title.trim().isEmpty()) {
            _editorState.value = state.copy(errorMessage = "Journal title is required.")
            return
        }

        viewModelScope.launch {
            _editorState.value = state.copy(isLoading = true)

            val entry = JournalEntry(
                id = existingId ?: UUID.randomUUID().toString(),
                userId = currentUserId,
                destinationId = state.selectedDestinationId,
                title = state.title.trim(),
                description = state.description.trim(),
                imageUri = state.existingImageUri,
                visitDate = state.visitDate,
                latitude = state.latitude,
                longitude = state.longitude
            )

            val result = if (existingId != null) {
                journalRepository.updateJournal(entry, state.capturedImageUri)
            } else {
                journalRepository.createJournal(entry, state.capturedImageUri)
            }

            if (result is Resource.Success) {
                _editorState.value = state.copy(isLoading = false, isSaved = true)
            } else {
                _editorState.value = state.copy(
                    isLoading = false,
                    errorMessage = (result as? Resource.Error)?.message ?: "Failed to save journal entry."
                )
            }
        }
    }

    fun deleteJournal(id: String) {
        viewModelScope.launch {
            journalRepository.deleteJournal(id, currentUserId)
        }
    }

    fun resetEditor() {
        _editorState.value = AddEditJournalUiState(
            availableDestinations = _editorState.value.availableDestinations
        )
    }
}
