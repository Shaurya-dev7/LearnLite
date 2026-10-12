package com.learnlite.app.feature.language

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

data class LanguageOption(val code: String, val name: String, val nativeName: String)

val supportedLanguages = listOf(
    LanguageOption("English", "English", "English"),
    LanguageOption("Hindi", "Hindi", "हिन्दी"),
    LanguageOption("Odia", "Odia", "ଓଡ଼ିଆ"),
    LanguageOption("Bengali", "Bengali", "বাংলা"),
    LanguageOption("Tamil", "Tamil", "தமிழ்"),
    LanguageOption("Telugu", "Telugu", "తెలుగు"),
    LanguageOption("Marathi", "Marathi", "मराठी"),
    LanguageOption("Gujarati", "Gujarati", "ગુજરાતી"),
    LanguageOption("Punjabi", "Punjabi", "ਪੰਜਾਬੀ"),
    LanguageOption("Assamese", "Assamese", "অসমীয়া"),
    LanguageOption("Kannada", "Kannada", "ಕನ್ನಡ"),
    LanguageOption("Malayalam", "Malayalam", "മലയാളം"),
    LanguageOption("Urdu", "Urdu", "اردو")
)

@Composable
fun LanguageSelectionScreen(
    viewModel: LanguageViewModel = hiltViewModel()
) {
    val selectedLanguage by viewModel.currentLanguage.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Select Language",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(supportedLanguages) { language ->
                val isSelected = language.code == selectedLanguage
                LanguageCard(
                    language = language,
                    isSelected = isSelected,
                    onClick = { viewModel.selectLanguage(language.code) }
                )
            }
        }
    }
}

@Composable
fun LanguageCard(
    language: LanguageOption,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = language.nativeName,
                    style = MaterialTheme.typography.titleLarge,
                    color = contentColor
                )
                Text(
                    text = language.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor.copy(alpha = 0.8f)
                )
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    tint = contentColor
                )
            }
        }
    }
}
