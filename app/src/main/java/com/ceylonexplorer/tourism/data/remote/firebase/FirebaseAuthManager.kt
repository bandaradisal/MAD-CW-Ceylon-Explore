package com.ceylonexplorer.tourism.data.remote.firebase

import android.content.Context
import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.domain.model.UserProfile
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseAuthManager(private val context: Context) {

    private val isFirebaseAvailable: Boolean
        get() = try {
            FirebaseApp.getApps(context).isNotEmpty()
        } catch (e: Exception) {
            false
        }

    private val auth: FirebaseAuth?
        get() = if (isFirebaseAvailable) {
            try {
                FirebaseAuth.getInstance()
            } catch (e: Exception) {
                null
            }
        } else null

    val currentUser: UserProfile?
        get() {
            val user = auth?.currentUser ?: return null
            return UserProfile(
                uid = user.uid,
                email = user.email ?: "",
                displayName = user.displayName ?: "Traveler",
                photoUrl = user.photoUrl?.toString(),
                isGuest = false
            )
        }

    val authStateFlow: Flow<UserProfile?> = callbackFlow {
        val currentAuth = auth
        if (currentAuth == null) {
            trySend(null)
            awaitClose { }
            return@callbackFlow
        }

        val listener = FirebaseAuth.AuthStateListener { fbAuth ->
            val user = fbAuth.currentUser
            val profile = user?.let {
                UserProfile(
                    uid = it.uid,
                    email = it.email ?: "",
                    displayName = it.displayName ?: "Traveler",
                    photoUrl = it.photoUrl?.toString(),
                    isGuest = false
                )
            }
            trySend(profile)
        }

        currentAuth.addAuthStateListener(listener)
        awaitClose { currentAuth.removeAuthStateListener(listener) }
    }

    suspend fun register(name: String, email: String, password: String): Resource<UserProfile> {
        val currentAuth = auth ?: return Resource.Error("Firebase is not configured yet. See FIREBASE_SETUP.md for setup instructions.")

        return try {
            val result = currentAuth.createUserWithEmailAndPassword(email, password).await()
            val user: FirebaseUser? = result.user

            if (user != null) {
                // Update display name
                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(name)
                    .build()
                user.updateProfile(profileUpdates).await()

                val profile = UserProfile(
                    uid = user.uid,
                    email = user.email ?: email,
                    displayName = name,
                    isGuest = false
                )
                Resource.Success(profile)
            } else {
                Resource.Error("Registration succeeded but user profile was null.")
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Registration failed.")
        }
    }

    suspend fun login(email: String, password: String): Resource<UserProfile> {
        val currentAuth = auth ?: return Resource.Error("Firebase is not configured yet. See FIREBASE_SETUP.md for setup instructions.")

        return try {
            val result = currentAuth.signInWithEmailAndPassword(email, password).await()
            val user: FirebaseUser? = result.user

            if (user != null) {
                val profile = UserProfile(
                    uid = user.uid,
                    email = user.email ?: email,
                    displayName = user.displayName ?: "Traveler",
                    photoUrl = user.photoUrl?.toString(),
                    isGuest = false
                )
                Resource.Success(profile)
            } else {
                Resource.Error("Login succeeded but user profile was null.")
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Invalid email or password.")
        }
    }

    suspend fun sendPasswordReset(email: String): Resource<Unit> {
        val currentAuth = auth ?: return Resource.Error("Firebase is not configured yet.")

        return try {
            currentAuth.sendPasswordResetEmail(email).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to send reset email.")
        }
    }

    fun logout() {
        try {
            auth?.signOut()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
