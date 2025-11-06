package com.example.weatherappwithfragments.api

import com.example.weatherappwithfragments.BuildConfig
import com.example.weatherappwithfragments.models.*
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiService {
    
    private const val BASE_URL = "https://dataservice.accuweather.com/"
    
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
    
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    
    val api: AccuWeatherApi = retrofit.create(AccuWeatherApi::class.java)
    
    suspend fun searchCities(query: String): Result<List<LocationSearchResult>> {
        return try {
            val response = api.searchCities("Bearer ${BuildConfig.ACCUWEATHER_API_KEY}", query)
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("API Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun reverseGeocode(latitude: Double, longitude: Double): Result<GeoPositionResult> {
        return try {
            val response = api.reverseGeocode("Bearer ${BuildConfig.ACCUWEATHER_API_KEY}", "$latitude,$longitude")
            if (response.isSuccessful) {
                val result = response.body()
                if (result != null) {
                    Result.success(result)
                } else {
                    Result.failure(Exception("No location data received"))
                }
            } else {
                Result.failure(Exception("API Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getCurrentConditions(locationKey: String): Result<List<CurrentWeather>> {
        return try {
            android.util.Log.d("ApiService", "Calling getCurrentConditions for locationKey: $locationKey")
            val response = api.getCurrentConditions(locationKey, "Bearer ${BuildConfig.ACCUWEATHER_API_KEY}")
            android.util.Log.d("ApiService", "Weather API response: ${response.code()}, success: ${response.isSuccessful}")
            if (response.isSuccessful) {
                val body = response.body()
                android.util.Log.d("ApiService", "Weather response body size: ${body?.size ?: 0}")
                Result.success(body ?: emptyList())
            } else {
                android.util.Log.e("ApiService", "Weather API error: ${response.code()} ${response.message()}")
                Result.failure(Exception("API Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            android.util.Log.e("ApiService", "Weather API exception: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    suspend fun getFiveDayForecast(locationKey: String): Result<FiveDayForecastResponse> {
        return try {
            val response = api.getFiveDayForecast(locationKey, "Bearer ${BuildConfig.ACCUWEATHER_API_KEY}")
            if (response.isSuccessful) {
                val result = response.body()
                if (result != null) {
                    Result.success(result)
                } else {
                    Result.failure(Exception("No forecast data received"))
                }
            } else {
                Result.failure(Exception("API Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun autocompleteCities(query: String): Result<List<LocationSearchResult>> {
        return try {
            val response = api.autocompleteSearch("Bearer ${BuildConfig.ACCUWEATHER_API_KEY}", query)
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("API Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
