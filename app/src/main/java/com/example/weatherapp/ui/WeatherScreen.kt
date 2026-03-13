package com.example.weatherapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatherapp.data.model.WeatherResponse
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(viewModel: WeatherViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()

    val pullToRefreshState = rememberPullToRefreshState()

    if (pullToRefreshState.isRefreshing) {
        LaunchedEffect(true) {
            viewModel.refreshWeather()
        }
    }

    LaunchedEffect(isRefreshing) {
        if (!isRefreshing) {
            pullToRefreshState.endRefresh()
        }
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surface,
            MaterialTheme.colorScheme.background
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .nestedScroll(pullToRefreshState.nestedScrollConnection)
    ) {
        when (val state = uiState) {
            is WeatherUiState.Initial -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = Color.White)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Acquiring accurate location...", color = Color.White)
                }
            }
            is WeatherUiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.White
                )
            }
            is WeatherUiState.Error -> {
                ErrorContent(message = state.message, onRetry = { viewModel.refreshWeather() })
            }
            is WeatherUiState.Success -> {
                WeatherContent(
                    weather = state.weather, 
                    cityName = state.cityName,
                    onSearch = { query, context -> 
                        viewModel.searchCity(query, context)
                    }
                )
            }
        }

        PullToRefreshContainer(
            modifier = Modifier.align(Alignment.TopCenter),
            state = pullToRefreshState,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherContent(weather: WeatherResponse, cityName: String, onSearch: (String, android.content.Context) -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    
    // We can access ViewModel directly for the suggestions to keep parameters simple,
    // or observe them here. We'll observe the ViewModel's new state.
    val viewModel: WeatherViewModel = viewModel()
    val suggestions by viewModel.searchSuggestions.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Spacer(modifier = Modifier.height(48.dp))
            
            // Search Bar with Autocomplete Dropdown
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { 
                        searchQuery = it 
                        viewModel.getSearchSuggestions(it, context)
                    },
                    placeholder = { Text("Search location...", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            if (searchQuery.isNotBlank()) {
                                onSearch(searchQuery, context)
                                focusManager.clearFocus()
                                viewModel.clearSuggestions()
                                searchQuery = "" // Reset after search
                            }
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        cursorColor = MaterialTheme.colorScheme.onSurface,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f)
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                
                DropdownMenu(
                    expanded = suggestions.isNotEmpty(),
                    onDismissRequest = { viewModel.clearSuggestions() },
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    suggestions.forEach { address ->
                        val locationName = buildString {
                            address.locality?.let { append(it) } ?: address.subAdminArea?.let { append(it) } ?: address.featureName?.let { append(it) }
                            address.adminArea?.let { if (isNotEmpty()) append(", $it") else append(it) }
                            address.countryName?.let { if (isNotEmpty()) append(", $it") else append(it) }
                        }.ifBlank { "Unknown Location" }
                        
                        DropdownMenuItem(
                            text = { Text(locationName, color = MaterialTheme.colorScheme.onSurface) },
                            onClick = {
                                viewModel.clearSuggestions()
                                focusManager.clearFocus()
                                searchQuery = ""
                                // Since we already have the Address object with lat/lon, we could bypass searchCity, 
                                // but for consistency we'll just trigger the fetch directly from here to guarantee the exact coordinates clicked.
                                viewModel.fetchWeather(address.latitude, address.longitude, locationName)
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Location Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Location",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = cityName,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Main Temperature 
            Text(
                text = "${weather.current.temperature.toInt()}°",
                fontSize = 112.sp,
                fontWeight = FontWeight.Light,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 112.sp
            )
            
            val desc = getWeatherDescription(weather.current.weatherCode)
            val emoji = getWeatherEmoji(weather.current.weatherCode)
            
            Text(
                text = "$emoji $desc",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Current Weather Details Card (Glassmorphism look)
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    WeatherDetailItem(label = "Wind", value = "${weather.current.windSpeed} km/h")
                    WeatherDetailItem(label = "Lat/Lon", value = "${String.format("%.2f", weather.latitude)} / ${String.format("%.2f", weather.longitude)}")
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }

        // Weekly Forecast (First 7 days)
        weather.daily?.let { daily ->
            item {
                Text(
                    text = "Weekly Forecast",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    textAlign = TextAlign.Start
                )
                
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val count = minOf(7, daily.time.size)
                    items(count) { index ->
                        DailyForecastCard(
                            timeStr = daily.time[index],
                            maxTemp = daily.temperatureMax[index],
                            minTemp = daily.temperatureMin[index],
                            code = daily.weatherCode[index]
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
            }
            
            // Extended / Monthly Forecast (Remaining days)
            if (daily.time.size > 7) {
                item {
                    Text(
                        text = "Extended 16-Day Forecast",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        textAlign = TextAlign.Start
                    )
                }
                
                items(daily.time.size - 7) { offsetIndex ->
                    val index = offsetIndex + 7
                    ExtendedForecastRow(
                        timeStr = daily.time[index],
                        maxTemp = daily.temperatureMax[index],
                        minTemp = daily.temperatureMin[index],
                        code = daily.weatherCode[index]
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun DailyForecastCard(timeStr: String, maxTemp: Double, minTemp: Double, code: Int) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.width(80.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = formatDayOfWeek(timeStr),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha=0.8f),
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = getWeatherEmoji(code),
                fontSize = 28.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${maxTemp.toInt()}°",
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Text(
                text = "${minTemp.toInt()}°",
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha=0.6f),
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun ExtendedForecastRow(timeStr: String, maxTemp: Double, minTemp: Double, code: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
            .padding(vertical = 16.dp, horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = formatFullDate(timeStr),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 16.sp,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = getWeatherEmoji(code),
            fontSize = 24.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Row(horizontalArrangement = Arrangement.End) {
            Text(
                text = "${minTemp.toInt()}°",
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha=0.8f),
                fontSize = 16.sp,
                modifier = Modifier.width(32.dp),
                textAlign = TextAlign.End
            )
            Text(
                text = " / ",
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha=0.6f),
                fontSize = 16.sp
            )
            Text(
                text = "${maxTemp.toInt()}°",
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.width(32.dp),
                textAlign = TextAlign.End
            )
        }
    }
}

@Composable
fun WeatherDetailItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
fun ErrorContent(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = "Error",
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Oops! Something went wrong.",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Text("Retry", color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

// Helpers
fun getWeatherEmoji(code: Int): String {
    return when (code) {
        0 -> "☀️"
        1, 2 -> "⛅"
        3 -> "☁️"
        45, 48 -> "🌫️"
        51, 53, 55, 56, 57 -> "🌦️"
        61, 63, 65, 66, 67, 80, 81, 82 -> "🌧️"
        71, 73, 75, 77, 85, 86 -> "❄️"
        95, 96, 99 -> "⛈️"
        else -> "❓"
    }
}

fun getWeatherDescription(code: Int): String {
    return when (code) {
        0 -> "Clear Sky"
        1, 2, 3 -> "Partly Cloudy"
        45, 48 -> "Foggy"
        51, 53, 55 -> "Drizzle"
        61, 63, 65 -> "Rainy"
        71, 73, 75 -> "Snowy"
        95, 96, 99 -> "Thunderstorm"
        else -> "Unknown"
    }
}

fun formatDayOfWeek(dateString: String): String {
    return try {
        val date = LocalDate.parse(dateString)
        date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
    } catch (e: Exception) {
        dateString
    }
}

fun formatFullDate(dateString: String): String {
    return try {
        val date = LocalDate.parse(dateString)
        "${date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())}, ${date.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())} ${date.dayOfMonth}"
    } catch (e: Exception) {
        dateString
    }
}
