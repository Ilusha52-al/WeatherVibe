package com.example.weathervibe.data.repository

import com.example.weathervibe.data.remote.WeatherApi
import com.example.weathervibe.data.remote.WeatherResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
    data object Loading : Result<Nothing>()
}

class WeatherRepository(
    private val api: WeatherApi
) {
    fun getWeather(city: String): Flow<Result<WeatherResponse>> = flow {
        try {
            val response = api.getCurrentWeather(city)
            emit(Result.Success(response))
        } catch (e: Exception) {
            emit(Result.Error("Ошибка: ${e.message}"))
        }
    }
}