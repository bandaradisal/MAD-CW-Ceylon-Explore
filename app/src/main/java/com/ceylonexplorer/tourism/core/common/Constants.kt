package com.ceylonexplorer.tourism.core.common

object Constants {
    const val DATABASE_NAME = "ceylon_explorer.db"
    const val PREFERENCES_NAME = "ceylon_explorer_preferences"
    const val KEY_ONBOARDING_COMPLETED = "key_onboarding_completed"
    const val KEY_USER_LOGGED_IN = "key_user_logged_in"
    const val KEY_USER_EMAIL = "key_user_email"
    const val KEY_USER_NAME = "key_user_name"
    const val KEY_GUEST_MODE = "key_guest_mode"
    const val KEY_DARK_THEME = "key_dark_theme"

    // Default Guest ID
    const val GUEST_USER_ID = "guest_user"

    // Sync Status
    const val SYNC_STATUS_SYNCED = "SYNCED"
    const val SYNC_STATUS_PENDING_CREATE = "PENDING_CREATE"
    const val SYNC_STATUS_PENDING_UPDATE = "PENDING_UPDATE"
    const val SYNC_STATUS_PENDING_DELETE = "PENDING_DELETE"

    // QR Code deep link prefix
    const val QR_DEEP_LINK_SCHEME = "ceylonexplorer://destination/"

    // Weather API
    const val OPEN_METEO_BASE_URL = "https://api.open-meteo.com/"
}
