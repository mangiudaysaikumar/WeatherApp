package com.example.weatherapp.ui.theme

import androidx.compose.ui.graphics.Color

// Original Colors
val PrimaryColor = Color(0xFF1E88E5)
val PrimaryLightColor = Color(0xFF6AB7FF)
val PrimaryDarkColor = Color(0xFF005CB2)

val TextColor = Color(0xFFEEEEEE)
val BackgroundColor = Color(0xFF121212)
val CardColor = Color(0xFF1E1E1E)

// New Deep Premium Dark Theme specific colors (used mostly via MaterialTheme, but good to have)
val DarkGradientStart = Color(0xFF1E213A)
val DarkGradientEnd = Color(0xFF0F1016)
val DarkCardOverlay = Color.White.copy(alpha = 0.1f)
val DarkTextPrimary = Color.White
val DarkTextSecondary = Color.LightGray

// New Beautiful Light Theme specific colors
val LightGradientStart = Color(0xFF82B1FF) // Soft bright blue
val LightGradientEnd = Color(0xFFE3F2FD)   // Very light blue
val LightCardOverlay = Color.White.copy(alpha = 0.45f)
val LightTextPrimary = Color(0xFF1A237E) // Deep Navy for high contrast but softer than black
val LightTextSecondary = Color(0xFF3949AB)
