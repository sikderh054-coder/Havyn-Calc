package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.WordLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "glass_calc_prefs")

data class UserPreferences(
    val isDarkMode: Boolean = true,
    val wordLanguage: WordLanguage = WordLanguage.ENGLISH
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val WORD_LANGUAGE = stringPreferencesKey("word_language")
    }

    val preferences: Flow<UserPreferences> = context.settingsDataStore.data.map { prefs ->
        val dark = prefs[Keys.DARK_MODE] ?: true
        val langRaw = prefs[Keys.WORD_LANGUAGE] ?: WordLanguage.ENGLISH.name
        val lang = runCatching { WordLanguage.valueOf(langRaw) }
            .getOrDefault(WordLanguage.ENGLISH)
        UserPreferences(isDarkMode = dark, wordLanguage = lang)
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = enabled
        }
    }

    suspend fun setWordLanguage(language: WordLanguage) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.WORD_LANGUAGE] = language.name
        }
    }
}
