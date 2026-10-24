package com.ceylonexplorer.tourism.core.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object Login : Screen("login")
    data object Register : Screen("register")

    // Bottom Navigation destinations
    data object Home : Screen("home")
    data object Nearby : Screen("nearby")
    data object MyTrips : Screen("my_trips")
    data object Favorites : Screen("favorites")
    data object Profile : Screen("profile")

    // Feature destinations
    data object Search : Screen("search")
    data object DestinationDetail : Screen("destination_detail/{destinationId}") {
        fun createRoute(destinationId: String): String = "destination_detail/$destinationId"
    }
    data object TripPlanner : Screen("trip_planner?tripId={tripId}") {
        fun createRoute(tripId: String? = null): String =
            if (tripId.isNullOrBlank()) "trip_planner" else "trip_planner?tripId=$tripId"
    }
    data object TripDetail : Screen("trip_detail/{tripId}") {
        fun createRoute(tripId: String): String = "trip_detail/$tripId"
    }
    data object JournalList : Screen("journal_list")
    data object AddEditJournal : Screen("add_edit_journal?journalId={journalId}&destId={destId}") {
        fun createRoute(journalId: String? = null, destId: String? = null): String {
            val q1 = if (journalId != null) "journalId=$journalId" else ""
            val q2 = if (destId != null) "destId=$destId" else ""
            val query = listOf(q1, q2).filter { it.isNotEmpty() }.joinToString("&")
            return if (query.isEmpty()) "add_edit_journal" else "add_edit_journal?$query"
        }
    }
    data object CameraCapture : Screen("camera_capture")
    data object QRScanner : Screen("qr_scanner")
    data object Settings : Screen("settings")
    data object MapView : Screen("map_view?lat={lat}&lon={lon}&title={title}") {
        fun createRoute(lat: Double, lon: Double, title: String): String =
            "map_view?lat=$lat&lon=$lon&title=${java.net.URLEncoder.encode(title, "UTF-8")}"
    }
}
