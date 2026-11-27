package com.ceylonexplorer.tourism.ui.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ceylonexplorer.tourism.domain.model.AiItinerary
import com.ceylonexplorer.tourism.viewmodel.AiAssistantState
import com.ceylonexplorer.tourism.viewmodel.AiTravelAssistantViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiTravelAssistantScreen(
    viewModel: AiTravelAssistantViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var prompt by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Travel Assistant") },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.resetState()
                        onNavigateBack()
                    }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            when (val state = uiState) {
                is AiAssistantState.Idle, is AiAssistantState.Error -> {
                    if (state is AiAssistantState.Error) {
                        Text(
                            text = state.message,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }

                    Text(
                        text = "Describe your ideal Sri Lankan trip:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    OutlinedTextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        placeholder = { Text("E.g., I have 3 days and want to see beaches and cultural sites in the South.") }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.generateItinerary(prompt) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = prompt.isNotBlank()
                    ) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generate Itinerary")
                    }
                }
                is AiAssistantState.Generating -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Gemini Nano is crafting your itinerary...")
                        }
                    }
                }
                is AiAssistantState.Success -> {
                    AiItineraryView(
                        itinerary = state.itinerary,
                        onReset = {
                            prompt = ""
                            viewModel.resetState()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AiItineraryView(itinerary: AiItinerary, onReset: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = itinerary.title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = itinerary.summary, style = MaterialTheme.typography.bodyLarge)
        }

        items(itinerary.days) { day ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Day ${day.dayNumber}: ${day.title}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Morning: ${day.morningActivity}", style = MaterialTheme.typography.bodyMedium)
                    Text("Afternoon: ${day.afternoonActivity}", style = MaterialTheme.typography.bodyMedium)
                    Text("Evening: ${day.eveningActivity}", style = MaterialTheme.typography.bodyMedium)
                    if (day.placesToVisit.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Places to visit: ${day.placesToVisit.joinToString(", ")}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }

        if (itinerary.packingList.isNotEmpty()) {
            item {
                Text("Recommended Packing List", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                itinerary.packingList.forEach { item ->
                    Text("• $item", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        item {
            Button(
                onClick = onReset,
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
            ) {
                Text("Plan Another Trip")
            }
        }
    }
}
