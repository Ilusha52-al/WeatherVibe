package com.example.weathervibe.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.firstOrNull

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("app_settings")

class AppSettings(context: Context) {
    private val store = context.dataStore

    companion object {
        private val KEY_LANGUAGE = stringPreferencesKey("language")
    }

    val languageFlow: Flow<String> = store.data.map { preferences ->
        preferences[KEY_LANGUAGE] ?: "ru"
    }

    suspend fun setLanguage(language: String) {
        store.edit { preferences ->
            preferences[KEY_LANGUAGE] = language
        }
    }

    suspend fun getLanguage(): String {
        return languageFlow.firstOrNull() ?: "ru"
    }
}