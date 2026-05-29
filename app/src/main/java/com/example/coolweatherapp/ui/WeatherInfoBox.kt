package com.example.coolweatherapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/*
 * Cartão reutilizável utilizado para apresentar
 * informações meteorológicas.
 *
 * Exemplos:
 * - Vento
 * - Direção
 * - Pressão
 * - Horário
 */
@Composable
fun WeatherInfoBox(
    title: String,
    value: String
) {

    Card(
        modifier = Modifier.width(160.dp),

        shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color(0xE6FFFFFF)
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 6.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(20.dp),

            horizontalAlignment = Alignment.Start,

            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Text(
                text = title.uppercase(),

                style = MaterialTheme.typography.labelLarge,

                color = Color.DarkGray
            )

            Text(
                text = value,

                style = MaterialTheme.typography.headlineSmall,

                color = Color(0xFF003178)
            )
        }
    }
}