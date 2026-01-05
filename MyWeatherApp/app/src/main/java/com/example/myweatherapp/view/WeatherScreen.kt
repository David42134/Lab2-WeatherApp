package com.example.myweatherapp.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myweatherapp.model.WeatherData
import com.example.myweatherapp.ui.theme.MyWeatherAppTheme
import com.example.myweatherapp.viewmodel.WeatherViewModel

@Composable
fun WeatherScreen(modifier: Modifier = Modifier, weatherViewModel: WeatherViewModel = viewModel()) {
    val weatherDataList = weatherViewModel.weatherData.value
    val error = weatherViewModel.error.value
    val isOnline = weatherViewModel.isOnline.value
    val lat = weatherViewModel.latitude.value
    val lon = weatherViewModel.longitude.value

    Column(modifier = modifier.padding(16.dp)) {
        if (!isOnline) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.Yellow
            ) {
                Text(
                    text = "Offline: Displaying cached data.",
                    modifier = Modifier.padding(8.dp),
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextField(
                value = lat,
                onValueChange = { weatherViewModel.latitude.value = it },
                label = { Text("Latitude") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            TextField(
                value = lon,
                onValueChange = { weatherViewModel.longitude.value = it },
                label = { Text("Longitude") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = { weatherViewModel.fetchWeather() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Fetch Weather")
        }
        Spacer(modifier = Modifier.height(16.dp))
        WeatherContent(weatherDataList, error)
    }
}

@Composable
fun WeatherContent(weatherDataList: List<WeatherData>?, error: String?, modifier: Modifier = Modifier) {
    when {
        error != null -> {
            Text(
                text = error,
                color = Color.Red,
                modifier = modifier.padding(16.dp)
            )
        }
        weatherDataList != null -> {
            LazyColumn(modifier = modifier) {
                items(weatherDataList) { weatherData ->
                    WeatherRow(weatherData = weatherData)
                    HorizontalDivider()
                }
            }
        }
        else -> {
            Text(text = "Enter coordinates and fetch weather", modifier = modifier.padding(16.dp))
        }
    }
}

@Composable
fun WeatherRow(weatherData: WeatherData, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "${weatherData.date}, ${weatherData.time}", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = weatherData.description, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Cloud Coverage: ${weatherData.cloudCoverage}%", style = MaterialTheme.typography.bodySmall)
            }
            Text(text = "${weatherData.temperature}°C", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = weatherData.icon,
                modifier = Modifier.size(40.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineLarge
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WeatherScreenPreview() {
    val mockData = listOf(
        WeatherData(date = "Jun 23", time = "14:00", temperature = 28.0, description = "Sunny", icon = "☀️", cloudCoverage = 10),
        WeatherData(date = "Jun 23", time = "15:00", temperature = 28.5, description = "Sunny", icon = "☀️", cloudCoverage = 15),
        WeatherData(date = "Jun 23", time = "16:00", temperature = 27.8, description = "Cloudy", icon = "☁️", cloudCoverage = 50)
    )
    MyWeatherAppTheme {
        WeatherContent(weatherDataList = mockData, error = null)
    }
}

@Preview(showBackground = true, name = "Loading State")
@Composable
fun WeatherScreenLoadingPreview() {
    MyWeatherAppTheme {
        WeatherContent(weatherDataList = null, error = null)
    }
}

@Preview(showBackground = true, name = "Error State")
@Composable
fun WeatherScreenErrorPreview() {
    MyWeatherAppTheme {
        WeatherContent(weatherDataList = null, error = "Failed to fetch weather data")
    }
}

@Preview(showBackground = true, name = "Offline State")
@Composable
fun WeatherScreenOfflinePreview() {
    MyWeatherAppTheme {
        WeatherScreen()
    }
}
