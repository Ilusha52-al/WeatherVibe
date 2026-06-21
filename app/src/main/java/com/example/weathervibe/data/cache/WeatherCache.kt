package com.example.weathervibe.data.cache

import android.content.Context
import com.example.weathervibe.data.remote.WeatherResponse

class WeatherCache(context: Context) {
    suspend fun getCachedWeather(): WeatherResponse? = null
    suspend fun saveWeather(weather: WeatherResponse) {}
    suspend fun isCacheValid(): Boolean = false
}