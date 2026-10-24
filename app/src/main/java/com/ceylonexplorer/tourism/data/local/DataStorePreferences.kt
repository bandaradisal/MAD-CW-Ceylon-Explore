package com.ceylonexplorer.tourism.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ceylonexplorer.tourism.core.common.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = Constants.PREFERENCES_NAME)

class DataStorePreferences(private val context: Context) {

    private val onboardingCompletedKey = booleanPreferencesKey(Constants.KEY_ONBOARDING_COMPLETED)
    private val guestModeKey = booleanPreferencesKey(Constants.KEY_GUEST_MODE)
    private val userLoggedInKey = booleanPreferencesKey(Constants.KEY_USER_LOGGED_IN)
    private val userEmailKey = stringPreferencesKey(Constants.KEY_USER_EMAIL)
    private val userNameKey = stringPreferencesKey(Constants.KEY_USER_NAME)
    private val darkThemeKey = booleanPreferencesKey(Constants.KEY_DARK_THEME)

    val isOnboardingCompleted: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[onboardingCompletedKey] ?: false
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[onboardingCompletedKey] = completed
        }
    }

    val isGuestMode: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[guestModeKey] ?: true
    }

    suspend fun setGuestMode(isGuest: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[guestModeKey] = isGuest
        }
    }

    val isUserLoggedIn: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[userLoggedInKey] ?: false
    }

    val userEmail: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[userEmailKey]
    }

    val userName: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[userNameKey]
    }

    val isDarkTheme: Flow<Boolean?> = context.dataStore.data.map { preferences ->
        preferences[darkThemeKey]
    }

    suspend fun setDarkTheme(isDark: Boolean?) {
        context.dataStore.edit { preferences ->
            if (isDark == null) {
                preferences.remove(darkThemeKey)
            } else {
                preferences[darkThemeKey] = isDark
            }
        }
    }

    suspend fun saveUserSession(email: String, name: String) {
        context.dataStore.edit { preferences ->
            preferences[userLoggedInKey] = true
            preferences[guestModeKey] = false
            preferences[userEmailKey] = email
            preferences[userNameKey] = name
        }
    }

    suspend fun clearUserSession() {
        context.dataStore.edit { preferences ->
            preferences[userLoggedInKey] = false
            preferences[guestModeKey] = true
            preferences.remove(userEmailKey)
            preferences.remove(userNameKey)
        }
    }
}
