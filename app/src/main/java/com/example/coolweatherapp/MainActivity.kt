package com.example.coolweatherapp

import android.content.res.Configuration
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import java.io.InputStreamReader
import java.net.URL
import java.util.Locale

class MainActivity : AppCompatActivity() {

    // Variável para escolher tema dia/noite
    private var day: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {

        // Escolhe o tema antes de abrir o layout
        when (resources.configuration.orientation) {
            Configuration.ORIENTATION_LANDSCAPE -> {
                if (day) {
                    setTheme(R.style.Theme_Day_Land)
                } else {
                    setTheme(R.style.Theme_Night_Land)
                }
            }

            else -> {
                if (day) {
                    setTheme(R.style.Theme_Day)
                } else {
                    setTheme(R.style.Theme_Night)
                }
            }
        }

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Liga as variáveis aos componentes do layout
        val latitudeInput: EditText = findViewById(R.id.latitudeInput)
        val longitudeInput: EditText = findViewById(R.id.longitudeInput)
        val updateButton: Button = findViewById(R.id.updateButton)

        // Valores iniciais pedidos no enunciado
        latitudeInput.setText("38.076")
        longitudeInput.setText("-9.12")

        // Atualiza logo ao abrir
        fetchWeatherData(38.076, -9.12)

        // Atualiza quando o utilizador clicar no botão
        updateButton.setOnClickListener {
            val latText = latitudeInput.text.toString().trim().replace(',', '.')
            val lonText = longitudeInput.text.toString().trim().replace(',', '.')

            val lat = latText.toDoubleOrNull() ?: 38.076
            val lon = lonText.toDoubleOrNull() ?: -9.12

            fetchWeatherData(lat, lon)
        }
    }

    // Função que faz o pedido à API
    private fun WeatherAPI_Call(lat: Double, lon: Double): WeatherData {
        val reqString = buildString {
            append("https://api.open-meteo.com/v1/forecast?")
            append("latitude=$lat&longitude=$lon&")
            append("current=temperature_2m,wind_speed_10m,wind_direction_10m,weather_code,is_day&")
            append("hourly=pressure_msl&")
            append("timezone=auto")
        }

        val url = URL(reqString)

        url.openStream().use { input ->
            return Gson().fromJson(
                InputStreamReader(input, "UTF-8"),
                WeatherData::class.java
            )
        }
    }

    // Faz o pedido numa thread secundária
    private fun fetchWeatherData(lat: Double, lon: Double) {
        Thread {
            try {
                val weather = WeatherAPI_Call(lat, lon)
                updateUI(weather)
            } catch (e: Exception) {
                e.printStackTrace()

                runOnUiThread {
                    findViewById<TextView>(R.id.pressureValue).text = "Erro"
                    findViewById<TextView>(R.id.windDirectionValue).text = "Erro"
                    findViewById<TextView>(R.id.windSpeedValue).text = "Erro"
                    findViewById<TextView>(R.id.temperatureValue).text = "Erro"
                    findViewById<TextView>(R.id.timeValue).text = "Falha na API"
                }
            }
        }.start()
    }

    // Atualiza a interface com os dados recebidos
    private fun updateUI(request: WeatherData) {
        runOnUiThread {
            val weatherImage: ImageView = findViewById(R.id.weatherImage)

            val latitudeValue: TextView = findViewById(R.id.latitudeValue)
            val longitudeValue: TextView = findViewById(R.id.longitudeValue)
            val pressureValue: TextView = findViewById(R.id.pressureValue)
            val windDirectionValue: TextView = findViewById(R.id.windDirectionValue)
            val windSpeedValue: TextView = findViewById(R.id.windSpeedValue)
            val temperatureValue: TextView = findViewById(R.id.temperatureValue)
            val timeValue: TextView = findViewById(R.id.timeValue)

            // Mostra latitude e longitude reais da resposta
            latitudeValue.text = request.latitude.toString()
            longitudeValue.text = request.longitude.toString()

            // Mostra direção do vento
            windDirectionValue.text = String.format(
                Locale.US,
                "%.0f°",
                request.current.wind_direction_10m
            )

            // Mostra velocidade do vento
            windSpeedValue.text = String.format(
                Locale.US,
                "%.1f km/h",
                request.current.wind_speed_10m
            )

            // Mostra temperatura
            temperatureValue.text = String.format(
                Locale.US,
                "%.1f °C",
                request.current.temperature_2m
            )

            // Mostra a hora atual devolvida pela API
            timeValue.text = request.current.time

            // Como só pedimos pressure_msl em hourly,
            // usamos o primeiro valor disponível
            val pressureText = if (request.hourly.pressure_msl.isNotEmpty()) {
                request.hourly.pressure_msl[0]
            } else {
                null
            }

            pressureValue.text = if (pressureText != null) {
                String.format(Locale.US, "%.1f hPa", pressureText)
            } else {
                "--"
            }

            // A própria API já devolve se é dia ou noite
            day = request.current.is_day == 1

            // Procuramos o ConstraintLayout principal do ecrã
            val container = findViewById<androidx.constraintlayout.widget.ConstraintLayout>(R.id.container)

            // Verifica se o telemóvel está em landscape ou portrait
            if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {

                // Landscape
                if (day) {
                    container.setBackgroundResource(R.drawable.sunny_bg_land)
                } else {
                    container.setBackgroundResource(R.drawable.night_bg_land)
                }

            } else {
                // Portrait
                if (day) {
                    container.setBackgroundResource(R.drawable.sunny_bg)
                } else {
                    container.setBackgroundResource(R.drawable.night_bg)
                }
            }

            // Escolhe a imagem do estado do tempo
            val weatherMap = getWeatherCodeMap()
            val wCode = weatherMap[request.current.weather_code] ?: return@runOnUiThread

            val imageName = when (wCode) {
                WMO_WeatherCode.CLEAR_SKY,
                WMO_WeatherCode.MAINLY_CLEAR,
                WMO_WeatherCode.PARTLY_CLOUDY -> {
                    if (day) {
                        wCode.image + "day"
                    } else {
                        wCode.image + "night"
                    }
                }

                else -> wCode.image
            }

            if (!imageName.isNullOrEmpty()) {
                val resId = resources.getIdentifier(imageName, "drawable", packageName)
                if (resId != 0) {
                    weatherImage.setImageResource(resId)
                }
            }
        }
    }
}