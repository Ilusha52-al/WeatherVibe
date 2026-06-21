package com.example.weathervibe.ui.weather

import com.example.weathervibe.data.remote.WeatherResponse

// 📊 Состояние экрана погоды
data class WeatherUiState(
    val isLoading: Boolean = false,           // Показываем загрузку
    val weather: WeatherResponse? = null,     // Данные о погоде
    val errorMessage: String? = null,         // Сообщение об ошибке
    val city: String = "London"               // Текущий город (по умолчанию)
)