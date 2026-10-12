package com.learnlite.app.data.local.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.learnlite.app.domain.repository.LanguageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

val Context.dataStore by preferencesDataStore(name = "settings")

class LanguageRepositoryImpl @Inject constructor(
    private val context: Context
) : LanguageRepository {

    private val languageKey = stringPreferencesKey("preferred_language")

    override val currentLanguage: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[languageKey] ?: "English"
    }

    override suspend fun setLanguage(languageCode: String) {
        context.dataStore.edit { preferences ->
            preferences[languageKey] = languageCode
        }
    }
}
