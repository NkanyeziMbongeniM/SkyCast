package com.example.weatherappwithfragments.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.weatherappwithfragments.databinding.FragmentOneDayWeatherBinding
import com.example.weatherappwithfragments.models.CurrentWeather
import com.example.weatherappwithfragments.models.LocationSearchResult
import com.example.weatherappwithfragments.api.ApiService
import com.example.weatherappwithfragments.utils.AutocompleteHelper
import com.example.weatherappwithfragments.utils.SessionManager
import com.example.weatherappwithfragments.database.AppDatabase
import com.example.weatherappwithfragments.database.repositories.SavedCityRepository
import com.example.weatherappwithfragments.database.repositories.SearchHistoryRepository
import com.example.weatherappwithfragments.database.entities.SavedCity
import com.example.weatherappwithfragments.database.entities.SearchHistory
import android.util.Log
import android.widget.Toast
import kotlinx.coroutines.*

class OneDayWeatherFragment : Fragment() {

    private var _binding: FragmentOneDayWeatherBinding? = null
    private val binding get() = _binding!!
    private var initialLocationKey: String? = null
    private var initialCityName: String? = null
    private lateinit var autocompleteHelper: AutocompleteHelper
    private lateinit var sessionManager: SessionManager
    private lateinit var savedCityRepository: SavedCityRepository
    private lateinit var searchHistoryRepository: SearchHistoryRepository
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    
    private var currentLocationKey: String? = null
    private var currentCityName: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOneDayWeatherBinding.inflate(inflater, container, false)
        
        // Initialize dependencies
        sessionManager = SessionManager(requireActivity())
        val database = AppDatabase.getDatabase(requireActivity())
        savedCityRepository = SavedCityRepository(database.savedCityDao())
        searchHistoryRepository = SearchHistoryRepository(database.searchHistoryDao())
        
        initialLocationKey = arguments?.getString(ARG_LOCATION_KEY)
        initialCityName = arguments?.getString(ARG_CITY_NAME)
        
        setupUi()
        
        // Load initial weather if location provided
        if (initialLocationKey != null && initialCityName != null) {
            currentLocationKey = initialLocationKey
            currentCityName = initialCityName
            loadCurrentWeather(initialLocationKey!!, initialCityName!!)
        }
        
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        scope.cancel()
        autocompleteHelper.cleanup()
        _binding = null
    }

    private fun setupUi() {
        setupAutocomplete()
        binding.btnSearch.setOnClickListener {
            val query = binding.editTextCity.text?.toString().orEmpty()
            if (query.isBlank()) return@setOnClickListener
            performSearch(query)
        }
        
        // Add share button functionality if it exists in the layout
        // Note: We'll need to add a share button to the layout first
    }
    
    private fun setupAutocomplete() {
        autocompleteHelper = AutocompleteHelper(binding.editTextCity) { city ->
            binding.editTextCity.setText(city.LocalizedName)
            currentLocationKey = city.Key
            currentCityName = city.LocalizedName
            loadCurrentWeather(city.Key, city.LocalizedName)
            scope.launch {
                saveSearchHistory(city)
            }
        }
    }

    private fun performSearch(query: String) {
        Log.d("OneDay", "Starting search for city: $query")
        setLoading(true)
        
        scope.launch {
            try {
                val result = ApiService.searchCities(query)
                result.onSuccess { cities ->
                    val first = cities.firstOrNull()
                    if (first == null) {
                        Log.d("OneDay", "No results found")
                        showError("No city found")
                    } else {
                        Log.d("OneDay", "Found city: ${first.LocalizedName} with key: ${first.Key}")
                        loadCurrentWeather(first.Key, first.LocalizedName)
                    }
                }.onFailure { error ->
                    Log.e("OneDay", "Search error: ${error.message}")
                    showError(error.message ?: "Search failed")
                }
            } catch (e: Exception) {
                Log.e("OneDay", "Exception: ${e.message}")
                showError("Search failed: ${e.message}")
            }
        }
    }

    private fun loadCurrentWeather(locationKey: String, cityName: String) {
        Log.d("OneDay", "Loading current weather for location key: $locationKey")
        
        scope.launch {
            try {
                val result = ApiService.getCurrentConditions(locationKey)
                result.onSuccess { weatherList ->
                    val current = weatherList.firstOrNull()
                    if (current == null) {
                        Log.d("OneDay", "No weather data in response")
                        showError("No weather data")
                    } else {
                        Log.d("OneDay", "Weather data loaded successfully")
                        showWeather(cityName, current)
                    }
                }.onFailure { error ->
                    Log.e("OneDay", "Weather error: ${error.message}")
                    showError(error.message ?: "Failed to load weather")
                }
            } catch (e: Exception) {
                Log.e("OneDay", "Exception: ${e.message}")
                showError("Failed to load weather: ${e.message}")
            }
        }
    }

    private fun showWeather(cityName: String, w: CurrentWeather) {
        binding.tvCityName.text = cityName
        binding.tvWeatherDescription.text = w.WeatherText
        binding.tvCurrentTemp.text = "${w.Temperature.Metric.Value.toInt()}°${w.Temperature.Metric.Unit}"
        binding.tvFeelsLike.text = "${w.RealFeelTemperature.Metric.Value.toInt()}°${w.RealFeelTemperature.Metric.Unit}"
        binding.tvHumidity.text = "${w.RelativeHumidity}%"
        binding.weatherCard.visibility = View.VISIBLE
        binding.tvError.visibility = View.GONE
        binding.progressBar.visibility = View.GONE
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        if (loading) binding.tvError.visibility = View.GONE
    }

    private fun showError(message: String) {
        binding.progressBar.visibility = View.GONE
        binding.weatherCard.visibility = View.GONE
        binding.tvError.text = message
        binding.tvError.visibility = View.VISIBLE
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val key = initialLocationKey
        val city = initialCityName
        if (!key.isNullOrBlank() && !city.isNullOrBlank()) {
            setLoading(true)
            loadCurrentWeather(key, city)
        }
    }
    
    private suspend fun saveSearchHistory(searchResult: LocationSearchResult) {
        val userId = sessionManager.getCurrentUserId()
        if (userId != null) {
            try {
                val searchHistory = SearchHistory(
                    userId = userId,
                    cityName = searchResult.LocalizedName,
                    locationKey = searchResult.Key
                )
                searchHistoryRepository.insertSearchHistory(searchHistory)
            } catch (e: Exception) {
                Log.e("OneDay", "Error saving search history: ${e.message}")
            }
        }
    }
    
    fun shareWeather() {
        val cityName = currentCityName
        val locationKey = currentLocationKey
        
        if (cityName != null && locationKey != null) {
            // Create a simple share message
            val shareMessage = "Check out the weather in $cityName using SkyCast! 🌤️"
            
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, shareMessage)
                type = "text/plain"
            }
            
            startActivity(Intent.createChooser(shareIntent, "Share Weather"))
        } else {
            Toast.makeText(requireContext(), "No weather data to share", Toast.LENGTH_SHORT).show()
        }
    }
    
    fun toggleFavorite() {
        val userId = sessionManager.getCurrentUserId()
        val locationKey = currentLocationKey
        val cityName = currentCityName
        
        if (userId != null && locationKey != null && cityName != null) {
            scope.launch {
                try {
                    val existingCity = savedCityRepository.getSavedCity(userId, locationKey)
                    if (existingCity != null) {
                        // Remove from favorites
                        savedCityRepository.deleteSavedCity(existingCity)
                        Toast.makeText(requireContext(), "Removed from favorites", Toast.LENGTH_SHORT).show()
                    } else {
                        // Add to favorites
                        val savedCity = SavedCity(
                            userId = userId,
                            cityName = cityName,
                            locationKey = locationKey,
                            country = "Unknown"
                        )
                        savedCityRepository.insertSavedCity(savedCity)
                        Toast.makeText(requireContext(), "Added to favorites", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Log.e("OneDay", "Error toggling favorite: ${e.message}")
                    Toast.makeText(requireContext(), "Error updating favorites", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            Toast.makeText(requireContext(), "Please login to save favorites", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        private const val ARG_LOCATION_KEY = "arg_location_key"
        private const val ARG_CITY_NAME = "arg_city_name"

        fun newInstance(locationKey: String, cityName: String): OneDayWeatherFragment {
            val f = OneDayWeatherFragment()
            f.arguments = Bundle().apply {
                putString(ARG_LOCATION_KEY, locationKey)
                putString(ARG_CITY_NAME, cityName)
            }
            return f
        }
    }
}


