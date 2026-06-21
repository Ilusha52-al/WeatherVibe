package com.example.weathervibe.ui.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weathervibe.data.repository.Result
import com.example.weathervibe.data.repository.WeatherRepository
import com.example.weathervibe.data.settings.CityManager
import com.example.weathervibe.data.settings.WeatherDataManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WeatherViewModel(
    private val repository: WeatherRepository,
    private val cityManager: CityManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val savedCity = cityManager.getCity()
            _uiState.value = _uiState.value.copy(city = savedCity)
            loadWeather(savedCity)
        }
    }

    fun handleEvent(event: WeatherEvent) {
        when (event) {
            is WeatherEvent.LoadWeather -> loadWeather(event.city)
            is WeatherEvent.OnCityChange -> updateCity(event.city)
        }
    }

    private fun loadWeather(city: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            try {
                repository.getWeather(city).collect { result ->
                    when (result) {
                        is Result.Success -> {
                            cityManager.saveCity(city)

                            // ✅ СОХРАНЯЕМ ДАННЫЕ В ГЛОБАЛЬНЫЙ МЕНЕДЖЕР
                            WeatherDataManager.updateWeather(result.data, city)

                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                weather = result.data,
                                errorMessage = null,
                                city = city
                            )
                        }
                        is Result.Error -> {
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                errorMessage = result.message
                            )
                        }
                        is Result.Loading -> {}
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Ошибка: ${e.message}"
                )
            }
        }
    }

    private fun updateCity(city: String) {
        _uiState.value = _uiState.value.copy(city = city)
    }

    sealed class WeatherEvent {
        data class LoadWeather(val city: String) : WeatherEvent()
        data class OnCityChange(val city: String) : WeatherEvent()
    }
}