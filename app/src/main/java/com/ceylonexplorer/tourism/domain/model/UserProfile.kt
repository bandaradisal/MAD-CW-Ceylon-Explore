package com.ceylonexplorer.tourism.domain.model

data class UserProfile(
    val uid: String,
    val email: String,
    val displayName: String,
    val photoUrl: String? = null,
    val isGuest: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val isAdmin: Boolean
        get() = email.contains("admin", ignoreCase = true) ||
                email.endsWith("@ceylonexplorer.com") ||
                displayName.contains("Admin", ignoreCase = true)
}
