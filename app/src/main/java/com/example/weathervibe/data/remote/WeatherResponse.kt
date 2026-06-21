package com.example.weathervibe.data.remote

import com.google.gson.annotations.SerializedName

// Основной ответ от API
data class WeatherResponse(
    @SerializedName("name") val city: String,          // ✅ Есть в JSON
    @SerializedName("main") val main: Main,            // ✅ Есть в JSON
    @SerializedName("weather") val weather: List<Weather>, // ✅ Есть в JSON
    @SerializedName("dt") val timestamp: Long,         // ✅ Есть в JSON
    @SerializedName("sys") val sys: Sys? = null,      // ✅ Добавлено (необязательное поле)
    @SerializedName("wind") val wind: Wind? = null,   // ✅ Добавлено (необязательное поле)
    @SerializedName("visibility") val visibility: Int? = null // ✅ Добавлено (необязательное поле)
)

// Данные о температуре
data class Main(
    @SerializedName("temp") val temp: Double,          // ✅ Есть в JSON
    @SerializedName("feels_like") val feelsLike: Double, // ✅ Есть в JSON
    @SerializedName("humidity") val humidity: Int,     // ✅ Есть в JSON
    @SerializedName("pressure") val pressure: Int? = null, // ✅ Добавлено (необязательное поле)
    @SerializedName("temp_min") val tempMin: Double? = null, // ✅ Добавлено (необязательное поле)
    @SerializedName("temp_max") val tempMax: Double? = null  // ✅ Добавлено (необязательное поле)
)

// Описание погоды
data class Weather(
    @SerializedName("id") val id: Int,                 // ✅ Есть в JSON
    @SerializedName("main") val main: String,          // ✅ Есть в JSON
    @SerializedName("description") val description: String, // ✅ Есть в JSON
    @SerializedName("icon") val icon: String           // ✅ Есть в JSON
)

// Дополнительные данные о системе
data class Sys(
    @SerializedName("country") val country: String? = null,
    @SerializedName("sunrise") val sunrise: Long? = null,
    @SerializedName("sunset") val sunset: Long? = null
)

// Данные о ветре
data class Wind(
    @SerializedName("speed") val speed: Double? = null,
    @SerializedName("deg") val deg: Int? = null
)