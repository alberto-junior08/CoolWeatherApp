package com.example.coolweatherapp.viewmodel

// Representa tudo o que a interface precisa mostrar
data class WeatherUIState(

    val latitude: Double = 38.7169,
    val longitude: Double = -9.1399,

    val temperature: Double = 0.0,
    val windSpeed: Double = 0.0,
    val windDirection: Double = 0.0,
    val weatherCode: Int = 0,
    val seaLevelPressure: Double = 0.0,
    val time: String = "",

    val isDay: Int = 1,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)