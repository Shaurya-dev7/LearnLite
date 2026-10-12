package com.learnlite.app.feature.pack_manager

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.learnlite.app.domain.model.LearningPack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackManagerScreen(
    viewModel: PackManagerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    var showDeleteConfirmFor by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Learning Packs") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        snackbarHost = {
            if (uiState.message != null) {
                LaunchedEffect(uiState.message) {
                    // Normally use SnackbarHostState, but keeping it simple for demo
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            
            // Storage Info Section
            uiState.storageInfo?.let { storage ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Storage Optimization", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Total App Size: ${String.format("%.1f", storage.totalAppSizeMb)} MB")
                        Text("Imported Packs: ${String.format("%.1f", storage.importedPacksSizeMb)} MB (${storage.downloadedPacksCount} packs)")
                        Text("Offline Lessons: ${storage.offlineLessonsCount}")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.importPack() },
                    modifier = Modifier.weight(1f),
                    enabled = !uiState.isOperationRunning
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Import ZIP")
                }
                Button(
                    onClick = { viewModel.exportPack() },
                    modifier = Modifier.weight(1f),
                    enabled = !uiState.isOperationRunning
                ) {
                    Icon(Icons.Default.FileUpload, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Export Pack")
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Progress
            if (uiState.isOperationRunning) {
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Text(uiState.message ?: "Processing...")
                    LinearProgressIndicator(
                        progress = uiState.operationProgress,
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                }
            } else if (uiState.message != null) {
                Text(
                    text = uiState.message!!,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                LaunchedEffect(uiState.message) {
                    kotlinx.coroutines.delay(3000)
                    viewModel.clearMessage()
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("My Installed Packs", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))

            // Pack List
            if (uiState.installedPacks.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No packs installed.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(uiState.installedPacks) { pack ->
                        PackCard(
                            pack = pack,
                            onDeleteClick = { showDeleteConfirmFor = pack.id }
                        )
                    }
                }
            }
        }
    }
    
    // Delete Confirmation Dialog
    if (showDeleteConfirmFor != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmFor = null },
            title = { Text("Delete Pack?") },
            text = { Text("Are you sure you want to delete this pack? This will free up storage space. Offline progress will not be lost, but media will be removed.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deletePack(showDeleteConfirmFor!!)
                    showDeleteConfirmFor = null
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmFor = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun PackCard(pack: LearningPack, onDeleteClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.FolderZip,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = pack.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${pack.subject} • ${pack.language} • ${pack.sizeBytes / 1_000_000} MB",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Pack",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
