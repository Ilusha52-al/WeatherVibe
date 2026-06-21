package com.example.weathervibe.ui.weather

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weathervibe.R
import com.example.weathervibe.data.repository.WeatherRepository
import com.example.weathervibe.data.settings.CityManager
import com.example.weathervibe.di.NetworkModule
import com.example.weathervibe.di.ViewModelFactory
import com.example.weathervibe.ui.theme.ThemeManager

// 🌙 Функция для приветствия по времени суток
private fun getGreeting(): String {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 0..5 -> "🌙 Спокойной ночи"
        in 6..11 -> "☀️ Доброе утро"
        in 12..16 -> "🌤️ Добрый день"
        in 17..21 -> "🌅 Добрый вечер"
        else -> "🌙 Спокойной ночи"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen() {
    val context = LocalContext.current
    val cityManager = remember { CityManager(context) }

    val viewModel: WeatherViewModel = viewModel(
        factory = ViewModelFactory(
            repository = WeatherRepository(
                api = NetworkModule.weatherApi
            ),
            cityManager = cityManager
        )
    )

    val uiState by viewModel.uiState.collectAsState()
    val isDarkTheme by ThemeManager.themeState.isDarkTheme.collectAsState()

    WeatherContent(
        uiState = uiState,
        isDarkTheme = isDarkTheme,
        onToggleTheme = { ThemeManager.themeState.toggleTheme() },
        onEvent = viewModel::handleEvent
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherContent(
    uiState: WeatherUiState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onEvent: (WeatherViewModel.WeatherEvent) -> Unit
) {
    val weather = uiState.weather
    val isLoading = uiState.isLoading
    val errorMessage = uiState.errorMessage
    val city = uiState.city

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("WeatherVibe", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                actions = {
                    IconButton(
                        onClick = { onEvent(WeatherViewModel.WeatherEvent.LoadWeather(city)) }
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.refresh))
                    }
                    IconButton(
                        onClick = onToggleTheme
                    ) {
                        Icon(
                            if (isDarkTheme) Icons.Default.LightMode else Icons.Default.Nightlight,
                            contentDescription = if (isDarkTheme) "Светлая тема" else "Темная тема"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 🌙 Приветствие по времени суток
            Text(
                text = getGreeting(),
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )

            OutlinedTextField(
                value = city,
                onValueChange = { onEvent(WeatherViewModel.WeatherEvent.OnCityChange(it)) },
                label = { Text("🌍 " + stringResource(R.string.enter_city)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                supportingText = { Text(stringResource(R.string.city_hint)) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onEvent(WeatherViewModel.WeatherEvent.LoadWeather(city)) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(if (isLoading) stringResource(R.string.loading) else stringResource(R.string.get_weather))
            }

            Spacer(modifier = Modifier.height(24.dp))

            when {
                isLoading -> {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(stringResource(R.string.loading_data))
                        }
                    }
                }
                errorMessage != null -> {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "⚠️", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = errorMessage,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
                weather != null -> {
                    WeatherCard(weather = weather)
                }
                else -> {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "🌤️", fontSize = 64.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.enter_city_and_get),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherCard(weather: com.example.weathervibe.data.remote.WeatherResponse) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Блок 1: Город + иконка погоды
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = weather.city,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = weather.weather.firstOrNull()?.description?.capitalize() ?: "",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                }
                Text(
                    text = getWeatherEmoji(weather.weather.firstOrNull()?.icon ?: "01d"),
                    fontSize = 56.sp
                )
            }
        }

        // Блок 2: Температура (большой блок)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = String.format("%.1f°C", weather.main.temp),
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )

                // 🌡️ Цветовая индикация "ощущается как"
                val feelsLikeDiff = weather.main.feelsLike - weather.main.temp
                val feelsLikeColor = when {
                    feelsLikeDiff > 2 -> MaterialTheme.colorScheme.error      // Красный - теплее
                    feelsLikeDiff < -2 -> MaterialTheme.colorScheme.primary   // Синий - холоднее
                    else -> MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f) // Серый - норма
                }

                Text(
                    text = "Ощущается как: ${String.format("%.1f", weather.main.feelsLike)}°C",
                    fontSize = 18.sp,
                    color = feelsLikeColor
                )
            }
        }

        // Блок 3: Влажность и другие параметры
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                WeatherDetailItem(
                    icon = "💧",
                    value = "${weather.main.humidity}%",
                    label = "Влажность"
                )
                WeatherDetailItem(
                    icon = "🌡️",
                    value = "${weather.main.pressure}",
                    label = "Давление"
                )
                WeatherDetailItem(
                    icon = "💨",
                    value = "${weather.wind?.speed ?: 0} м/с",
                    label = "Ветер"
                )
            }
        }
    }
}

@Composable
fun WeatherDetailItem(
    icon: String,
    value: String,
    label: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = icon,
            fontSize = 28.sp
        )
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onTertiaryContainer
        )
        Text(
            text = label,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f)
        )
    }
}

private fun getWeatherEmoji(iconCode: String): String {
    return when (iconCode.take(2)) {
        "01" -> "☀️"
        "02" -> "⛅"
        "03" -> "☁️"
        "04" -> "☁️"
        "09" -> "🌧️"
        "10" -> "🌧️"
        "11" -> "⛈️"
        "13" -> "❄️"
        "50" -> "🌫️"
        else -> "🌤️"
    }
}