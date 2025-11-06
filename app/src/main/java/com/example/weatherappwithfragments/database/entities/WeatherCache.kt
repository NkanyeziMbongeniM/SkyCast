package com.example.weatherappwithfragments.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather_cache")
data class WeatherCache(
    @PrimaryKey
    val locationKey: String,
    val currentWeatherJson: String,
    val forecastJson: String,
    val lastUpdated: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + (30 * 60 * 1000) // 30 minutes
)
