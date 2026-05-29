package com.example.coolweatherapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coolweatherapp.data.WeatherApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WeatherViewModel : ViewModel() {

    private val apiClient = WeatherApiClient()

    private val _uiState = MutableStateFlow(WeatherUIState())
    val uiState: StateFlow<WeatherUIState> = _uiState.asStateFlow()

    fun updateLatitude(newLatitude: Double) {
        _uiState.value = _uiState.value.copy(latitude = newLatitude)
    }

    fun updateLongitude(newLongitude: Double) {
        _uiState.value = _uiState.value.copy(longitude = newLongitude)
    }

    fun fetchWeather() {
        viewModelScope.launch {

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            try {
                val weatherData = apiClient.getWeatherData(
                    latitude = _uiState.value.latitude,
                    longitude = _uiState.value.longitude
                )

                val pressure = weatherData.hourly.pressure_msl.firstOrNull() ?: 0.0

                _uiState.value = _uiState.value.copy(
                    temperature = weatherData.current.temperature_2m,
                    windSpeed = weatherData.current.wind_speed_10m,
                    windDirection = weatherData.current.wind_direction_10m,
                    weatherCode = weatherData.current.weather_code,
                    seaLevelPressure = pressure,
                    time = weatherData.current.time,
                    isDay = weatherData.current.is_day,
                    isLoading = false
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Erro ao buscar dados do tempo"
                )
            }
        }
    }
}