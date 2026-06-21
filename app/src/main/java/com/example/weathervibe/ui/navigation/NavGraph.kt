package com.example.weathervibe.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp  // ← ДОБАВЬТЕ ЭТОТ ИМПОРТ
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.weathervibe.ui.weather.WeatherScreen

// 📍 Определяем экраны приложения
sealed class Screen(val route: String) {
    object Weather : Screen("weather")
    object Details : Screen("details/{city}") {
        fun passCity(city: String) = "details/$city"
    }
}

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Weather.route
    ) {
        composable(route = Screen.Weather.route) {
            WeatherScreen()
        }

        // Второй экран для демонстрации навигации
        composable(
            route = Screen.Details.route,
            arguments = listOf(
                navArgument("city") {
                    type = NavType.StringType
                    defaultValue = "Unknown"
                }
            )
        ) { backStackEntry ->
            val city = backStackEntry.arguments?.getString("city") ?: "Unknown"
            androidx.compose.material3.Text(
                text = "📊 Детальная информация для города: $city",
                modifier = Modifier.padding(16.dp)  // ← ТЕПЕРЬ РАБОТАЕТ
            )
        }
    }
}