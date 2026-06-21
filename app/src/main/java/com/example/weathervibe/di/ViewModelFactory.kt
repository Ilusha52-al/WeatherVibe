package com.example.weathervibe.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.weathervibe.data.repository.WeatherRepository
import com.example.weathervibe.data.settings.CityManager
import com.example.weathervibe.ui.weather.WeatherViewModel

class ViewModelFactory(
    private val repository: WeatherRepository,
    private val cityManager: CityManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(WeatherViewModel::class.java) ->
                WeatherViewModel(repository, cityManager) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}