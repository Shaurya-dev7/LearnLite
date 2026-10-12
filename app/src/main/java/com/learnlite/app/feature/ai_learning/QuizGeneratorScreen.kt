package com.learnlite.app.feature.ai_learning

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.learnlite.app.domain.model.ContentProcessingState
import com.learnlite.app.domain.model.Quiz

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizGeneratorScreen(
    viewModel: QuizGeneratorViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var inputText by remember { mutableStateOf("") }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Quiz Generator") },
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
                    Text("Paste source material to generate a quiz:")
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
                        onClick = { viewModel.generateQuiz(inputText, 5, "Medium") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = inputText.isNotBlank()
                    ) {
                        Text("Generate 5-Question Quiz (${uiState.currentLanguage})")
                    }
                }
                
                is ContentProcessingState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Generating questions...")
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
                    val quiz = state.data as Quiz
                    
                    if (uiState.isSubmitted) {
                        // Score Screen
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Text("Quiz Completed!", style = MaterialTheme.typography.headlineMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Score: ${uiState.score} / ${quiz.questions.size}", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            LazyColumn(modifier = Modifier.weight(1f)) {
                                itemsIndexed(quiz.questions) { index, question ->
                                    val selected = uiState.selectedAnswers[question.id]
                                    val isCorrect = selected == question.correctOptionIndex
                                    
                                    Card(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                        colors = CardDefaults.cardColors(containerColor = if (isCorrect) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer)
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text("Q${index + 1}: ${question.text}")
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("Correct Answer: ${question.options[question.correctOptionIndex]}")
                                            if (!isCorrect) {
                                                Text("Your Answer: ${selected?.let { question.options[it] } ?: "Skipped"}")
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("Explanation: ${question.explanation}", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                            
                            Button(onClick = { viewModel.resetState() }, modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                                Text("Start New Quiz")
                            }
                        }
                    } else {
                        // Active Quiz Screen
                        val question = quiz.questions[uiState.currentQuestionIndex]
                        
                        Text("Question ${uiState.currentQuestionIndex + 1} of ${quiz.questions.size}")
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(question.text, style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                            question.options.forEachIndexed { index, option ->
                                val isSelected = uiState.selectedAnswers[question.id] == index
                                Card(
                                    modifier = Modifier.fillMaxWidth().clickable { viewModel.selectAnswer(question.id, index) },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                ) {
                                    Text(
                                        text = option,
                                        modifier = Modifier.padding(16.dp),
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { viewModel.previousQuestion() },
                                enabled = uiState.currentQuestionIndex > 0
                            ) {
                                Text("Previous")
                            }
                            
                            if (uiState.currentQuestionIndex < quiz.questions.size - 1) {
                                Button(onClick = { viewModel.nextQuestion() }) {
                                    Text("Next")
                                }
                            } else {
                                Button(onClick = { viewModel.submitQuiz() }) {
                                    Text("Submit")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
