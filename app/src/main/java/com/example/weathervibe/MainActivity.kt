package com.example.weathervibe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.weathervibe.ui.chart.ChartScreen
import com.example.weathervibe.ui.navigation.BottomNavScreen
import com.example.weathervibe.ui.navigation.BottomNavigationBar
import com.example.weathervibe.ui.theme.WeatherVibeTheme
import com.example.weathervibe.ui.weather.WeatherScreen
import com.example.weathervibe.ui.forecast.ForecastScreen
import com.example.weathervibe.ui.settings.SettingsScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            WeatherVibeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(
                            modifier = Modifier.weight(1f)
                        ) {
                            NavHost(
                                navController = navController,
                                startDestination = BottomNavScreen.Weather.route
                            ) {
                                composable(BottomNavScreen.Weather.route) {
                                    WeatherScreen()
                                }
                                composable(BottomNavScreen.Forecast.route) {
                                    ForecastScreen()
                                }
                                composable(BottomNavScreen.Chart.route) {
                                    ChartScreen()
                                }
                                composable(BottomNavScreen.Settings.route) {
                                    SettingsScreen()
                                }
                            }
                        }

                        BottomNavigationBar(
                            navController = navController,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}