package com.ceylonexplorer.tourism.domain.repository

import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: UserProfile?
    val authStateFlow: Flow<UserProfile?>
    val isGuestMode: Flow<Boolean>
    suspend fun register(name: String, email: String, pass: String): Resource<UserProfile>
    suspend fun login(email: String, pass: String): Resource<UserProfile>
    suspend fun sendPasswordReset(email: String): Resource<Unit>
    suspend fun continueAsGuest(): UserProfile
    suspend fun logout()
}
