package com.example.weathervibe.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("city_settings")

class CityManager(context: Context) {
    private val store = context.dataStore

    companion object {
        private val KEY_CITY = stringPreferencesKey("city")
    }

    // Получаем сохранённый город
    val cityFlow: Flow<String> = store.data.map { preferences ->
        preferences[KEY_CITY] ?: "London" // По умолчанию Лондон
    }

    // Сохраняем город
    suspend fun saveCity(city: String) {
        store.edit { preferences ->
            preferences[KEY_CITY] = city
        }
    }

    // Получаем город синхронно
    suspend fun getCity(): String {
        return cityFlow.collectFirstOrNull() ?: "London"
    }

    private suspend fun <T> Flow<T>.collectFirstOrNull(): T? {
        var result: T? = null
        collect { result = it }
        return result
    }
}