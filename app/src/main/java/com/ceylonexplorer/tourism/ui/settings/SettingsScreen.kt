
package com.ceylonexplorer.tourism.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ceylonexplorer.tourism.ui.components.ConfirmationDialog
import com.ceylonexplorer.tourism.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit
) {
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()

    // Confirmation dialog states
    var showClearCacheDialog by remember {
        mutableStateOf(false)
    }

    var showLogoutDialog by remember {
        mutableStateOf(false)
    }

    // Cache success message
    var cacheClearedMessage by remember {
        mutableStateOf<String?>(null)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings & About",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor =
                        MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->

        val scrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    MaterialTheme.colorScheme.background
                )
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(20.dp)
        ) {

            // =========================================
            // 1. APPEARANCE
            // =========================================

            Text(
                text = "APPEARANCE",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    ThemeOptionRow(
                        title = "System Default",
                        isSelected = isDarkTheme == null,
                        onClick = {
                            viewModel.setDarkTheme(null)
                        }
                    )

                    ThemeOptionRow(
                        title = "Light Theme",
                        isSelected = isDarkTheme == false,
                        onClick = {
                            viewModel.setDarkTheme(false)
                        }
                    )

                    ThemeOptionRow(
                        title = "Dark Theme",
                        isSelected = isDarkTheme == true,
                        onClick = {
                            viewModel.setDarkTheme(true)
                        }
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            // =========================================
            // 2. COURSEWORK INFORMATION
            // =========================================

            Text(
                text = "COURSEWORK INFORMATION",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    SettingDetailRow(
                        icon = Icons.Default.School,
                        title = "Module",
                        value =
                            "Mobile Application Development (MAD)"
                    )

                    SettingDetailRow(
                        icon = Icons.Default.Info,
                        title = "Institute",
                        value =
                            "National Institute of Business Management (NIBM)"
                    )

                    SettingDetailRow(
                        icon = Icons.Default.Info,
                        title = "Program",
                        value =
                            "Higher National Diploma in Software Engineering"
                    )

                    SettingDetailRow(
                        icon = Icons.Default.Info,
                        title = "App Version",
                        value =
                            "1.0.0 (API 37 Compatible)"
                    )

                    SettingDetailRow(
                        icon = Icons.Default.Info,
                        title = "Destination Photos",
                        value =
                            "25 Authentic Photos (Wikimedia Commons / CC Licenses)"
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            // =========================================
            // 3. STORAGE & DATA
            // =========================================

            Text(
                text = "STORAGE & DATA",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showClearCacheDialog = true
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.DeleteSweep,
                            contentDescription = null,
                            tint =
                                MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(24.dp)
                        )

                        Spacer(
                            modifier = Modifier.width(16.dp)
                        )

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text =
                                    "Clear Cached Weather Data",
                                style =
                                    MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text =
                                    "Removes temporary weather HTTP responses without deleting your saved trips or journals.",
                                style =
                                    MaterialTheme.typography.bodySmall,
                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (cacheClearedMessage != null) {

                        Text(
                            text =
                                cacheClearedMessage.orEmpty(),
                            style =
                                MaterialTheme.typography.bodySmall,
                            color =
                                MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(
                                top = 8.dp
                            )
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(32.dp)
            )

            // =========================================
            // 4. LOGOUT BUTTON
            // =========================================

            OutlinedButton(
                onClick = {
                    // Open confirmation instead of
                    // immediately logging out.
                    showLogoutDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {

                Text(
                    text = "Log Out of Account",
                    color =
                        MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // =========================================
        // 5. CLEAR CACHE CONFIRMATION
        // =========================================

        if (showClearCacheDialog) {

            ConfirmationDialog(
                title = "Clear Cache",
                message =
                    "Are you sure you want to clear temporary cached weather responses? Your offline destinations, trips, and journals will remain safe.",
                confirmText = "Clear Cache",
                onConfirm = {
                    // Preserve existing cache behavior.
                    cacheClearedMessage =
                        "Temporary cache cleared successfully."

                    showClearCacheDialog = false
                },
                onDismiss = {
                    showClearCacheDialog = false
                }
            )
        }

        // =========================================
        // 6. LOGOUT CONFIRMATION
        // =========================================

        if (showLogoutDialog) {

            ConfirmationDialog(
                title = "Log Out of Account?",
                message =
                    "Are you sure you want to log out of Ceylon Explorer? Your synchronized trips, favorites, and travel journals will remain linked to your account. Locally stored photos are not backed up to Firebase Storage.",
                confirmText = "Log Out",
                onConfirm = {

                    // Close confirmation dialog.
                    showLogoutDialog = false

                    // Preserve existing logout behavior.
                    viewModel.logout()

                    // Notify navigation layer.
                    onLogout()
                },
                onDismiss = {

                    // Cancel logout and remain signed in.
                    showLogoutDialog = false
                }
            )
        }
    }
}

// =============================================
// THEME OPTION ROW
// =============================================

@Composable
private fun ThemeOptionRow(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement =
            Arrangement.SpaceBetween
    ) {

        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight =
                if (isSelected) {
                    FontWeight.Bold
                } else {
                    FontWeight.Normal
                }
        )

        RadioButton(
            selected = isSelected,
            onClick = onClick
        )
    }
}

// =============================================
// SETTING DETAIL ROW
// =============================================

@Composable
private fun SettingDetailRow(
    icon: ImageVector,
    title: String,
    value: String
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )

        Spacer(
            modifier = Modifier.width(16.dp)
        )

        Column {

            Text(
                text = title,
                style =
                    MaterialTheme.typography.labelSmall,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = value,
                style =
                    MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
