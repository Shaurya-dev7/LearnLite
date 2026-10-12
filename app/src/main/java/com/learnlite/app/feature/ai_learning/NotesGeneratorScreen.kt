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
import com.learnlite.app.domain.model.GeneratedNotes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesGeneratorScreen(
    viewModel: NotesGeneratorViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var inputTitle by remember { mutableStateOf("") }
    var inputText by remember { mutableStateOf("") }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Automatic Notes Generator") },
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
                    OutlinedTextField(
                        value = inputTitle,
                        onValueChange = { inputTitle = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Topic/Title (Optional)") },
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        placeholder = { Text("Paste lecture text or transcript here...") },
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.generateNotes(inputTitle, inputText) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = inputText.isNotBlank()
                    ) {
                        Text("Generate Notes (${uiState.currentLanguage})")
                    }
                }
                
                is ContentProcessingState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Structuring notes...")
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
                    val notes = state.data as GeneratedNotes
                    LazyColumn(modifier = Modifier.fillMaxSize().weight(1f)) {
                        item {
                            Text(notes.title, style = MaterialTheme.typography.headlineMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(notes.overview, style = MaterialTheme.typography.bodyLarge)
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Text("Key Concepts", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        items(notes.keyConcepts) { concept ->
                            Text("• $concept", modifier = Modifier.padding(vertical = 4.dp))
                        }
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Definitions", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        items(notes.definitions.entries.toList()) { (term, def) ->
                            Text("**$term**: $def", modifier = Modifier.padding(vertical = 4.dp))
                        }
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Revision Checklist", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        items(notes.revisionChecklist) { check ->
                            Text("☐ $check", modifier = Modifier.padding(vertical = 4.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { viewModel.resetState() }, modifier = Modifier.weight(1f)) {
                            Text("Back")
                        }
                        Button(onClick = { viewModel.saveCurrentNotes() }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Save Notes")
                        }
                    }
                }
            }
        }
    }
}
