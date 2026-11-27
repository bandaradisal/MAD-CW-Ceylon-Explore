package com.ceylonexplorer.tourism.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ceylonexplorer.tourism.core.common.Constants
import com.ceylonexplorer.tourism.viewmodel.DestinationManagementViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditDestinationScreen(
    destinationId: String? = null,
    viewModel: DestinationManagementViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val isEditing = !destinationId.isNullOrBlank()

    var name by remember { mutableStateOf("") }
    var idSlug by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("Matale") }
    var province by remember { mutableStateOf("Central") }
    var category by remember { mutableStateOf("Historical Places") }
    var description by remember { mutableStateOf("") }
    var highlightsText by remember { mutableStateOf("") }
    var latitudeText by remember { mutableStateOf("7.9570") }
    var longitudeText by remember { mutableStateOf("80.7603") }
    var imageReference by remember { mutableStateOf("sigiriya") }
    var entryFee by remember { mutableStateOf("Locals: Rs. 100 / Foreigners: $30") }
    var openingHours by remember { mutableStateOf("6:30 AM - 6:00 PM") }
    var featured by remember { mutableStateOf(false) }
    var isPublished by remember { mutableStateOf(true) }

    var categoryExpanded by remember { mutableStateOf(false) }
    var districtExpanded by remember { mutableStateOf(false) }
    var provinceExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(destinationId, uiState.destinations) {
        if (!destinationId.isNullOrBlank()) {
            val dest = uiState.destinations.find { it.id == destinationId }
            if (dest != null) {
                name = dest.name
                idSlug = dest.id
                district = dest.district
                province = dest.province
                category = dest.category
                description = dest.description
                highlightsText = dest.highlights.joinToString("\n")
                latitudeText = dest.latitude.toString()
                longitudeText = dest.longitude.toString()
                imageReference = dest.imageReference
                entryFee = dest.entryFee
                openingHours = dest.openingHours
                featured = dest.featured
                isPublished = dest.isPublished
            }
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
            viewModel.clearMessages()
        }
    }

    val sriLankanDistricts = listOf(
        "Ampara", "Anuradhapura", "Badulla", "Batticaloa", "Colombo", "Galle",
        "Gampaha", "Hambantota", "Jaffna", "Kalutara", "Kandy", "Kegalle",
        "Kilinochchi", "Kurunegala", "Mannar", "Matale", "Matara", "Monaragala",
        "Mullaitivu", "Nuwara Eliya", "Polonnaruwa", "Puttalam", "Ratnapura",
        "Trincomalee", "Vavuniya"
    )

    val sriLankanProvinces = listOf(
        "Central", "Eastern", "Northern", "North Central", "North Western",
        "Sabaragamuwa", "Southern", "Uva", "Western"
    )

    val categories = listOf(
        "Historical Places", "Religious Places", "Mountains", "Beaches",
        "Wildlife", "Adventure", "Waterfalls", "Nature"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditing) "Edit Destination" else "New Destination",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val lat = latitudeText.toDoubleOrNull() ?: 7.0
                            val lon = longitudeText.toDoubleOrNull() ?: 80.0
                            val highlightsList = highlightsText.split("\n", "||", ",")
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }

                            val success = viewModel.saveDestination(
                                id = idSlug,
                                name = name,
                                district = district,
                                province = province,
                                category = category,
                                description = description,
                                highlights = highlightsList,
                                latitude = lat,
                                longitude = lon,
                                imageReference = imageReference,
                                entryFee = entryFee,
                                openingHours = openingHours,
                                featured = featured,
                                isPublished = isPublished
                            )
                            if (success) {
                                onNavigateBack()
                            }
                        }
                    ) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = "Save Destination")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Card 1: Basic Information
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "BASIC DESTINATION DETAILS",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            if (!isEditing) {
                                idSlug = it.lowercase().replace("[^a-z0-9]+".toRegex(), "_").trim('_')
                            }
                        },
                        label = { Text("Destination Name *") },
                        placeholder = { Text("e.g. Pidurangala Rock") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = idSlug,
                        onValueChange = { idSlug = it },
                        label = { Text("Unique ID / QR Slug *") },
                        placeholder = { Text("e.g. pidurangala_rock") },
                        supportingText = {
                            Text("QR Code: ${Constants.QR_DEEP_LINK_SCHEME}${idSlug.ifBlank { "id" }}")
                        },
                        enabled = !isEditing,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Category Dropdown
                    ExposedDropdownMenuBox(
                        expanded = categoryExpanded,
                        onExpandedChange = { categoryExpanded = !categoryExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = category,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category") },
                            leadingIcon = { Icon(imageVector = Icons.Default.Category, contentDescription = null) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = categoryExpanded,
                            onDismissRequest = { categoryExpanded = false }
                        ) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat) },
                                    onClick = {
                                        category = cat
                                        categoryExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // District & Province Dropdowns
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ExposedDropdownMenuBox(
                            expanded = districtExpanded,
                            onExpandedChange = { districtExpanded = !districtExpanded },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = district,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("District") },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = districtExpanded,
                                onDismissRequest = { districtExpanded = false }
                            ) {
                                sriLankanDistricts.forEach { dist ->
                                    DropdownMenuItem(
                                        text = { Text(dist) },
                                        onClick = {
                                            district = dist
                                            districtExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        ExposedDropdownMenuBox(
                            expanded = provinceExpanded,
                            onExpandedChange = { provinceExpanded = !provinceExpanded },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = province,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Province") },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = provinceExpanded,
                                onDismissRequest = { provinceExpanded = false }
                            ) {
                                sriLankanProvinces.forEach { prov ->
                                    DropdownMenuItem(
                                        text = { Text(prov) },
                                        onClick = {
                                            province = prov
                                            provinceExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Detailed Description *") },
                        placeholder = { Text("Describe the cultural, historical, or scenic significance...") },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = highlightsText,
                        onValueChange = { highlightsText = it },
                        label = { Text("Key Highlights (one per line)") },
                        placeholder = { Text("360 Degree Sunrise View\nAncient Cave Monastery\nPanoramic Sigiriya Vista") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Card 2: Coordinates & Practical Details
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "GEOGRAPHIC COORDINATES & TIMINGS",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = latitudeText,
                            onValueChange = { latitudeText = it },
                            label = { Text("Latitude (°N)") },
                            placeholder = { Text("7.9570") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = longitudeText,
                            onValueChange = { longitudeText = it },
                            label = { Text("Longitude (°E)") },
                            placeholder = { Text("80.7603") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = entryFee,
                        onValueChange = { entryFee = it },
                        label = { Text("Entry Fee & Tickets") },
                        placeholder = { Text("e.g. Free Entry, or Foreigners: $30 / Locals: Rs. 100") },
                        leadingIcon = { Icon(imageVector = Icons.Default.AttachMoney, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = openingHours,
                        onValueChange = { openingHours = it },
                        label = { Text("Visiting & Opening Hours") },
                        placeholder = { Text("e.g. 6:00 AM - 6:00 PM Daily") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Schedule, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = imageReference,
                        onValueChange = { imageReference = it },
                        label = { Text("Image Reference / Asset Key") },
                        placeholder = { Text("e.g. sigiriya, temple_tooth, or URL") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Image, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Card 3: Publishing Controls
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "VISIBILITY & PUBLISHING CONTROLS",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Publish Destination", fontWeight = FontWeight.Bold)
                            Text(
                                text = "When enabled, visible to all tourists on Home Discover, Nearby, and Search.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Switch(checked = isPublished, onCheckedChange = { isPublished = it })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Featured Attraction", fontWeight = FontWeight.Bold)
                            Text(
                                text = "Showcase in the top hero banner carousel on the Discover screen.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Switch(checked = featured, onCheckedChange = { featured = it })
                    }
                }
            }

            // Save Destination Button
            Button(
                onClick = {
                    val lat = latitudeText.toDoubleOrNull() ?: 7.0
                    val lon = longitudeText.toDoubleOrNull() ?: 80.0
                    val highlightsList = highlightsText.split("\n", "||", ",")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }

                    val success = viewModel.saveDestination(
                        id = idSlug,
                        name = name,
                        district = district,
                        province = province,
                        category = category,
                        description = description,
                        highlights = highlightsList,
                        latitude = lat,
                        longitude = lon,
                        imageReference = imageReference,
                        entryFee = entryFee,
                        openingHours = openingHours,
                        featured = featured,
                        isPublished = isPublished
                    )
                    if (success) {
                        onNavigateBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(imageVector = Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isEditing) "Update Destination" else "Save & Publish Destination",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

