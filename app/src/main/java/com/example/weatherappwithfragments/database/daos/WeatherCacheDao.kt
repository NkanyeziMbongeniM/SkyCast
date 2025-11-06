package com.example.weatherappwithfragments.database.daos

import androidx.room.*
import com.example.weatherappwithfragments.database.entities.WeatherCache

@Dao
interface WeatherCacheDao {
    @Query("SELECT * FROM weather_cache WHERE locationKey = :locationKey AND expiresAt > :currentTime LIMIT 1")
    suspend fun getValidCache(locationKey: String, currentTime: Long = System.currentTimeMillis()): WeatherCache?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCache(cache: WeatherCache)

    @Query("DELETE FROM weather_cache WHERE expiresAt < :currentTime")
    suspend fun deleteExpiredCache(currentTime: Long = System.currentTimeMillis())

    @Query("DELETE FROM weather_cache WHERE locationKey = :locationKey")
    suspend fun deleteCacheByLocation(locationKey: String)

    @Query("DELETE FROM weather_cache")
    suspend fun clearAllCache()
}
