package com.ceylonexplorer.tourism.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ceylonexplorer.tourism.core.common.Constants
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

enum class DestinationSortOption(val displayName: String) {
    NAME_ASC("Name (A-Z)"),
    NAME_DESC("Name (Z-A)"),
    PROVINCE("Province")
}

class SearchViewModel(
    private val destinationRepository: DestinationRepository,
    private val favoriteRepository: FavoriteRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _sortOption = MutableStateFlow(DestinationSortOption.NAME_ASC)
    val sortOption: StateFlow<DestinationSortOption> = _sortOption.asStateFlow()

    private val currentUserId: String
        get() = authRepository.currentUser?.uid ?: Constants.GUEST_USER_ID

    val searchResults: StateFlow<List<Destination>> = combine(
        _searchQuery,
        _selectedCategory,
        _sortOption,
        favoriteRepository.getUserFavoriteDestinations(currentUserId)
    ) { query, category, sort, favorites ->
        val favIds = favorites.map { it.id }.toSet()

        destinationRepository.searchDestinations(query, category)
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
            .value
            .map { it.copy(isFavorite = favIds.contains(it.id)) }
            .let { list ->
                when (sort) {
                    DestinationSortOption.NAME_ASC -> list.sortedBy { it.name }
                    DestinationSortOption.NAME_DESC -> list.sortedByDescending { it.name }
                    DestinationSortOption.PROVINCE -> list.sortedBy { it.province }
                }
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun onCategoryChange(category: String) {
        _selectedCategory.value = category
    }

    fun onSortChange(sort: DestinationSortOption) {
        _sortOption.value = sort
    }

    fun clearFilters() {
        _searchQuery.value = ""
        _selectedCategory.value = "All"
        _sortOption.value = DestinationSortOption.NAME_ASC
    }

    fun toggleFavorite(destinationId: String) {
        viewModelScope.launch {
            favoriteRepository.toggleFavorite(currentUserId, destinationId)
        }
    }
}
