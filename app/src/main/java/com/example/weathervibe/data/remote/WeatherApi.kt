package com.example.weathervibe.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApi {
    @GET("data/2.5/weather")
    suspend fun getCurrentWeather(
        @Query("q") city: String,
        @Query("appid") apiKey: String = "5bd9f061636e212faae556ed2fda983d",
        @Query("units") units: String = "metric"
    ): WeatherResponse
}