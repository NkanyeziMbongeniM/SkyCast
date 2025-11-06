package com.example.weatherappwithfragments.database.repositories

import com.example.weatherappwithfragments.database.daos.WeatherCacheDao
import com.example.weatherappwithfragments.database.entities.WeatherCache
class WeatherCacheRepository(
    private val weatherCacheDao: WeatherCacheDao
) {
    suspend fun getValidCache(locationKey: String, currentTime: Long = System.currentTimeMillis()): WeatherCache? = 
        weatherCacheDao.getValidCache(locationKey, currentTime)
    
    suspend fun insertCache(cache: WeatherCache) = 
        weatherCacheDao.insertCache(cache)
    
    suspend fun deleteExpiredCache(currentTime: Long = System.currentTimeMillis()) = 
        weatherCacheDao.deleteExpiredCache(currentTime)
    
    suspend fun deleteCacheByLocation(locationKey: String) = 
        weatherCacheDao.deleteCacheByLocation(locationKey)
    
    suspend fun clearAllCache() = 
        weatherCacheDao.clearAllCache()
}
