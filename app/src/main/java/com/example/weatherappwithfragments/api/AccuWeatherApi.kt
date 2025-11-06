package com.example.weatherappwithfragments.api

import com.example.weatherappwithfragments.models.*
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

interface AccuWeatherApi {
    
    @GET("locations/v1/cities/search")
    suspend fun searchCities(
        @Header("Authorization") authHeader: String,
        @Query("q") query: String
    ): Response<List<LocationSearchResult>>
    
    @GET("locations/v1/cities/geoposition/search")
    suspend fun reverseGeocode(
        @Header("Authorization") authHeader: String,
        @Query("q") coordinates: String
    ): Response<GeoPositionResult>
    
    @GET("currentconditions/v1/{locationKey}")
    suspend fun getCurrentConditions(
        @Path("locationKey") locationKey: String,
        @Header("Authorization") authHeader: String,
        @Query("details") details: Boolean = true
    ): Response<List<CurrentWeather>>
    
    @GET("forecasts/v1/daily/5day/{locationKey}")
    suspend fun getFiveDayForecast(
        @Path("locationKey") locationKey: String,
        @Header("Authorization") authHeader: String,
        @Query("metric") metric: Boolean = true
    ): Response<FiveDayForecastResponse>
    
    @GET("locations/v1/cities/autocomplete")
    suspend fun autocompleteSearch(
        @Header("Authorization") authHeader: String,
        @Query("q") query: String
    ): Response<List<LocationSearchResult>>
}
