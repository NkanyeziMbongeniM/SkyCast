package com.example.weatherappwithfragments.utils

import android.content.Context
import com.example.weatherappwithfragments.database.AppDatabase
import com.example.weatherappwithfragments.database.entities.WeatherCache
import com.example.weatherappwithfragments.database.repositories.WeatherCacheRepository
import com.example.weatherappwithfragments.models.CurrentWeather
import com.example.weatherappwithfragments.models.FiveDayForecastResponse
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WeatherCacheManager(private val context: Context) {
    
    private val database = AppDatabase.getDatabase(context)
    private val weatherCacheRepository = WeatherCacheRepository(database.weatherCacheDao())
    private val gson = Gson()
    
    /**
     * Cache current weather data
     */
    suspend fun cacheCurrentWeather(locationKey: String, weatherList: List<CurrentWeather>) {
        withContext(Dispatchers.IO) {
            try {
                val weatherJson = gson.toJson(weatherList)
                val cache = WeatherCache(
                    locationKey = locationKey,
                    currentWeatherJson = weatherJson,
                    forecastJson = "", // We'll cache forecast separately
                    lastUpdated = System.currentTimeMillis()
                )
                weatherCacheRepository.insertCache(cache)
            } catch (e: Exception) {
                // Log error but don't crash
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Cache forecast data
     */
    suspend fun cacheForecast(locationKey: String, forecast: FiveDayForecastResponse) {
        withContext(Dispatchers.IO) {
            try {
                val forecastJson = gson.toJson(forecast)
                val existingCache = weatherCacheRepository.getValidCache(locationKey)
                
                val cache = if (existingCache != null) {
                    existingCache.copy(
                        forecastJson = forecastJson,
                        lastUpdated = System.currentTimeMillis()
                    )
                } else {
                    WeatherCache(
                        locationKey = locationKey,
                        currentWeatherJson = "",
                        forecastJson = forecastJson,
                        lastUpdated = System.currentTimeMillis()
                    )
                }
                
                weatherCacheRepository.insertCache(cache)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Get cached current weather
     */
    suspend fun getCachedCurrentWeather(locationKey: String): List<CurrentWeather>? {
        return withContext(Dispatchers.IO) {
            try {
                val cache = weatherCacheRepository.getValidCache(locationKey)
                cache?.currentWeatherJson?.let { json ->
                    if (json.isNotEmpty()) {
                        gson.fromJson(json, Array<CurrentWeather>::class.java).toList()
                    } else null
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }
    
    /**
     * Get cached forecast
     */
    suspend fun getCachedForecast(locationKey: String): FiveDayForecastResponse? {
        return withContext(Dispatchers.IO) {
            try {
                val cache = weatherCacheRepository.getValidCache(locationKey)
                cache?.forecastJson?.let { json ->
                    if (json.isNotEmpty()) {
                        gson.fromJson(json, FiveDayForecastResponse::class.java)
                    } else null
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }
    
    /**
     * Check if cache exists and is valid for location
     */
    suspend fun hasValidCache(locationKey: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val cache = weatherCacheRepository.getValidCache(locationKey)
                cache != null
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }
    
    /**
     * Clear expired cache entries
     */
    fun clearExpiredCache() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                weatherCacheRepository.deleteExpiredCache()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Clear all cache
     */
    fun clearAllCache() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                weatherCacheRepository.clearAllCache()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
