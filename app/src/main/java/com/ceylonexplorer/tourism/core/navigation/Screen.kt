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
    data object TripBudget : Screen("trip_budget/{tripId}") {
        fun createRoute(tripId: String): String = "trip_budget/$tripId"
    }
    data object TouristFacilities : Screen("tourist_facilities?destId={destId}&category={category}") {
        fun createRoute(destId: String? = null, category: String? = null): String {
            val q1 = if (!destId.isNullOrBlank()) "destId=$destId" else ""
            val q2 = if (!category.isNullOrBlank()) "category=$category" else ""
            val query = listOf(q1, q2).filter { it.isNotEmpty() }.joinToString("&")
            return if (query.isEmpty()) "tourist_facilities" else "tourist_facilities?$query"
        }
    }
    data object AiTravelAssistant : Screen("ai_travel_assistant")
    data object AdminDestinationManagement : Screen("admin_destinations")
    data object AdminAddEditDestination : Screen("admin_add_edit_destination?destId={destId}") {
        fun createRoute(destId: String? = null): String =
            if (destId.isNullOrBlank()) "admin_add_edit_destination" else "admin_add_edit_destination?destId=$destId"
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
