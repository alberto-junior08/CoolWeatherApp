package com.example.coolweatherapp.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

// Classe responsável por comunicar com a API
class WeatherApiClient {

    // Cliente HTTP do Ktor
    private val client = HttpClient(Android) {

        // Configura o suporte a JSON
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                }
            )
        }
    }

    // Função que vai buscar os dados do tempo
    suspend fun getWeatherData(
        latitude: Double,
        longitude: Double
    ): WeatherData {

        val url = """
            https://api.open-meteo.com/v1/forecast
            ?latitude=$latitude
            &longitude=$longitude
            &current=temperature_2m,wind_speed_10m,wind_direction_10m,weather_code,is_day
            &hourly=pressure_msl
            &timezone=auto
        """.trimIndent().replace("\n", "")

        println("URL chamada: $url")

        return client.get(url).body()
    }
}