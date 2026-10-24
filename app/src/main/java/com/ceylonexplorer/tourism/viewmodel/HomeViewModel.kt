package com.ceylonexplorer.tourism.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ceylonexplorer.tourism.core.common.Constants
import com.ceylonexplorer.tourism.core.network.NetworkMonitor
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

class HomeViewModel(
    private val destinationRepository: DestinationRepository,
    private val favoriteRepository: FavoriteRepository,
    private val authRepository: AuthRepository,
    networkMonitor: NetworkMonitor
) : ViewModel() {

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), networkMonitor.isCurrentlyConnected())

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val currentUserId: String
        get() = authRepository.currentUser?.uid ?: Constants.GUEST_USER_ID

    val userName: StateFlow<String> = authRepository.authStateFlow
        .combine(MutableStateFlow(Unit)) { user, _ ->
            user?.displayName ?: "Explorer"
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Explorer")

    // Featured destinations with live favorite state
    val featuredDestinations: StateFlow<List<Destination>> = destinationRepository.getFeaturedDestinations()
        .combine(favoriteRepository.getUserFavoriteDestinations(currentUserId)) { destinations, favorites ->
            val favIds = favorites.map { it.id }.toSet()
            destinations.map { it.copy(isFavorite = favIds.contains(it.id)) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All filtered destinations with live favorite state
    val destinations: StateFlow<List<Destination>> = combine(
        destinationRepository.getAllDestinations(),
        _selectedCategory,
        favoriteRepository.getUserFavoriteDestinations(currentUserId)
    ) { allDest, category, favorites ->
        val favIds = favorites.map { it.id }.toSet()
        val filtered = if (category == "All") allDest else allDest.filter { it.category.equals(category, ignoreCase = true) }
        filtered.map { it.copy(isFavorite = favIds.contains(it.id)) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun toggleFavorite(destinationId: String) {
        viewModelScope.launch {
            favoriteRepository.toggleFavorite(currentUserId, destinationId)
        }
    }
}
