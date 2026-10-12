package com.learnlite.app.feature.ai_learning

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.learnlite.app.domain.model.ContentProcessingState
import com.learnlite.app.domain.model.LectureSummary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LectureSummarizerScreen(
    viewModel: LectureSummarizerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var inputText by remember { mutableStateOf("") }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lecture Summarizer") },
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
                    Text("Paste lecture transcript to generate a summary:")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        placeholder = { Text("Enter text here...") },
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.generateSummary(inputText) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = inputText.isNotBlank()
                    ) {
                        Text("Generate Summary (${uiState.currentLanguage})")
                    }
                }
                
                is ContentProcessingState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Analyzing lecture content...")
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
                    val summary = state.data as LectureSummary
                    LazyColumn(modifier = Modifier.fillMaxSize().weight(1f)) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Summary", style = MaterialTheme.typography.titleLarge)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(summary.summaryText)
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Text("Key Takeaways", style = MaterialTheme.typography.titleMedium)
                        }
                        items(summary.keyTakeaways) { takeaway ->
                            Text("• $takeaway", modifier = Modifier.padding(vertical = 4.dp))
                        }
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Important Terms", style = MaterialTheme.typography.titleMedium)
                        }
                        items(summary.importantTerms.entries.toList()) { (term, def) ->
                            Text("**$term**: $def", modifier = Modifier.padding(vertical = 4.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { viewModel.resetState() }, modifier = Modifier.weight(1f)) {
                            Text("New Summary")
                        }
                        Button(onClick = { viewModel.saveCurrentSummary() }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Save Offline")
                        }
                    }
                }
            }
        }
    }
}
