package com.example.myweatherapp.repository

import com.example.myweatherapp.database.WeatherDao
import com.example.myweatherapp.model.SmhiResponse
import com.example.myweatherapp.model.WeatherData
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.URLBuilder
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class WeatherRepository(private val weatherDao: WeatherDao) {
    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
            })
        }
    }

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun getCachedWeather(): List<WeatherData> {
        return weatherDao.getAll()
    }

    suspend fun fetchWeather(latitude: Float, longitude: Float): List<WeatherData> {
        val url = URLBuilder("https://opendata-download-metfcst.smhi.se/api/category/pmp3g/version/2/geotype/point/lon/${longitude}/lat/${latitude}/data.json").build()
        val responseString = client.get(url).bodyAsText()
        val response: SmhiResponse = json.decodeFromString(responseString)

        val weatherDataList = response.timeSeries
            .filter { isWithin7Days(it.validTime) }
            .mapNotNull { timeSeries ->
                val temperature = timeSeries.parameters.find { it.name == "t" }?.values?.firstOrNull()
                val cloudCoverage = timeSeries.parameters.find { it.name == "tcc_mean" }?.values?.firstOrNull()
                val weatherSymbol = timeSeries.parameters.find { it.name == "Wsymb2" }?.values?.firstOrNull()?.toInt()

                if (temperature != null && cloudCoverage != null && weatherSymbol != null) {
                    WeatherData(
                        date = formatDate(timeSeries.validTime),
                        time = formatTime(timeSeries.validTime),
                        temperature = temperature,
                        description = getWeatherDescription(weatherSymbol),
                        icon = getWeatherIcon(weatherSymbol),
                        cloudCoverage = cloudCoverage.toInt()
                    )
                } else {
                    null
                }
            }

        // Clear old data and insert new data
        if (weatherDataList.isNotEmpty()) {
            weatherDao.deleteAll()
            weatherDao.insertAll(weatherDataList)
        }
        
        return weatherDataList
    }

    private fun isWithin7Days(validTime: String): Boolean {
        val dateTime = LocalDateTime.parse(validTime, DateTimeFormatter.ISO_DATE_TIME)
        val today = LocalDate.now()
        val forecastDate = dateTime.toLocalDate()
        return !forecastDate.isBefore(today) && forecastDate.isBefore(today.plusDays(7))
    }

    private fun formatDate(validTime: String): String {
        val formatter = DateTimeFormatter.ofPattern("MMM d")
        val dateTime = LocalDateTime.parse(validTime, DateTimeFormatter.ISO_DATE_TIME)
        return dateTime.format(formatter)
    }

    private fun formatTime(validTime: String): String {
        val formatter = DateTimeFormatter.ofPattern("HH:mm")
        val dateTime = LocalDateTime.parse(validTime, DateTimeFormatter.ISO_DATE_TIME)
        return dateTime.format(formatter)
    }

    private fun getWeatherDescription(wsymb: Int): String {
        return when (wsymb) {
            1 -> "Clear sky"
            2 -> "Nearly clear sky"
            3 -> "Variable cloudiness"
            4 -> "Halfclear sky"
            5 -> "Cloudy sky"
            6 -> "Overcast"
            7 -> "Fog"
            8 -> "Light rain showers"
            9 -> "Moderate rain showers"
            10 -> "Heavy rain showers"
            11 -> "Thunderstorm"
            12 -> "Light sleet showers"
            13 -> "Moderate sleet showers"
            14 -> "Heavy sleet showers"
            15 -> "Light snow showers"
            16 -> "Moderate snow showers"
            17 -> "Heavy snow showers"
            18 -> "Light rain"
            19 -> "Moderate rain"
            20 -> "Heavy rain"
            21 -> "Thunder"
            22 -> "Light sleet"
            23 -> "Moderate sleet"
            24 -> "Heavy sleet"
            25 -> "Light snowfall"
            26 -> "Moderate snowfall"
            27 -> "Heavy snowfall"
            else -> "Unknown"
        }
    }

    private fun getWeatherIcon(wsymb: Int): String {
        return when (wsymb) {
            1, 2 -> "☀️"
            3, 4 -> "⛅"
            5, 6 -> "☁️"
            7 -> "🌫️"
            8, 9, 10, 18, 19, 20 -> "🌧️"
            11, 21 -> "⛈️"
            12, 13, 14, 22, 23, 24 -> "🌨️"
            15, 16, 17, 25, 26, 27 -> "❄️"
            else -> "❓"
        }
    }
}
