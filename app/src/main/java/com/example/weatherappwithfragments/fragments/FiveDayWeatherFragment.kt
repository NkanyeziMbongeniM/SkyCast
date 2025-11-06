package com.example.weatherappwithfragments.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import com.example.weatherappwithfragments.databinding.FragmentFiveDayWeatherBinding
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.weatherappwithfragments.adapters.FiveDayAdapter
import com.example.weatherappwithfragments.utils.AutocompleteHelper
import com.example.weatherappwithfragments.models.FiveDayForecastResponse
import com.example.weatherappwithfragments.models.LocationSearchResult
import com.example.weatherappwithfragments.api.ApiService
import com.example.weatherappwithfragments.utils.SessionManager
import com.example.weatherappwithfragments.database.AppDatabase
import com.example.weatherappwithfragments.database.repositories.SavedCityRepository
import com.example.weatherappwithfragments.database.repositories.SearchHistoryRepository
import com.example.weatherappwithfragments.database.entities.SavedCity
import com.example.weatherappwithfragments.database.entities.SearchHistory
import android.view.inputmethod.EditorInfo
import android.util.Log
import android.widget.Toast
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collect

class FiveDayWeatherFragment : Fragment() {

    private var _binding: FragmentFiveDayWeatherBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: FiveDayAdapter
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
        _binding = FragmentFiveDayWeatherBinding.inflate(inflater, container, false)
        
        // Initialize dependencies
        sessionManager = SessionManager(requireActivity())
        
        setupRecycler()
        setupSearch()
        setupSwipeRefresh()
        
        // Initialize database and load data in background to avoid blocking UI
        scope.launch(Dispatchers.IO) {
            val database = AppDatabase.getDatabase(requireActivity())
            savedCityRepository = SavedCityRepository(database.savedCityDao())
            searchHistoryRepository = SearchHistoryRepository(database.searchHistoryDao())
            
            withContext(Dispatchers.Main) {
                loadRecentSearches()
                loadDefaultForecast()
            }
        }
        
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        scope.cancel()
        autocompleteHelper.cleanup()
        _binding = null
    }

    private fun setupRecycler() {
        adapter = FiveDayAdapter { dailyForecast ->
            // Navigate to daily weather detail only if we have a location key
            if (currentLocationKey.isNullOrEmpty()) {
                Toast.makeText(requireContext(), "Please search for a city first", Toast.LENGTH_SHORT).show()
                return@FiveDayAdapter
            }
            
            val detailFragment = DailyWeatherDetailFragment.newInstance(
                dailyForecast, 
                currentCityName ?: "Unknown City",
                currentLocationKey!!
            )
            parentFragmentManager.commit {
                replace(com.example.weatherappwithfragments.R.id.fragment_container, detailFragment)
                addToBackStack(null)
            }
        }
        binding.recyclerViewWeather.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewWeather.adapter = adapter
    }

    private fun setupSearch() {
        setupAutocomplete()
        binding.searchLayout.setOnClickListener { binding.editTextCity.requestFocus() }
        binding.btnSearch.setOnClickListener {
            val q = binding.editTextCity.text?.toString().orEmpty()
            Log.d("FiveDay", "Search button clicked with query: $q")
            if (q.isNotBlank()) fetchForecastForCity(q)
        }
        binding.editTextCity.setOnEditorActionListener { v, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                val q = v.text?.toString().orEmpty()
                Log.d("FiveDay", "IME action triggered with query: $q")
                if (q.isNotBlank()) fetchForecastForCity(q)
                true
            } else false
        }
    }
    
    private fun setupAutocomplete() {
        autocompleteHelper = AutocompleteHelper(binding.editTextCity) { city ->
            binding.editTextCity.setText(city.LocalizedName)
            fetchForecast(city.Key)
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            val query = binding.editTextCity.text?.toString().orEmpty()
            if (query.isNotBlank()) {
                fetchForecastForCity(query)
            } else {
                binding.swipeRefreshLayout.isRefreshing = false
            }
        }
    }

    private fun fetchForecastForCity(query: String) {
        Log.d("FiveDay", "Starting search for city: $query")
        Toast.makeText(requireContext(), "Searching for $query...", Toast.LENGTH_SHORT).show()
        
        scope.launch {
            try {
                val result = ApiService.searchCities(query)
                result.onSuccess { cities ->
                    val first = cities.firstOrNull()
                    if (first == null) {
                        Log.d("FiveDay", "No results found")
                        Toast.makeText(requireContext(), "No city found", Toast.LENGTH_SHORT).show()
                        binding.swipeRefreshLayout.isRefreshing = false
                    } else {
                        Log.d("FiveDay", "Found city: ${first.LocalizedName} with key: ${first.Key}")
                        currentLocationKey = first.Key
                        currentCityName = first.LocalizedName
                        fetchForecast(first.Key)
                        saveSearchHistory(first)
                    }
                }.onFailure { error ->
                    Log.e("FiveDay", "Search error: ${error.message}")
                    Toast.makeText(requireContext(), "Search failed: ${error.message}", Toast.LENGTH_SHORT).show()
                    binding.swipeRefreshLayout.isRefreshing = false
                }
            } catch (e: Exception) {
                Log.e("FiveDay", "Exception: ${e.message}")
                Toast.makeText(requireContext(), "Search failed: ${e.message}", Toast.LENGTH_SHORT).show()
                binding.swipeRefreshLayout.isRefreshing = false
            }
        }
    }

    private fun fetchForecast(locationKey: String) {
        Log.d("FiveDay", "Fetching forecast for location key: $locationKey")
        
        scope.launch {
            try {
                val result = ApiService.getFiveDayForecast(locationKey)
                result.onSuccess { forecastResponse ->
                    adapter.submitList(forecastResponse.DailyForecasts)
                    Toast.makeText(requireContext(), "Forecast loaded", Toast.LENGTH_SHORT).show()
                    binding.swipeRefreshLayout.isRefreshing = false
                }.onFailure { error ->
                    Log.e("FiveDay", "Forecast error: ${error.message}")
                    Toast.makeText(requireContext(), "Forecast failed: ${error.message}", Toast.LENGTH_SHORT).show()
                    binding.swipeRefreshLayout.isRefreshing = false
                }
            } catch (e: Exception) {
                Log.e("FiveDay", "Exception: ${e.message}")
                Toast.makeText(requireContext(), "Forecast failed: ${e.message}", Toast.LENGTH_SHORT).show()
                binding.swipeRefreshLayout.isRefreshing = false
            }
        }
    }
    
    private fun loadRecentSearches() {
        val userId = sessionManager.getCurrentUserId()
        if (userId != null) {
            scope.launch {
                try {
                    searchHistoryRepository.getRecentSearches(userId, 5).collect { searches ->
                        // TODO: Display recent searches as chips
                        // For now, we'll just log them
                        searches.forEach { search ->
                            Log.d("FiveDay", "Recent search: ${search.cityName}")
                        }
                    }
                } catch (e: Exception) {
                    Log.e("FiveDay", "Error loading recent searches: ${e.message}")
                }
            }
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
                Log.e("FiveDay", "Error saving search history: ${e.message}")
            }
        }
    }
    
    private fun loadDefaultForecast() {
        // Load a default city forecast (New York)
        scope.launch {
            try {
                val defaultCity = "New York"
                currentCityName = defaultCity
                currentLocationKey = "349727" // New York location key
                fetchForecast("349727")
            } catch (e: Exception) {
                Log.e("FiveDay", "Error loading default forecast: ${e.message}")
            }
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
                            country = "Unknown" // We don't have country info in LocationSearchResult
                        )
                        savedCityRepository.insertSavedCity(savedCity)
                        Toast.makeText(requireContext(), "Added to favorites", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Log.e("FiveDay", "Error toggling favorite: ${e.message}")
                    Toast.makeText(requireContext(), "Error updating favorites", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            Toast.makeText(requireContext(), "Please login to save favorites", Toast.LENGTH_SHORT).show()
        }
    }
}


