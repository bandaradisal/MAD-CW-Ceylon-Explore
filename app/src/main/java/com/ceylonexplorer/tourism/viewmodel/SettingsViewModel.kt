package com.ceylonexplorer.tourism.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ceylonexplorer.tourism.data.local.DataStorePreferences
import com.ceylonexplorer.tourism.domain.repository.AuthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val preferences: DataStorePreferences,
    private val authRepository: AuthRepository
) : ViewModel() {

    val isDarkTheme: StateFlow<Boolean?> = preferences.isDarkTheme
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun setDarkTheme(isDark: Boolean?) {
        viewModelScope.launch {
            preferences.setDarkTheme(isDark)
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}
