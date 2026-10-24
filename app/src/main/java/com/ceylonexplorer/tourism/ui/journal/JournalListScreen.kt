package com.ceylonexplorer.tourism.ui.journal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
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
import com.ceylonexplorer.tourism.domain.model.JournalEntry
import com.ceylonexplorer.tourism.ui.components.ConfirmationDialog
import com.ceylonexplorer.tourism.ui.components.EmptyState
import com.ceylonexplorer.tourism.ui.components.JournalCard
import com.ceylonexplorer.tourism.viewmodel.JournalViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalListScreen(
    viewModel: JournalViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToAddJournal: () -> Unit,
    onNavigateToEditJournal: (String) -> Unit
) {
    val journals by viewModel.userJournals.collectAsState()

    var journalToDelete by remember { mutableStateOf<JournalEntry?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Travel Journal",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddJournal,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "New Entry")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            if (journals.isEmpty()) {
                EmptyState(
                    title = "No journal entries yet",
                    message = "Capture photos at Sigiriya or Ella, record your thoughts, and save GPS locations in your personal offline journal.",
                    icon = Icons.Default.Book,
                    actionButtonText = "Write First Entry",
                    onActionClick = onNavigateToAddJournal
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(journals, key = { it.id }) { entry ->
                        JournalCard(
                            entry = entry,
                            onCardClick = { onNavigateToEditJournal(entry.id) },
                            onDeleteClick = { journalToDelete = entry }
                        )
                    }
                }
            }
        }

        journalToDelete?.let { entry ->
            ConfirmationDialog(
                title = "Delete Journal Entry",
                message = "Are you sure you want to delete '${entry.title}'?",
                confirmText = "Delete",
                onConfirm = {
                    viewModel.deleteJournal(entry.id)
                    journalToDelete = null
                },
                onDismiss = { journalToDelete = null }
            )
        }
    }
}
