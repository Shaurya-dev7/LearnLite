package com.learnlite.app.feature.ai_learning

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.learnlite.app.domain.model.ContentProcessingState
import com.learnlite.app.domain.model.SolvedQuestion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanSolveScreen(
    viewModel: ScanSolveViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scan & Solve") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            when (val state = uiState.processingState) {
                is ContentProcessingState.Idle -> {
                    if (uiState.selectedImagePath == null) {
                        // Image Selection Area
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.ImageSearch, contentDescription = null, modifier = Modifier.size(48.dp))
                                Spacer(modifier = Modifier.height(16.dp))
                                Text("Select or capture a question image")
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { viewModel.selectImage("mock://camera/photo.jpg") }) {
                                        Icon(Icons.Default.CameraAlt, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Camera")
                                    }
                                    OutlinedButton(onClick = { viewModel.selectImage("mock://gallery/image.png") }) {
                                        Text("Gallery")
                                    }
                                }
                            }
                        }
                    } else {
                        // Image Preview
                        Card(
                            modifier = Modifier.fillMaxWidth().height(200.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                // Mock Image display
                                Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.secondaryContainer), contentAlignment = Alignment.Center) {
                                    Text("Preview: ${uiState.selectedImagePath}")
                                }
                                IconButton(
                                    onClick = { viewModel.clearImage() },
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove")
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        Text("Select Subject:")
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Subject Selector (mocking a dropdown with chips for simplicity)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            viewModel.subjects.take(3).forEach { subject ->
                                FilterChip(
                                    selected = uiState.selectedSubject == subject,
                                    onClick = { viewModel.setSubject(subject) },
                                    label = { Text(subject) }
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { viewModel.solveQuestion() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Solve Question (${uiState.currentLanguage})")
                        }
                    }
                }
                
                is ContentProcessingState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Analyzing image with ML Kit...")
                            Text("Generating solution...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                
                is ContentProcessingState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(state.message, color = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { viewModel.resetState() }) {
                                Text("Try Again")
                            }
                        }
                    }
                }
                
                is ContentProcessingState.Success<*> -> {
                    val solution = state.data as SolvedQuestion
                    LazyColumn(modifier = Modifier.fillMaxSize().weight(1f)) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Recognized Question", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha=0.7f))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(solution.questionText, style = MaterialTheme.typography.titleMedium)
                                }
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text("Step-by-Step Solution", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                                IconButton(onClick = { /* Demo TTS */ }) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = "Read Aloud")
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        
                        itemsIndexed(solution.stepByStepSolution) { index, step ->
                            Row(modifier = Modifier.padding(vertical = 8.dp)) {
                                Box(
                                    modifier = Modifier.size(24.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${index + 1}", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.bodySmall)
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(step)
                            }
                        }
                        
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Simple Explanation", style = MaterialTheme.typography.titleSmall)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(solution.simplifiedExplanation)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { viewModel.clearImage() }, modifier = Modifier.weight(1f)) {
                            Text("Scan Another")
                        }
                        Button(onClick = { viewModel.saveCurrentSolution() }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Save Locally")
                        }
                    }
                }
            }
        }
    }
}
