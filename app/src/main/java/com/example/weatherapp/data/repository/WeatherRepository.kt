package com.example.weatherapp.data.repository

import android.util.Log
import com.example.weatherapp.data.api.RetrofitClient
import com.example.weatherapp.data.model.WeatherResponse

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val exception: Exception, val message: String = exception.message ?: "Unknown Error") : Result<Nothing>()
}

class WeatherRepository {

    suspend fun getWeather(lat: Double = 37.7749, lon: Double = -122.4194): Result<WeatherResponse> {
        return try {
            // Default to San Francisco
            val response = RetrofitClient.api.getCurrentWeather(lat = lat, lon = lon)
            Result.Success(response)
        } catch (e: Exception) {
            Log.e("WeatherRepository", "Error fetching weather", e)
            Result.Error(e, e.localizedMessage ?: "Failed to reach weather service")
        }
    }
}
