package com.example.weathervibe.data.settings

import com.example.weathervibe.data.remote.WeatherResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object WeatherDataManager {
    private val _weatherData = MutableStateFlow<WeatherResponse?>(null)
    val weatherData: StateFlow<WeatherResponse?> = _weatherData.asStateFlow()

    private val _city = MutableStateFlow("London")
    val city: StateFlow<String> = _city.asStateFlow()

    fun updateWeather(weather: WeatherResponse, city: String) {
        _weatherData.value = weather
        _city.value = city
    }
}