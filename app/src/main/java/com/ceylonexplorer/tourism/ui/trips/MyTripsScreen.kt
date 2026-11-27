package com.ceylonexplorer.tourism.ui.trips

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardTravel
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ceylonexplorer.tourism.core.navigation.Screen
import com.ceylonexplorer.tourism.domain.model.Trip
import com.ceylonexplorer.tourism.ui.components.ConfirmationDialog
import com.ceylonexplorer.tourism.ui.components.EmptyState
import com.ceylonexplorer.tourism.ui.components.TourismBottomNavigation
import com.ceylonexplorer.tourism.ui.components.TripCard
import com.ceylonexplorer.tourism.viewmodel.TripViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyTripsScreen(
    viewModel: TripViewModel,
    onNavigateToCreateTrip: () -> Unit,
    onNavigateToAiAssistant: () -> Unit,
    onNavigateToEditTrip: (String) -> Unit,
    onNavigateToTripDetail: (String) -> Unit,
    onNavigateToTab: (String) -> Unit
) {
    val trips by viewModel.userTrips.collectAsState()

    var tripToDelete by remember { mutableStateOf<Trip?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "My Sri Lanka Itineraries",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = onNavigateToAiAssistant) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "AI Travel Assistant", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            TourismBottomNavigation(
                currentRoute = Screen.MyTrips.route,
                onNavigateToRoute = onNavigateToTab
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCreateTrip,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Create Trip")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            if (trips.isEmpty()) {
                EmptyState(
                    title = "No trips planned yet",
                    message = "Create your personalized Sri Lankan travel itinerary, select destinations, and keep everything offline.",
                    icon = Icons.Default.CardTravel,
                    actionButtonText = "Plan Your First Trip",
                    onActionClick = onNavigateToCreateTrip
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(trips, key = { it.id }) { trip ->
                        TripCard(
                            trip = trip,
                            onCardClick = { onNavigateToTripDetail(trip.id) },
                            onEditClick = { onNavigateToEditTrip(trip.id) },
                            onDeleteClick = { tripToDelete = trip }
                        )
                    }
                }
            }
        }

        // Deletion confirmation
        tripToDelete?.let { trip ->
            ConfirmationDialog(
                title = "Delete Trip",
                message = "Are you sure you want to delete '${trip.title}'? This action cannot be undone.",
                confirmText = "Delete",
                onConfirm = {
                    viewModel.deleteTrip(trip.id)
                    tripToDelete = null
                },
                onDismiss = { tripToDelete = null }
            )
        }
    }
}
