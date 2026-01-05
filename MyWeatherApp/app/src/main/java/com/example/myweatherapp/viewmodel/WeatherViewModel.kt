package com.example.myweatherapp.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myweatherapp.database.WeatherDatabase
import com.example.myweatherapp.model.WeatherData
import com.example.myweatherapp.repository.WeatherRepository
import com.example.myweatherapp.model.ConnectivityChecker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WeatherViewModel(application: Application) : AndroidViewModel(application) {
    val weatherData = mutableStateOf<List<WeatherData>?>(null)
    val error = mutableStateOf<String?>(null)
    val isOnline = mutableStateOf(true)
    val latitude = mutableStateOf("58.0")
    val longitude = mutableStateOf("16.0")

    private val repository: WeatherRepository
    private val connectivityChecker: ConnectivityChecker

    init {
        val weatherDao = WeatherDatabase.getDatabase(application).weatherDao()
        repository = WeatherRepository(weatherDao)
        connectivityChecker = ConnectivityChecker(application)
        loadInitialData()
    }

    private fun loadInitialData() {
        if (connectivityChecker.isOnline()) {
            fetchWeather()
        } else {
            isOnline.value = false
            loadCachedWeather()
        }
    }

    private fun loadCachedWeather() {
        viewModelScope.launch {
            error.value = null // Clear previous errors
            val cachedData = withContext(Dispatchers.IO) {
                repository.getCachedWeather()
            }
            if (cachedData.isNotEmpty()) {
                weatherData.value = cachedData
                if (!connectivityChecker.isOnline()) {
                    isOnline.value = false
                }
            } else {
                error.value = "No internet connection and no cached data available."
            }
        }
    }

    fun fetchWeather() {
        if (!connectivityChecker.isOnline()) {
            isOnline.value = false
            // Don't set a hard error, just show the banner and rely on cache.
            loadCachedWeather()
            return
        }

        isOnline.value = true
        error.value = null // Clear errors when attempting a new fetch
        val lat = latitude.value.toFloatOrNull()
        val lon = longitude.value.toFloatOrNull()

        if (lat == null || lon == null) {
            error.value = "Invalid latitude or longitude"
            return
        }

        viewModelScope.launch {
            try {
                val fetchedData = withContext(Dispatchers.IO) {
                    repository.fetchWeather(lat, lon)
                }
                if (fetchedData.isNotEmpty()) {
                    weatherData.value = fetchedData
                } else if (!connectivityChecker.isOnline()){
                    loadCachedWeather()
                }
            } catch (e: Exception) {
                // If fetch fails, show offline banner and load from cache.
                isOnline.value = false
                loadCachedWeather()
            }
        }
    }
}
