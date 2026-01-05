package com.example.myweatherapp.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myweatherapp.model.WeatherData

@Dao
interface WeatherDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(weatherData: List<WeatherData>)

    @Query("SELECT * FROM weather_data")
    suspend fun getAll(): List<WeatherData>

    @Query("DELETE FROM weather_data")
    suspend fun deleteAll()
}
