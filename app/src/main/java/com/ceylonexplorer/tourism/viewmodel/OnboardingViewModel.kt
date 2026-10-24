package com.ceylonexplorer.tourism.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ceylonexplorer.tourism.data.local.DataStorePreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class OnboardingPageData(
    val title: String,
    val subtitle: String,
    val description: String,
    val emoji: String
)

class OnboardingViewModel(
    private val preferences: DataStorePreferences
) : ViewModel() {

    val pages = listOf(
        OnboardingPageData(
            title = "Discover Sri Lanka",
            subtitle = "From Misty Peaks to Golden Coasts",
            description = "Explore ancient rock citadels, sacred heritage cities, lush highland tea estates, and sun-kissed tropical shores.",
            emoji = "🇱🇰"
        ),
        OnboardingPageData(
            title = "Plan Your Adventures",
            subtitle = "Personalized Travel Itineraries",
            description = "Create customizable trips, organize sequential destination stops, and maintain your itinerary completely offline.",
            emoji = "🗺️"
        ),
        OnboardingPageData(
            title = "Capture Your Memories",
            subtitle = "Integrated Travel Journal & GPS",
            description = "Capture photographs with CameraX, log visited landmarks, record exact GPS coordinates, and sync with the cloud.",
            emoji = "📸"
        )
    )

    private val _currentPage = MutableStateFlow(0)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    fun setCurrentPage(page: Int) {
        if (page in pages.indices) {
            _currentPage.value = page
        }
    }

    fun completeOnboarding(onCompleted: () -> Unit) {
        viewModelScope.launch {
            preferences.setOnboardingCompleted(true)
            onCompleted()
        }
    }
}
