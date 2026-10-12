package com.learnlite.app.domain.repository

import kotlinx.coroutines.flow.Flow

interface LanguageRepository {
    val currentLanguage: Flow<String>
    suspend fun setLanguage(languageCode: String)
}
