package com.example.weatherapp.data.api

import com.example.weatherapp.data.model.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApi {
    
    // Example: https://api.open-meteo.com/v1/forecast?latitude=52.52&longitude=13.41&current=temperature_2m,weather_code,wind_speed_10m
    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") lat: Double = 52.52, // Default to Berlin if none provided
        @Query("longitude") lon: Double = 13.41,
        @Query("current") currentParams: String = "temperature_2m,weather_code,wind_speed_10m"
    ): WeatherResponse
}
