package com.ceylonexplorer.tourism.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ceylonexplorer.tourism.core.navigation.Screen
import com.ceylonexplorer.tourism.domain.model.Category
import com.ceylonexplorer.tourism.ui.components.CategoryChip
import com.ceylonexplorer.tourism.ui.components.DestinationCard
import com.ceylonexplorer.tourism.ui.components.DestinationSearchBar
import com.ceylonexplorer.tourism.ui.components.EmptyState
import com.ceylonexplorer.tourism.ui.components.NetworkStatusIndicator
import com.ceylonexplorer.tourism.ui.components.TourismBottomNavigation
import com.ceylonexplorer.tourism.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToDestination: (String) -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToQRScanner: () -> Unit,
    onNavigateToCamera: () -> Unit,
    onNavigateToNearby: () -> Unit,
    onNavigateToTab: (String) -> Unit
) {
    val destinations by viewModel.destinations.collectAsState()
    val featuredDestinations by viewModel.featuredDestinations.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()

    val categories = Category.entries.map { it.displayName }

    Scaffold(
        bottomBar = {
            TourismBottomNavigation(
                currentRoute = Screen.Home.route,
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
            // Offline Status Bar
            NetworkStatusIndicator(isOnline = isOnline)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // Header & Greeting
                item {
                    Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Ayubowan, $userName 👋",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Ceylon Explorer",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }

                            // Quick QR scan icon button
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 2.dp,
                                modifier = Modifier.size(48.dp)
                            ) {
                                IconButton(onClick = onNavigateToQRScanner) {
                                    Icon(
                                        imageVector = Icons.Default.QrCodeScanner,
                                        contentDescription = "Scan QR",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Search Bar (clicking navigates to full search & filters)
                        DestinationSearchBar(
                            query = "",
                            onQueryChange = {},
                            enabled = false,
                            onClick = onNavigateToSearch
                        )
                    }
                }

                // Quick Action Cards (QR Scanner, Camera, Nearby)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionItem(
                            title = "Nearby GPS",
                            icon = Icons.Default.NearMe,
                            onClick = onNavigateToNearby,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionItem(
                            title = "QR Guide",
                            icon = Icons.Default.QrCodeScanner,
                            onClick = onNavigateToQRScanner,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionItem(
                            title = "Photo Log",
                            icon = Icons.Default.CameraAlt,
                            onClick = onNavigateToCamera,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Category Filter Chips
                item {
                    val scrollState = rememberScrollState()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                            .horizontalScroll(scrollState)
                            .padding(horizontal = 20.dp)
                    ) {
                        categories.forEach { cat ->
                            CategoryChip(
                                name = cat,
                                isSelected = selectedCategory == cat,
                                onSelected = { viewModel.selectCategory(cat) }
                            )
                        }
                    }
                }

                // Featured Destinations Section (when "All" is selected)
                if (selectedCategory == "All" && featuredDestinations.isNotEmpty()) {
                    item {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Featured Highlights",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "${featuredDestinations.size} places",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.padding(bottom = 16.dp)
                            ) {
                                items(featuredDestinations, key = { it.id }) { dest ->
                                    DestinationCard(
                                        destination = dest,
                                        onCardClick = { onNavigateToDestination(dest.id) },
                                        onFavoriteClick = { viewModel.toggleFavorite(dest.id) },
                                        modifier = Modifier.width(280.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Destinations Section Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (selectedCategory == "All") "Popular Sri Lanka Attractions" else "$selectedCategory Places",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${destinations.size} places",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Destinations List
                if (destinations.isEmpty()) {
                    item {
                        EmptyState(
                            title = "No destinations found",
                            message = "No attractions match the selected filter category.",
                            modifier = Modifier.padding(top = 40.dp)
                        )
                    }
                } else {
                    items(destinations, key = { it.id }) { dest ->
                        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                            DestinationCard(
                                destination = dest,
                                onCardClick = { onNavigateToDestination(dest.id) },
                                onFavoriteClick = { viewModel.toggleFavorite(dest.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionItem(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
