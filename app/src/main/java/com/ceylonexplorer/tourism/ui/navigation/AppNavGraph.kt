package com.ceylonexplorer.tourism.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.ceylonexplorer.tourism.core.navigation.Screen
import com.ceylonexplorer.tourism.di.AppContainer
import com.ceylonexplorer.tourism.ui.auth.LoginScreen
import com.ceylonexplorer.tourism.ui.auth.RegisterScreen
import com.ceylonexplorer.tourism.ui.camera.CameraCaptureScreen
import com.ceylonexplorer.tourism.ui.destination.DestinationDetailScreen
import com.ceylonexplorer.tourism.ui.favorites.FavoritesScreen
import com.ceylonexplorer.tourism.ui.home.HomeScreen
import com.ceylonexplorer.tourism.ui.journal.AddEditJournalScreen
import com.ceylonexplorer.tourism.ui.journal.JournalListScreen
import com.ceylonexplorer.tourism.ui.map.MapScreen
import com.ceylonexplorer.tourism.ui.nearby.NearbyScreen
import com.ceylonexplorer.tourism.ui.onboarding.OnboardingScreen
import com.ceylonexplorer.tourism.ui.profile.ProfileScreen
import com.ceylonexplorer.tourism.ui.qr.QRScannerScreen
import com.ceylonexplorer.tourism.ui.search.SearchScreen
import com.ceylonexplorer.tourism.ui.settings.SettingsScreen
import com.ceylonexplorer.tourism.ui.splash.SplashScreen
import com.ceylonexplorer.tourism.ui.admin.AddEditDestinationScreen
import com.ceylonexplorer.tourism.ui.admin.DestinationManagementScreen
import com.ceylonexplorer.tourism.ui.ai.AiTravelAssistantScreen
import com.ceylonexplorer.tourism.ui.facilities.TouristFacilitiesScreen
import com.ceylonexplorer.tourism.ui.trips.MyTripsScreen
import com.ceylonexplorer.tourism.ui.trips.TripBudgetScreen
import com.ceylonexplorer.tourism.ui.trips.TripDetailScreen
import com.ceylonexplorer.tourism.ui.trips.TripPlannerScreen
import com.ceylonexplorer.tourism.viewmodel.AppViewModelFactory
import com.ceylonexplorer.tourism.viewmodel.AiTravelAssistantViewModel
import com.ceylonexplorer.tourism.viewmodel.AuthViewModel
import com.ceylonexplorer.tourism.viewmodel.BudgetViewModel
import com.ceylonexplorer.tourism.viewmodel.DestinationDetailViewModel
import com.ceylonexplorer.tourism.viewmodel.DestinationManagementViewModel
import com.ceylonexplorer.tourism.viewmodel.FavoritesViewModel
import com.ceylonexplorer.tourism.viewmodel.HomeViewModel
import com.ceylonexplorer.tourism.viewmodel.JournalViewModel
import com.ceylonexplorer.tourism.viewmodel.NearbyViewModel
import com.ceylonexplorer.tourism.viewmodel.OnboardingViewModel
import com.ceylonexplorer.tourism.viewmodel.ProfileViewModel
import com.ceylonexplorer.tourism.viewmodel.SearchViewModel
import com.ceylonexplorer.tourism.viewmodel.SettingsViewModel
import com.ceylonexplorer.tourism.viewmodel.SplashViewModel
import com.ceylonexplorer.tourism.viewmodel.TouristFacilitiesViewModel
import com.ceylonexplorer.tourism.viewmodel.TripViewModel

@Composable
fun AppNavGraph(
    navController: NavHostController,
    appContainer: AppContainer,
    modifier: Modifier = Modifier
) {
    val factory = AppViewModelFactory(appContainer)

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        // SCREEN 01: Splash Screen
        composable(Screen.Splash.route) {
            val splashViewModel: SplashViewModel = viewModel(factory = factory)
            SplashScreen(
                viewModel = splashViewModel,
                onNavigateToOnboarding = {
                    navController.navigate(Screen.Onboarding.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // SCREEN 02: Onboarding
        composable(Screen.Onboarding.route) {
            val onboardingViewModel: OnboardingViewModel = viewModel(factory = factory)
            OnboardingScreen(
                viewModel = onboardingViewModel,
                onFinishOnboarding = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        // SCREEN 03: Login
        composable(Screen.Login.route) {
            val authViewModel: AuthViewModel = viewModel(factory = factory)
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        // SCREEN 04: Registration
        composable(Screen.Register.route) {
            val authViewModel: AuthViewModel = viewModel(factory = factory)
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // SCREEN 05: Home / Discover (Bottom Navigation Tab 1)
        composable(Screen.Home.route) {
            val homeViewModel: HomeViewModel = viewModel(factory = factory)
            HomeScreen(
                viewModel = homeViewModel,
                onNavigateToDestination = { destId ->
                    navController.navigate(Screen.DestinationDetail.createRoute(destId))
                },
                onNavigateToSearch = {
                    navController.navigate(Screen.Search.route)
                },
                onNavigateToQRScanner = {
                    navController.navigate(Screen.QRScanner.route)
                },
                onNavigateToCamera = {
                    navController.navigate(Screen.CameraCapture.route)
                },
                onNavigateToNearby = {
                    navController.navigate(Screen.Nearby.route)
                },
                onNavigateToTab = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        // SCREEN 06: Search & Filters
        composable(Screen.Search.route) {
            val searchViewModel: SearchViewModel = viewModel(factory = factory)
            SearchScreen(
                viewModel = searchViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDestination = { destId ->
                    navController.navigate(Screen.DestinationDetail.createRoute(destId))
                }
            )
        }

        // SCREEN 07: Destination Details
        composable(
            route = Screen.DestinationDetail.route,
            arguments = listOf(navArgument("destinationId") { type = NavType.StringType })
        ) { backStackEntry ->
            val destinationId = backStackEntry.arguments?.getString("destinationId") ?: ""
            val detailViewModel: DestinationDetailViewModel = viewModel(factory = factory)
            DestinationDetailScreen(
                destinationId = destinationId,
                viewModel = detailViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToMapView = { lat, lon, title ->
                    navController.navigate(Screen.MapView.createRoute(lat, lon, title))
                },
                onNavigateToFacilities = { destId ->
                    navController.navigate(Screen.TouristFacilities.createRoute(destId = destId))
                }
            )
        }

        // SCREEN 08: Favorites (Bottom Navigation Tab 4)
        composable(Screen.Favorites.route) {
            val favoritesViewModel: FavoritesViewModel = viewModel(factory = factory)
            FavoritesScreen(
                viewModel = favoritesViewModel,
                onNavigateToDestination = { destId ->
                    navController.navigate(Screen.DestinationDetail.createRoute(destId))
                },
                onNavigateToTab = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onExploreClicked = {
                    navController.navigate(Screen.Home.route)
                }
            )
        }

        // SCREEN 09: Trip Planner (Create / Edit Itinerary)
        composable(
            route = Screen.TripPlanner.route,
            arguments = listOf(navArgument("tripId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getString("tripId")
            val tripViewModel: TripViewModel = viewModel(factory = factory)
            TripPlannerScreen(
                tripId = tripId,
                viewModel = tripViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // SCREEN 10: My Trips (Bottom Navigation Tab 3)
        composable(Screen.MyTrips.route) {
            val tripViewModel: TripViewModel = viewModel(factory = factory)
            MyTripsScreen(
                viewModel = tripViewModel,
                onNavigateToCreateTrip = {
                    navController.navigate(Screen.TripPlanner.createRoute(null))
                },
                onNavigateToAiAssistant = {
                    navController.navigate(Screen.AiTravelAssistant.route)
                },
                onNavigateToEditTrip = { tripId ->
                    navController.navigate(Screen.TripPlanner.createRoute(tripId))
                },
                onNavigateToTripDetail = { tripId ->
                    navController.navigate(Screen.TripDetail.createRoute(tripId))
                },
                onNavigateToTab = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        // SCREEN 10b: Trip Detail Screen
        composable(
            route = Screen.TripDetail.route,
            arguments = listOf(navArgument("tripId") { type = NavType.StringType })
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getString("tripId") ?: ""
            val tripViewModel: TripViewModel = viewModel(factory = factory)
            TripDetailScreen(
                tripId = tripId,
                viewModel = tripViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEditTrip = { id ->
                    navController.navigate(Screen.TripPlanner.createRoute(id))
                },
                onNavigateToDestination = { destId ->
                    navController.navigate(Screen.DestinationDetail.createRoute(destId))
                },
                onNavigateToBudget = { id ->
                    navController.navigate(Screen.TripBudget.createRoute(id))
                }
            )
        }

        // SCREEN 10c: Smart Trip Budget Planner
        composable(
            route = Screen.TripBudget.route,
            arguments = listOf(navArgument("tripId") { type = NavType.StringType })
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getString("tripId") ?: ""
            val budgetViewModel: BudgetViewModel = viewModel(factory = factory)
            TripBudgetScreen(
                tripId = tripId,
                viewModel = budgetViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // SCREEN 11: Nearby Attractions (Bottom Navigation Tab 2)
        composable(Screen.Nearby.route) {
            val nearbyViewModel: NearbyViewModel = viewModel(factory = factory)
            NearbyScreen(
                viewModel = nearbyViewModel,
                onNavigateToDestination = { destId ->
                    navController.navigate(Screen.DestinationDetail.createRoute(destId))
                },
                onNavigateToTab = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        // SCREEN 12: Map Screen
        composable(
            route = Screen.MapView.route,
            arguments = listOf(
                navArgument("lat") { type = NavType.FloatType; defaultValue = 7.8731f },
                navArgument("lon") { type = NavType.FloatType; defaultValue = 80.7718f },
                navArgument("title") { type = NavType.StringType; defaultValue = "Sri Lanka" }
            )
        ) { backStackEntry ->
            val lat = backStackEntry.arguments?.getFloat("lat")?.toDouble() ?: 7.8731
            val lon = backStackEntry.arguments?.getFloat("lon")?.toDouble() ?: 80.7718
            val title = backStackEntry.arguments?.getString("title") ?: "Sri Lanka"
            MapScreen(
                latitude = lat,
                longitude = lon,
                destinationTitle = Uri.decode(title),
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // SCREEN 13: Travel Journal List
        composable(Screen.JournalList.route) {
            val journalViewModel: JournalViewModel = viewModel(factory = factory)
            JournalListScreen(
                viewModel = journalViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddJournal = {
                    navController.navigate(Screen.AddEditJournal.createRoute())
                },
                onNavigateToEditJournal = { journalId ->
                    navController.navigate(Screen.AddEditJournal.createRoute(journalId = journalId))
                }
            )
        }

        // SCREEN 13b: Add/Edit Journal Entry
        composable(
            route = Screen.AddEditJournal.route,
            arguments = listOf(
                navArgument("journalId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("destId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val journalId = backStackEntry.arguments?.getString("journalId")
            val destId = backStackEntry.arguments?.getString("destId")
            val journalViewModel: JournalViewModel = viewModel(factory = factory)
            AddEditJournalScreen(
                journalId = journalId,
                prefilledDestinationId = destId,
                viewModel = journalViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCamera = {
                    navController.navigate(Screen.CameraCapture.route)
                }
            )
        }

        // SCREEN 14: Camera Capture (CameraX)
        composable(Screen.CameraCapture.route) {
            CameraCaptureScreen(
                onPhotoConfirmed = { capturedUri ->
                    // Set photo result in previous backstack entry
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("captured_photo_uri", capturedUri.toString())
                    navController.popBackStack()
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // SCREEN 15: QR Scanner (ML Kit)
        composable(Screen.QRScanner.route) {
            QRScannerScreen(
                onDestinationScanned = { destinationId ->
                    navController.navigate(Screen.DestinationDetail.createRoute(destinationId)) {
                        popUpTo(Screen.QRScanner.route) { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // SCREEN 16: Profile (Bottom Navigation Tab 5)
        composable(Screen.Profile.route) {
            val profileViewModel: ProfileViewModel = viewModel(factory = factory)
            ProfileScreen(
                viewModel = profileViewModel,
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onNavigateToJournalList = {
                    navController.navigate(Screen.JournalList.route)
                },
                onNavigateToFacilities = {
                    navController.navigate(Screen.TouristFacilities.createRoute())
                },
                onNavigateToAdmin = {
                    navController.navigate(Screen.AdminDestinationManagement.route)
                },
                onNavigateToTab = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        // SCREEN 17: Tourist Facilities & Essential Services
        composable(
            route = Screen.TouristFacilities.route,
            arguments = listOf(
                navArgument("destId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("category") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val destId = backStackEntry.arguments?.getString("destId")
            val category = backStackEntry.arguments?.getString("category")
            val facilitiesViewModel: TouristFacilitiesViewModel = viewModel(factory = factory)
            TouristFacilitiesScreen(
                destinationId = destId,
                initialCategoryName = category,
                viewModel = facilitiesViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // SCREEN 18: Administrator Destination Management
        composable(Screen.AdminDestinationManagement.route) {
            val adminViewModel: DestinationManagementViewModel = viewModel(factory = factory)
            DestinationManagementScreen(
                viewModel = adminViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddDestination = {
                    navController.navigate(Screen.AdminAddEditDestination.createRoute(null))
                },
                onNavigateToEditDestination = { id ->
                    navController.navigate(Screen.AdminAddEditDestination.createRoute(id))
                }
            )
        }

        // SCREEN 19: Administrator Add / Edit Destination
        composable(
            route = Screen.AdminAddEditDestination.route,
            arguments = listOf(
                navArgument("destId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val destId = backStackEntry.arguments?.getString("destId")
            val adminViewModel: DestinationManagementViewModel = viewModel(factory = factory)
            AddEditDestinationScreen(
                destinationId = destId,
                viewModel = adminViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // SCREEN 20: Settings & About
        composable(Screen.Settings.route) {
            val settingsViewModel: SettingsViewModel = viewModel(factory = factory)
            SettingsScreen(
                viewModel = settingsViewModel,
                onNavigateBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        // SCREEN 21: AI Travel Assistant
        composable(Screen.AiTravelAssistant.route) {
            val aiViewModel: AiTravelAssistantViewModel = viewModel(factory = factory)
            AiTravelAssistantScreen(
                viewModel = aiViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
