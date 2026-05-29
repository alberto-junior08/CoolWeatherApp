package com.example.coolweatherapp.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * Cabeçalho principal da aplicação.
 *
 * Mostra:
 * - ícone do tempo
 * - temperatura em destaque
 * - descrição simples do clima
 */
@Composable
fun WeatherHeader(
    weatherIcon: Int,
    temperature: Double,
    weatherDescription: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Image(
            painter = painterResource(id = weatherIcon),
            contentDescription = "Weather icon",
            modifier = Modifier.height(150.dp),
            contentScale = ContentScale.Fit
        )

        Text(
            text = "${temperature}°C",
            fontSize = 68.sp,
            color = Color(0xFF003178)
        )

        Text(
            text = weatherDescription,
            style = MaterialTheme.typography.headlineSmall,
            color = Color(0xFF374951)
        )
    }
}