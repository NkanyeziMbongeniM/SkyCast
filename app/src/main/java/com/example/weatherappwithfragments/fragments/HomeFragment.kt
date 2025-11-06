package com.example.weatherappwithfragments.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.weatherappwithfragments.databinding.FragmentHomeBinding
import androidx.fragment.app.commit
import com.example.weatherappwithfragments.R
import com.example.weatherappwithfragments.utils.LocationHelper
import com.example.weatherappwithfragments.utils.WeatherTipsHelper
import com.example.weatherappwithfragments.utils.SessionManager
import com.example.weatherappwithfragments.utils.NetworkUtil
import com.example.weatherappwithfragments.utils.WeatherCacheManager
import com.example.weatherappwithfragments.database.AppDatabase
import com.example.weatherappwithfragments.database.repositories.SavedCityRepository
import com.example.weatherappwithfragments.database.repositories.GamificationDataRepository
import com.example.weatherappwithfragments.api.ApiService
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.*
import java.text.SimpleDateFormat
import java.util.*

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private var locationHelper: LocationHelper? = null
    private lateinit var sessionManager: SessionManager
    private lateinit var savedCityRepository: SavedCityRepository
    private lateinit var weatherCacheManager: WeatherCacheManager
    private lateinit var gamificationRepository: GamificationDataRepository
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    
    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) fetchLocationWeather() else { /* silently ignore */ }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        
        // Initialize dependencies
        locationHelper = LocationHelper(requireActivity())
        sessionManager = SessionManager(requireActivity())
        weatherCacheManager = WeatherCacheManager(requireActivity())
        
        // Initialize database and repositories in background to avoid blocking UI
        scope.launch(Dispatchers.IO) {
            val database = AppDatabase.getDatabase(requireActivity())
            savedCityRepository = SavedCityRepository(database.savedCityDao())
            gamificationRepository = GamificationDataRepository(database.gamificationDataDao())
            
            // Load weather data after initialization
            withContext(Dispatchers.Main) {
                loadWeatherData()
            }
        }
        
        setupUI()
        
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        scope.cancel()
        _binding = null
    }

    private fun setupUI() {
        // Setup refresh functionality
        binding.swipeRefresh.setOnRefreshListener {
            loadWeatherData()
        }

        // Setup navigation buttons
        binding.btnTodayForecast.setOnClickListener {
            parentFragmentManager.commit {
                replace(R.id.fragment_container, OneDayWeatherFragment())
            }
        }
        
        binding.btnFiveDayForecast.setOnClickListener {
            parentFragmentManager.commit {
                replace(R.id.fragment_container, FiveDayWeatherFragment())
            }
        }

        // Setup settings button
        binding.btnSettings.setOnClickListener {
            parentFragmentManager.commit {
                replace(R.id.fragment_container, SettingsFragment())
                addToBackStack(null)
            }
        }
    }

    private fun loadWeatherData() {
        showLoading(true)
        android.util.Log.d("HomeFragment", "loadWeatherData called")
        
        // Get current user's primary city or use location
        val userId = sessionManager.getCurrentUserId()
        if (userId != null) {
            android.util.Log.d("HomeFragment", "User logged in, checking for primary city")
            scope.launch {
                try {
                    val primaryCity = savedCityRepository.getPrimaryCity(userId)
                    if (primaryCity != null) {
                        android.util.Log.d("HomeFragment", "Found primary city: ${primaryCity.cityName}")
                        loadWeatherForCity(primaryCity.locationKey, primaryCity.cityName)
                    } else {
                        android.util.Log.d("HomeFragment", "No primary city found, fetching location weather")
                        // No saved cities, try to get location weather
                        fetchLocationWeather()
                    }
                } catch (e: Exception) {
                    android.util.Log.e("HomeFragment", "Error loading weather data: ${e.message}")
                    showError("Failed to load weather data: ${e.message}")
                }
            }
        } else {
            android.util.Log.d("HomeFragment", "User not logged in, fetching location weather")
            // Not logged in, try location weather
            fetchLocationWeather()
        }
    }

    // Fallback method to load weather for a default city if location fails
    private fun loadDefaultWeather() {
        android.util.Log.d("HomeFragment", "Loading default weather for New York")
        scope.launch {
            try {
                // Use New York as a default city (location key: 349727)
                loadWeatherForCity("349727", "New York")
            } catch (e: Exception) {
                android.util.Log.e("HomeFragment", "Failed to load default weather: ${e.message}")
                showError("Unable to load weather data")
            }
        }
    }

    private fun fetchLocationWeather() {
        val helper = locationHelper ?: return
        if (!helper.hasLocationPermission()) {
            helper.requestPermission(requestPermissionLauncher)
            return
        }
        
        helper.getLastLocation(
            onSuccess = { lat, lon ->
                scope.launch {
                    try {
                        android.util.Log.d("HomeFragment", "Getting location for: $lat, $lon")
                        val result = ApiService.reverseGeocode(lat, lon)
                        result.onSuccess { geoResult ->
                            android.util.Log.d("HomeFragment", "Got location: ${geoResult.LocalizedName} (${geoResult.Key})")
                            loadWeatherForCity(geoResult.Key, geoResult.LocalizedName)
                        }.onFailure { error ->
                            android.util.Log.e("HomeFragment", "Geocoding failed: ${error.message}")
                            loadDefaultWeather()
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("HomeFragment", "Geocoding exception: ${e.message}")
                        loadDefaultWeather()
                    }
                }
            },
            onError = { error ->
                android.util.Log.e("HomeFragment", "Location error: $error")
                loadDefaultWeather()
            }
        )
    }

    private suspend fun loadWeatherForCity(locationKey: String, cityName: String) {
        val isOnline = NetworkUtil.isNetworkAvailable(requireActivity())
        android.util.Log.d("HomeFragment", "Loading weather for $cityName (key: $locationKey), online: $isOnline")
        
        if (isOnline) {
            try {
                android.util.Log.d("HomeFragment", "Calling weather API for location key: $locationKey")
                val currentWeatherResult = ApiService.getCurrentConditions(locationKey)
                currentWeatherResult.onSuccess { weatherList ->
                    android.util.Log.d("HomeFragment", "Weather API success, got ${weatherList.size} weather items")
                    if (weatherList.isNotEmpty()) {
                        val weather = weatherList[0]
                        android.util.Log.d("HomeFragment", "Weather data: ${weather.WeatherText}, ${weather.Temperature.Metric.Value}°C")
                        updateUI(weather, cityName)
                        // Cache the weather data for offline use
                        weatherCacheManager.cacheCurrentWeather(locationKey, weatherList)
                        // Award points for checking weather
                        awardWeatherCheckPoints()
                    } else {
                        android.util.Log.w("HomeFragment", "Weather API returned empty list")
                        showError("No weather data available")
                    }
                }.onFailure { error ->
                    // If API fails, try to load from cache
                    android.util.Log.e("HomeFragment", "Weather API failed: ${error.message}")
                    loadFromCache(locationKey, cityName)
                }
            } catch (e: Exception) {
                // If API fails, try to load from cache
                android.util.Log.e("HomeFragment", "Weather API exception: ${e.message}")
                loadFromCache(locationKey, cityName)
            }
        } else {
            // Offline mode - load from cache
            loadFromCache(locationKey, cityName)
        }
    }
    
    private suspend fun loadFromCache(locationKey: String, cityName: String) {
        try {
            android.util.Log.d("HomeFragment", "Loading weather from cache for $cityName")
            val cachedWeather = weatherCacheManager.getCachedCurrentWeather(locationKey)
            if (cachedWeather != null && cachedWeather.isNotEmpty()) {
                val weather = cachedWeather[0]
                android.util.Log.d("HomeFragment", "Found cached weather data")
                updateUI(weather, cityName, isOffline = true)
            } else {
                android.util.Log.w("HomeFragment", "No cached weather data found")
                showError("No weather data available. Please check your internet connection.")
            }
        } catch (e: Exception) {
            android.util.Log.e("HomeFragment", "Failed to load cached weather data: ${e.message}")
            showError("Failed to load weather data")
        }
    }

    private fun updateUI(weather: com.example.weatherappwithfragments.models.CurrentWeather, cityName: String, isOffline: Boolean = false) {
        binding.tvCurrentLocation.text = cityName
        val updateText = if (isOffline) {
            "Offline data - ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())}"
        } else {
            "Updated ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())}"
        }
        binding.tvLastUpdated.text = updateText
        
        // Temperature
        val temp = weather.Temperature.Metric.Value.toInt()
        binding.tvTemperature.text = "${temp}°C"
        
        // Weather description and icon
        binding.tvWeatherDescription.text = weather.WeatherText
        // TODO: Set appropriate weather icon based on weather.WeatherIcon
        
        // Feels like temperature
        val feelsLike = weather.RealFeelTemperature.Metric.Value.toInt()
        binding.tvFeelsLike.text = "Feels like ${feelsLike}°C"
        
        // Humidity
        binding.tvHumidity.text = "${weather.RelativeHumidity}%"
        
        // Wind speed
        val windSpeed = weather.Wind?.Speed?.Metric?.Value ?: 0.0
        binding.tvWindSpeed.text = "${windSpeed.toInt()} km/h"
        
        // UV Index
        val uvIndex = weather.UVIndex ?: 0
        binding.tvUVIndex.text = uvIndex.toString()
        
        // Generate and display weather tip
        val tip = WeatherTipsHelper.generateWeatherTip(weather)
        binding.tvWeatherTip.text = tip
        
        showLoading(false)
        binding.swipeRefresh.isRefreshing = false
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.tvError.visibility = View.GONE
    }

    private fun showError(message: String) {
        binding.progressBar.visibility = View.GONE
        binding.tvError.text = message
        binding.tvError.visibility = View.VISIBLE
        binding.swipeRefresh.isRefreshing = false
    }

    private fun awardWeatherCheckPoints() {
        val userId = sessionManager.getCurrentUserId()
        if (userId != null) {
            scope.launch {
                try {
                    gamificationRepository.addPoints(userId, 10) // Award 10 points for checking weather
                    
                    // Check for streak
                    val today = System.currentTimeMillis()
                    val yesterday = today - (24 * 60 * 60 * 1000)
                    
                    val gamificationData = gamificationRepository.getGamificationData(userId)
                    if (gamificationData != null) {
                        val lastCheckDate = gamificationData.lastCheckDate
                        val streakCount = gamificationData.streakCount
                        
                        val newStreakCount = if (lastCheckDate >= yesterday) {
                            streakCount + 1
                        } else {
                            1 // Reset streak
                        }
                        
                        gamificationRepository.updateStreak(userId, newStreakCount, today)
                    }
                } catch (e: Exception) {
                    // Silently ignore gamification errors
                }
            }
        }
    }
}


