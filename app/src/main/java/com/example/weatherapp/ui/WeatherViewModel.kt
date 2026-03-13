package com.example.weatherapp.ui

import android.content.Context
import android.location.Geocoder
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.model.WeatherResponse
import com.example.weatherapp.data.repository.Result
import com.example.weatherapp.data.repository.WeatherRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

sealed class WeatherUiState {
    object Initial : WeatherUiState()
    object Loading : WeatherUiState()
    data class Success(val weather: WeatherResponse, val cityName: String) : WeatherUiState()
    data class Error(val message: String) : WeatherUiState()
}

class WeatherViewModel : ViewModel() {

    private val repository = WeatherRepository()

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Initial)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private var currentLat: Double? = null
    private var currentLon: Double? = null
    private var currentCityName: String = "Unknown Location"

    fun fetchWeather(lat: Double, lon: Double, cityName: String, isRefresh: Boolean = false) {
        currentLat = lat
        currentLon = lon
        currentCityName = cityName
        
        if (isRefresh) {
            _isRefreshing.value = true
        } else {
            _uiState.value = WeatherUiState.Loading
        }
        
        viewModelScope.launch {
            val result = repository.getWeather(lat, lon)
            _isRefreshing.value = false
            _uiState.value = when (result) {
                is Result.Success -> WeatherUiState.Success(result.data, cityName)
                is Result.Error -> WeatherUiState.Error(result.message)
            }
        }
    }
    
    fun searchCity(cityName: String, context: Context) {
        _uiState.value = WeatherUiState.Loading
        viewModelScope.launch {
            val locationParams = withContext(Dispatchers.IO) {
                try {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    val addresses = geocoder.getFromLocationName(cityName, 1)
                    if (!addresses.isNullOrEmpty()) {
                        val address = addresses[0]
                        Triple(address.latitude, address.longitude, address.locality ?: address.subAdminArea ?: address.adminArea ?: cityName)
                    } else {
                        null
                    }
                } catch (e: Exception) {
                    Log.e("WeatherViewModel", "Geocode failed", e)
                    null
                }
            }
            
            if (locationParams != null) {
                fetchWeather(locationParams.first, locationParams.second, locationParams.third)
            } else {
                _uiState.value = WeatherUiState.Error("Could not find location: $cityName")
            }
        }
    }
    
    private val _searchSuggestions = MutableStateFlow<List<android.location.Address>>(emptyList())
    val searchSuggestions: StateFlow<List<android.location.Address>> = _searchSuggestions.asStateFlow()

    fun getSearchSuggestions(query: String, context: Context) {
        if (query.isBlank()) {
            _searchSuggestions.value = emptyList()
            return
        }
        viewModelScope.launch {
            val suggestions = withContext(Dispatchers.IO) {
                try {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    // Fetch up to 5 suggestions
                    geocoder.getFromLocationName(query, 5) ?: emptyList()
                } catch (e: Exception) {
                    Log.e("WeatherViewModel", "Autocomplete failed", e)
                    emptyList()
                }
            }
            _searchSuggestions.value = suggestions
        }
    }
    
    fun clearSuggestions() {
        _searchSuggestions.value = emptyList()
    }
    
    fun refreshWeather() {
        val lat = currentLat
        val lon = currentLon
        if (lat != null && lon != null) {
            fetchWeather(lat, lon, currentCityName, isRefresh = true)
        }
    }
}
