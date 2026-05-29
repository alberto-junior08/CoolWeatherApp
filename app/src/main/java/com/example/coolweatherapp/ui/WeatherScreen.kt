package com.example.coolweatherapp.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coolweatherapp.data.WMO_WeatherCode
import com.example.coolweatherapp.data.getWeatherCodeMap
import com.example.coolweatherapp.viewmodel.WeatherViewModel

/*
 * Ficheiro principal da interface em Jetpack Compose.
 *
 * Este ficheiro não faz chamadas diretas à API.
 * Ele apenas observa os dados vindos do ViewModel
 * e mostra esses dados no ecrã.
 *
 * A função WeatherUI decide qual layout será usado:
 * - PortraitWeatherUI para vertical
 * - LandscapeWeatherUI para horizontal
 */
@Composable
fun WeatherUI(
    weatherViewModel: WeatherViewModel = viewModel()
) {
    // Recebe o estado atual da aplicação vindo do ViewModel.
    // Sempre que o estado muda, a interface é atualizada automaticamente.
    val weatherUIState by weatherViewModel.uiState.collectAsState()

    // Guarda o texto escrito nos campos de latitude e longitude.
    // Isto permite escrever valores com vírgula, ponto ou sinal negativo sem problemas.
    var latitudeText by remember {
        mutableStateOf(weatherUIState.latitude.toString())
    }

    var longitudeText by remember {
        mutableStateOf(weatherUIState.longitude.toString())
    }

    // Verifica a orientação atual do telemóvel.
    // Assim conseguimos usar um layout diferente em portrait e landscape.
    val configuration = LocalConfiguration.current

    // Função chamada sempre que o utilizador altera a latitude.
    val onLatitudeChange: (String) -> Unit = { newValue ->

        // Atualiza primeiro o texto mostrado no campo.
        latitudeText = newValue

        // Converte vírgula para ponto para aceitar os dois formatos.
        newValue.replace(",", ".").toDoubleOrNull()?.let {
            weatherViewModel.updateLatitude(it)
        }
    }

    // Função chamada sempre que o utilizador altera a longitude.
    val onLongitudeChange: (String) -> Unit = { newValue ->

        // Atualiza primeiro o texto mostrado no campo.
        longitudeText = newValue

        // Converte vírgula para ponto para aceitar os dois formatos.
        newValue.replace(",", ".").toDoubleOrNull()?.let {
            weatherViewModel.updateLongitude(it)
        }
    }

    // Função chamada quando o utilizador carrega no botão.
    // A lógica de buscar os dados está dentro do ViewModel.
    val onUpdateButtonClick: () -> Unit = {
        weatherViewModel.fetchWeather()
    }

    // Escolhe o ícone correto de acordo com o weather code e se é dia/noite.
    val weatherIcon = getWeatherIcon(
        weatherCode = weatherUIState.weatherCode,
        isDay = weatherUIState.isDay
    )

    // Define as cores de fundo.
    // Durante o dia usamos tons claros.
    // Durante a noite usamos tons escuros.
    val backgroundColors = if (weatherUIState.isDay == 1) {
        listOf(
            Color(0xFF87CEEB),
            Color(0xFFE0F7FA)
        )
    } else {
        listOf(
            Color(0xFF0D1B2A),
            Color(0xFF1B263B)
        )
    }

    // Box usada para aplicar o fundo em todo o ecrã.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(backgroundColors))
    ) {

        // Escolhe automaticamente a interface vertical ou horizontal.
        if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            LandscapeWeatherUI(
                weatherIcon = weatherIcon,
                latitudeText = latitudeText,
                longitudeText = longitudeText,
                temperature = weatherUIState.temperature,
                windSpeed = weatherUIState.windSpeed,
                windDirection = weatherUIState.windDirection,
                weatherCode = weatherUIState.weatherCode,
                seaLevelPressure = weatherUIState.seaLevelPressure,
                time = weatherUIState.time,
                isLoading = weatherUIState.isLoading,
                errorMessage = weatherUIState.errorMessage,
                onLatitudeChange = onLatitudeChange,
                onLongitudeChange = onLongitudeChange,
                onUpdateButtonClick = onUpdateButtonClick
            )
        } else {
            PortraitWeatherUI(
                weatherIcon = weatherIcon,
                latitudeText = latitudeText,
                longitudeText = longitudeText,
                temperature = weatherUIState.temperature,
                windSpeed = weatherUIState.windSpeed,
                windDirection = weatherUIState.windDirection,
                weatherCode = weatherUIState.weatherCode,
                seaLevelPressure = weatherUIState.seaLevelPressure,
                time = weatherUIState.time,
                isLoading = weatherUIState.isLoading,
                errorMessage = weatherUIState.errorMessage,
                onLatitudeChange = onLatitudeChange,
                onLongitudeChange = onLongitudeChange,
                onUpdateButtonClick = onUpdateButtonClick
            )
        }
    }
}

/*
 * Interface utilizada quando o telemóvel está na vertical.
 *
 * Nesta versão, os elementos ficam organizados em coluna:
 * 1. Cabeçalho com ícone e temperatura
 * 2. Campos de coordenadas
 * 3. Cartões com os dados do tempo
 */
@Composable
fun PortraitWeatherUI(
    weatherIcon: Int,
    latitudeText: String,
    longitudeText: String,
    temperature: Double,
    windSpeed: Double,
    windDirection: Double,
    weatherCode: Int,
    seaLevelPressure: Double,
    time: String,
    isLoading: Boolean,
    errorMessage: String?,
    onLatitudeChange: (String) -> Unit,
    onLongitudeChange: (String) -> Unit,
    onUpdateButtonClick: () -> Unit
) {
    // verticalScroll evita que o conteúdo fique cortado em ecrãs pequenos.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {

        // Mostra o ícone do tempo, a temperatura e o weather code.
        WeatherHeader(
            weatherIcon = weatherIcon,
            temperature = temperature,
            weatherDescription = getWeatherDescription(weatherCode)
        )

        // Campos para alterar latitude e longitude.
        CoordinatesCard(
            latitudeText = latitudeText,
            longitudeText = longitudeText,
            onLatitudeChange = onLatitudeChange,
            onLongitudeChange = onLongitudeChange,
            onUpdateButtonClick = onUpdateButtonClick
        )

        // Mostra loading enquanto a API está a ser chamada.
        if (isLoading) {
            CircularProgressIndicator()
        }

        // Mostra mensagem de erro caso exista.
        errorMessage?.let {
            Text(text = it)
        }

        // Mostra os dados meteorológicos em cartões.
        WeatherCard(
            windSpeed = windSpeed,
            windDirection = windDirection,
            seaLevelPressure = seaLevelPressure,
            time = time
        )
    }
}

/*
 * Interface utilizada quando o telemóvel está na horizontal.
 *
 * Nesta versão, dividimos o ecrã em duas colunas:
 * - Lado esquerdo: cabeçalho e campos
 * - Lado direito: dados meteorológicos
 */
@Composable
fun LandscapeWeatherUI(
    weatherIcon: Int,
    latitudeText: String,
    longitudeText: String,
    temperature: Double,
    windSpeed: Double,
    windDirection: Double,
    weatherCode: Int,
    seaLevelPressure: Double,
    time: String,
    isLoading: Boolean,
    errorMessage: String?,
    onLatitudeChange: (String) -> Unit,
    onLongitudeChange: (String) -> Unit,
    onUpdateButtonClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // Coluna da esquerda: informação principal e input do utilizador.
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            WeatherHeader(
                weatherIcon = weatherIcon,
                temperature = temperature,
                weatherDescription = getWeatherDescription(weatherCode)
            )
            CoordinatesCard(
                latitudeText = latitudeText,
                longitudeText = longitudeText,
                onLatitudeChange = onLatitudeChange,
                onLongitudeChange = onLongitudeChange,
                onUpdateButtonClick = onUpdateButtonClick
            )
        }

        // Coluna da direita: loading, erro e dados meteorológicos.
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator()
            }

            errorMessage?.let {
                Text(text = it)
            }

            WeatherCard(
                windSpeed = windSpeed,
                windDirection = windDirection,
                seaLevelPressure = seaLevelPressure,
                time = time
            )
        }
    }
}

/*
 * Função responsável por escolher a imagem correta do tempo.
 *
 * A API devolve apenas um código numérico.
 * Esta função transforma esse código no nome de uma imagem
 * existente na pasta drawable.
 */
@Composable
fun getWeatherIcon(
    weatherCode: Int,
    isDay: Int
): Int {
    val context = LocalContext.current

    // Mapa que liga o código meteorológico ao enum WMO_WeatherCode.
    val weatherMap = getWeatherCodeMap()

    // Procura o código atual recebido da API.
    val code = weatherMap[weatherCode]

    // Para céu limpo/parcialmente limpo usamos imagem diferente de dia e de noite.
    val imageName = when (code) {
        WMO_WeatherCode.CLEAR_SKY,
        WMO_WeatherCode.MAINLY_CLEAR,
        WMO_WeatherCode.PARTLY_CLOUDY -> {
            if (isDay == 1) {
                "${code.image}day"
            } else {
                "${code.image}night"
            }
        }

        // Para os restantes códigos, usamos diretamente o nome da imagem.
        else -> code?.image ?: "clear_day"
    }

    // Converte o nome da imagem no respetivo ID do recurso drawable.
    return context.resources.getIdentifier(
        imageName,
        "drawable",
        context.packageName
    )
}