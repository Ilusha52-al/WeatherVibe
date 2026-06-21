package com.example.weathervibe.ui.chart

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weathervibe.data.settings.WeatherDataManager
import kotlin.math.max

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChartScreen() {
    val weatherData by WeatherDataManager.weatherData.collectAsState()
    val city by WeatherDataManager.city.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "📊 График температуры",
                        fontWeight = FontWeight.Bold
                    )
                },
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

                    val weekData = listOf(
                        "Пн" to temp - 2.0,
                        "Вт" to temp + 1.0,
                        "Ср" to temp + 3.0,
                        "Чт" to temp + 2.0,
                        "Пт" to temp + 4.0,
                        "Сб" to temp + 1.0,
                        "Вс" to temp - 1.0
                    )

                    Text(
                        text = "Прогноз на неделю для $city",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    TemperatureChart(
                        data = weekData,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Детальный прогноз",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            weekData.forEach { (day, temperature) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = day, fontWeight = FontWeight.Medium)
                                    Text(
                                        text = "${String.format("%.1f", temperature)}°C",
                                        color = if (temperature > 20.0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TemperatureChart(
    data: List<Pair<String, Double>>,
    modifier: Modifier = Modifier
) {
    if (data.isEmpty()) return

    val temperatures = data.map { it.second }
    val minTemp = temperatures.minOrNull() ?: 0.0
    val maxTemp = temperatures.maxOrNull() ?: 10.0
    val range = max(1.0, maxTemp - minTemp)

    val chartColor = MaterialTheme.colorScheme.primary
    val chartColorLight = chartColor.copy(alpha = 0.2f)
    val textColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                val padding = 45f
                val chartWidth = width - padding * 2
                val chartHeight = height - padding * 2

                val xStep = chartWidth / (data.size - 1).toFloat()
                val yScale = chartHeight / range.toFloat()

                // Сетка
                val gridColor = textColor.copy(alpha = 0.2f)
                for (i in 0..4) {
                    val y = padding + (i / 4f) * chartHeight
                    drawLine(
                        color = gridColor,
                        start = Offset(padding, y),
                        end = Offset(width - padding, y),
                        strokeWidth = 1f
                    )
                }

                // Заливка под графиком
                val fillPath = Path().apply {
                    val startX = padding
                    val startY = padding + chartHeight - ((temperatures[0] - minTemp) * yScale).toFloat()
                    moveTo(startX, height - padding)
                    lineTo(startX, startY)

                    for (i in 1 until data.size) {
                        val x = padding + i * xStep
                        val y = padding + chartHeight - ((temperatures[i] - minTemp) * yScale).toFloat()
                        lineTo(x, y)
                    }

                    val lastX = padding + (data.size - 1) * xStep
                    lineTo(lastX, height - padding)
                    close()
                }

                drawPath(
                    path = fillPath,
                    color = chartColorLight
                )

                // Линия графика
                val linePath = Path().apply {
                    val startX = padding
                    val startY = padding + chartHeight - ((temperatures[0] - minTemp) * yScale).toFloat()
                    moveTo(startX, startY)

                    for (i in 1 until data.size) {
                        val x = padding + i * xStep
                        val y = padding + chartHeight - ((temperatures[i] - minTemp) * yScale).toFloat()
                        lineTo(x, y)
                    }
                }

                drawPath(
                    path = linePath,
                    color = chartColor,
                    style = Stroke(width = 3f, cap = StrokeCap.Round)
                )

                // Рисуем точки
                for (i in data.indices) {
                    val x = padding + i * xStep
                    val y = padding + chartHeight - ((temperatures[i] - minTemp) * yScale).toFloat()

                    drawCircle(
                        color = chartColor,
                        radius = 6f,
                        center = Offset(x, y)
                    )
                }
            }

            // Подписи (вне Canvas)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    data.forEach { (day, temp) ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${temp.toInt()}°",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = chartColor
                            )
                            Text(
                                text = day,
                                fontSize = 14.sp,
                                color = textColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}