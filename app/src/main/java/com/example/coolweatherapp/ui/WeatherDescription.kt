package com.example.coolweatherapp.ui

/*
 * Esta função transforma o código numérico recebido da API
 * numa descrição mais fácil de entender pelo utilizador.
 */
fun getWeatherDescription(weatherCode: Int): String {
    return when (weatherCode) {
        0 -> "Céu Limpo"
        1 -> "Principalmente Limpo"
        2 -> "Parcialmente Nublado"
        3 -> "Nublado"
        45, 48 -> "Nevoeiro"
        51, 53, 55 -> "Chuvisco"
        61, 63, 65 -> "Chuva"
        71, 73, 75 -> "Neve"
        80, 81, 82 -> "Aguaceiros"
        95, 96, 99 -> "Trovoada"
        else -> "Tempo Indefinido"
    }
}

/*
 * A API devolve a hora no formato:
 * 2026-05-29T10:15
 *
 * Esta função mostra apenas a parte da hora:
 * 10:15
 */
fun formatWeatherTime(time: String): String {
    return if (time.contains("T")) {
        time.substringAfter("T")
    } else {
        time
    }
}