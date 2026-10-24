package com.ceylonexplorer.tourism.ui.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ceylonexplorer.tourism.core.navigation.Screen
import com.ceylonexplorer.tourism.ui.components.DestinationCard
import com.ceylonexplorer.tourism.ui.components.EmptyState
import com.ceylonexplorer.tourism.ui.components.TourismBottomNavigation
import com.ceylonexplorer.tourism.viewmodel.FavoritesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    viewModel: FavoritesViewModel,
    onNavigateToDestination: (String) -> Unit,
    onNavigateToTab: (String) -> Unit,
    onExploreClicked: () -> Unit
) {
    val favorites by viewModel.favoriteDestinations.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Saved Favorites",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            TourismBottomNavigation(
                currentRoute = Screen.Favorites.route,
                onNavigateToRoute = onNavigateToTab
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            if (favorites.isEmpty()) {
                EmptyState(
                    title = "No favorites saved yet",
                    message = "Tap the heart icon on any destination in Sri Lanka to save it here for quick offline access.",
                    icon = Icons.Default.FavoriteBorder,
                    actionButtonText = "Discover Destinations",
                    onActionClick = onExploreClicked
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(favorites, key = { it.id }) { dest ->
                        DestinationCard(
                            destination = dest,
                            onCardClick = { onNavigateToDestination(dest.id) },
                            onFavoriteClick = { viewModel.removeFavorite(dest.id) }
                        )
                    }
                }
            }
        }
    }
}
