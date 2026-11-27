package com.ceylonexplorer.tourism.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ceylonexplorer.tourism.di.AppContainer

class AppViewModelFactory(
    private val appContainer: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> {
                SplashViewModel(appContainer.preferences, appContainer.authRepository) as T
            }
            modelClass.isAssignableFrom(OnboardingViewModel::class.java) -> {
                OnboardingViewModel(appContainer.preferences) as T
            }
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(appContainer.authRepository) as T
            }
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> {
                HomeViewModel(
                    destinationRepository = appContainer.destinationRepository,
                    favoriteRepository = appContainer.favoriteRepository,
                    authRepository = appContainer.authRepository,
                    networkMonitor = appContainer.networkMonitor
                ) as T
            }
            modelClass.isAssignableFrom(SearchViewModel::class.java) -> {
                SearchViewModel(
                    destinationRepository = appContainer.destinationRepository,
                    favoriteRepository = appContainer.favoriteRepository,
                    authRepository = appContainer.authRepository
                ) as T
            }
            modelClass.isAssignableFrom(DestinationDetailViewModel::class.java) -> {
                DestinationDetailViewModel(
                    destinationRepository = appContainer.destinationRepository,
                    favoriteRepository = appContainer.favoriteRepository,
                    weatherRepository = appContainer.weatherRepository,
                    tripRepository = appContainer.tripRepository,
                    authRepository = appContainer.authRepository
                ) as T
            }
            modelClass.isAssignableFrom(FavoritesViewModel::class.java) -> {
                FavoritesViewModel(
                    favoriteRepository = appContainer.favoriteRepository,
                    authRepository = appContainer.authRepository
                ) as T
            }
            modelClass.isAssignableFrom(TripViewModel::class.java) -> {
                TripViewModel(
                    tripRepository = appContainer.tripRepository,
                    destinationRepository = appContainer.destinationRepository,
                    authRepository = appContainer.authRepository
                ) as T
            }
            modelClass.isAssignableFrom(NearbyViewModel::class.java) -> {
                NearbyViewModel(
                    destinationRepository = appContainer.destinationRepository,
                    favoriteRepository = appContainer.favoriteRepository,
                    locationClient = appContainer.locationClient,
                    authRepository = appContainer.authRepository
                ) as T
            }
            modelClass.isAssignableFrom(JournalViewModel::class.java) -> {
                JournalViewModel(
                    journalRepository = appContainer.journalRepository,
                    destinationRepository = appContainer.destinationRepository,
                    authRepository = appContainer.authRepository,
                    locationClient = appContainer.locationClient
                ) as T
            }
            modelClass.isAssignableFrom(ProfileViewModel::class.java) -> {
                ProfileViewModel(
                    authRepository = appContainer.authRepository,
                    favoriteRepository = appContainer.favoriteRepository,
                    tripRepository = appContainer.tripRepository,
                    journalRepository = appContainer.journalRepository,
                    syncManager = appContainer.syncManager
                ) as T
            }
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> {
                SettingsViewModel(
                    preferences = appContainer.preferences,
                    authRepository = appContainer.authRepository
                ) as T
            }
            modelClass.isAssignableFrom(BudgetViewModel::class.java) -> {
                BudgetViewModel(
                    budgetRepository = appContainer.budgetRepository,
                    tripRepository = appContainer.tripRepository,
                    authRepository = appContainer.authRepository
                ) as T
            }
            modelClass.isAssignableFrom(TouristFacilitiesViewModel::class.java) -> {
                TouristFacilitiesViewModel(
                    facilityRepository = appContainer.facilityRepository,
                    destinationRepository = appContainer.destinationRepository,
                    locationClient = appContainer.locationClient
                ) as T
            }
            modelClass.isAssignableFrom(DestinationManagementViewModel::class.java) -> {
                DestinationManagementViewModel(
                    destinationRepository = appContainer.destinationRepository,
                    authRepository = appContainer.authRepository
                ) as T
            }
            modelClass.isAssignableFrom(AiTravelAssistantViewModel::class.java) -> {
                AiTravelAssistantViewModel() as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
