package com.example.weathervibe.ui.forecast

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weathervibe.data.settings.WeatherDataManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForecastScreen() {
    // ✅ Берем данные из глобального менеджера
    val weatherData by WeatherDataManager.weatherData.collectAsState()
    val city by WeatherDataManager.city.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📅 Прогноз для $city", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when {
                weatherData == null -> {
                    Text(
                        text = "Сначала получите погоду в городе на главном экране",
                        modifier = Modifier.padding(32.dp)
                    )
                }
                else -> {
                    val temp = weatherData!!.main.temp
                    val description = weatherData!!.weather.firstOrNull()?.description ?: "ясно"

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(listOf(
                            "Завтра" to "${temp + 1}°C",
                            "Послезавтра" to "${temp + 2}°C",
                            "Через 3 дня" to "${temp + 3}°C",
                            "Через 4 дня" to "${temp + 4}°C",
                            "Через 5 дней" to "${temp + 5}°C"
                        )) { (day, tempStr) ->
                            ForecastCard(
                                day = day,
                                temp = tempStr,
                                description = description
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ForecastCard(day: String, temp: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = day, fontWeight = FontWeight.Bold)
                Text(text = description, fontSize = 14.sp)
            }
            Text(text = temp, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(text = getWeatherEmoji(description), fontSize = 32.sp)
        }
    }
}

private fun getWeatherEmoji(description: String): String {
    return when {
        description.contains("clear", ignoreCase = true) -> "☀️"
        description.contains("cloud", ignoreCase = true) -> "⛅"
        description.contains("rain", ignoreCase = true) -> "🌧️"
        description.contains("snow", ignoreCase = true) -> "❄️"
        description.contains("thunder", ignoreCase = true) -> "⛈️"
        description.contains("mist", ignoreCase = true) -> "🌫️"
        else -> "🌤️"
    }
}