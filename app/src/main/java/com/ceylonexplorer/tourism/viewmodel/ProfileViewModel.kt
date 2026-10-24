package com.ceylonexplorer.tourism.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ceylonexplorer.tourism.core.common.Constants
import com.ceylonexplorer.tourism.data.sync.SyncManager
import com.ceylonexplorer.tourism.domain.model.UserProfile
import com.ceylonexplorer.tourism.domain.repository.AuthRepository
import com.ceylonexplorer.tourism.domain.repository.FavoriteRepository
import com.ceylonexplorer.tourism.domain.repository.JournalRepository
import com.ceylonexplorer.tourism.domain.repository.TripRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: UserProfile? = null,
    val favoritesCount: Int = 0,
    val tripsCount: Int = 0,
    val journalsCount: Int = 0,
    val isSyncing: Boolean = false,
    val syncMessage: String? = null
)

class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val favoriteRepository: FavoriteRepository,
    private val tripRepository: TripRepository,
    private val journalRepository: JournalRepository,
    private val syncManager: SyncManager
) : ViewModel() {

    private val currentUserId: String
        get() = authRepository.currentUser?.uid ?: Constants.GUEST_USER_ID

    val userProfile: StateFlow<UserProfile?> = authRepository.authStateFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), authRepository.currentUser)

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadCounts()
    }

    private fun loadCounts() {
        viewModelScope.launch {
            favoriteRepository.countFavorites(currentUserId).collect { count ->
                _uiState.value = _uiState.value.copy(favoritesCount = count)
            }
        }
        viewModelScope.launch {
            tripRepository.countTrips(currentUserId).collect { count ->
                _uiState.value = _uiState.value.copy(tripsCount = count)
            }
        }
        viewModelScope.launch {
            journalRepository.countJournals(currentUserId).collect { count ->
                _uiState.value = _uiState.value.copy(journalsCount = count)
            }
        }
    }

    fun syncNow() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSyncing = true, syncMessage = null)
            val result = syncManager.synchronizeAll(currentUserId)
            _uiState.value = _uiState.value.copy(
                isSyncing = false,
                syncMessage = if (result is com.ceylonexplorer.tourism.core.common.Resource.Success) {
                    "Cloud synchronization completed!"
                } else {
                    "Sync completed offline."
                }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}
