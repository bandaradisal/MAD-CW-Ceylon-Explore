package com.ceylonexplorer.tourism.data.repository

import com.ceylonexplorer.tourism.core.common.Constants
import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.data.local.DataStorePreferences
import com.ceylonexplorer.tourism.data.remote.firebase.FirebaseAuthManager
import com.ceylonexplorer.tourism.domain.model.UserProfile
import com.ceylonexplorer.tourism.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class AuthRepositoryImpl(
    private val authManager: FirebaseAuthManager,
    private val preferences: DataStorePreferences
) : AuthRepository {

    override val currentUser: UserProfile?
        get() = authManager.currentUser

    override val isGuestMode: Flow<Boolean> = preferences.isGuestMode

    override val authStateFlow: Flow<UserProfile?> = combine(
        authManager.authStateFlow,
        preferences.isGuestMode
    ) { firebaseUser, isGuest ->
        if (firebaseUser != null) {
            firebaseUser
        } else if (isGuest) {
            UserProfile(
                uid = Constants.GUEST_USER_ID,
                email = "guest@ceylonexplorer.local",
                displayName = "Guest Explorer",
                isGuest = true
            )
        } else {
            null
        }
    }

    override suspend fun register(name: String, email: String, pass: String): Resource<UserProfile> {
        val result = authManager.register(name, email, pass)
        if (result is Resource.Success) {
            preferences.saveUserSession(email, name)
        }
        return result
    }

    override suspend fun login(email: String, pass: String): Resource<UserProfile> {
        val result = authManager.login(email, pass)
        if (result is Resource.Success) {
            preferences.saveUserSession(email, result.data.displayName)
        }
        return result
    }

    override suspend fun sendPasswordReset(email: String): Resource<Unit> {
        return authManager.sendPasswordReset(email)
    }

    override suspend fun continueAsGuest(): UserProfile {
        preferences.setGuestMode(true)
        return UserProfile(
            uid = Constants.GUEST_USER_ID,
            email = "guest@ceylonexplorer.local",
            displayName = "Guest Explorer",
            isGuest = true
        )
    }

    override suspend fun logout() {
        authManager.logout()
        preferences.clearUserSession()
    }
}
