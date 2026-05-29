package com.example.coolweatherapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/*
 * Componente responsável por mostrar os dados meteorológicos
 * em pequenos cartões organizados por linhas
 *
 * n fazemos chamadas à API
 * Apenas recebemos os dados já tratados pelo ViewModel
 * e mostramos esses dados na interface
 */
@Composable
fun WeatherCard(
    windSpeed: Double,
    windDirection: Double,
    seaLevelPressure: Double,
    time: String
) {
    // Organiza os grupos de cartões na vertical
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // Primeira linha: vento e direção do vento
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            WeatherInfoBox(
                title = "Wind",
                value = "$windSpeed km/h"
            )

            WeatherInfoBox(
                title = "Direction",
                value = "$windDirection°"
            )
        }

        // Segunda linha: pressão atmosférica e hora
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            WeatherInfoBox(
                title = "Pressure",
                value = "$seaLevelPressure hPa"
            )

            WeatherInfoBox(
                title = "Time",
                value = time
            )
        }
    }
}