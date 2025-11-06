package com.example.weatherappwithfragments.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherappwithfragments.api.ApiService
import com.example.weatherappwithfragments.database.AppDatabase
import com.example.weatherappwithfragments.database.entities.SavedCity
import com.example.weatherappwithfragments.database.entities.SearchHistory
import com.example.weatherappwithfragments.database.repositories.SavedCityRepository
import com.example.weatherappwithfragments.database.repositories.SearchHistoryRepository
import com.example.weatherappwithfragments.database.repositories.GamificationDataRepository
import com.example.weatherappwithfragments.databinding.FragmentSearchBinding
import com.example.weatherappwithfragments.models.LocationSearchResult
import com.example.weatherappwithfragments.models.Country
import com.example.weatherappwithfragments.models.AdministrativeArea
import com.example.weatherappwithfragments.utils.SessionManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private lateinit var savedCityRepository: SavedCityRepository
    private lateinit var searchHistoryRepository: SearchHistoryRepository
    private lateinit var gamificationRepository: GamificationDataRepository
    private lateinit var searchAdapter: CitySearchAdapter
    private var searchJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        
        // Initialize dependencies
        sessionManager = SessionManager(requireActivity())
        val database = AppDatabase.getDatabase(requireActivity())
        savedCityRepository = SavedCityRepository(database.savedCityDao())
        searchHistoryRepository = SearchHistoryRepository(database.searchHistoryDao())
        gamificationRepository = GamificationDataRepository(database.gamificationDataDao())
        
        setupRecyclerView()
        setupSearchView()
        loadRecentSearches()
        
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        searchJob?.cancel()
        _binding = null
    }

    private fun setupRecyclerView() {
        searchAdapter = CitySearchAdapter { city ->
            addCityToFavorites(city)
        }
        
        binding.rvSearchResults.apply {
            layoutManager = LinearLayoutManager(requireActivity())
            adapter = searchAdapter
        }
    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let { performSearch(it) }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                searchJob?.cancel()
                if (newText.isNullOrBlank()) {
                    loadRecentSearches()
                    return true
                }
                
                if (newText.length >= 3) {
                    searchJob = lifecycleScope.launch {
                        delay(500) // Debounce
                        performSearch(newText)
                    }
                }
                return true
            }
        })
    }

    private fun performSearch(query: String) {
        showLoading(true)
        lifecycleScope.launch {
            try {
                val result = ApiService.searchCities(query)
                result.onSuccess { cities ->
                    if (_binding != null) {
                        if (cities.isEmpty()) {
                            showEmptyState("No cities found")
                        } else {
                            searchAdapter.submitList(cities)
                            binding.tvSectionTitle.text = "Search Results"
                            showResults(true)
                        }
                    }
                }.onFailure { error ->
                    if (_binding != null) {
                        showEmptyState("Failed to search: ${error.message}")
                    }
                }
            } catch (e: Exception) {
                if (_binding != null) {
                    showEmptyState("Failed to search: ${e.message}")
                }
            } finally {
                showLoading(false)
            }
        }
    }

    private fun loadRecentSearches() {
        val userId = sessionManager.getCurrentUserId()
        if (userId != null) {
            lifecycleScope.launch {
                try {
                    searchHistoryRepository.getRecentSearches(userId, 10).collect { history ->
                        if (_binding != null) {
                            if (history.isEmpty()) {
                                showEmptyState("Start typing to search for cities")
                            } else {
                                // Convert search history to LocationSearchResult format
                                val recentCities = history.map { item ->
                                    LocationSearchResult(
                                        Key = item.locationKey,
                                        LocalizedName = item.cityName,
                                        Country = Country("", ""),
                                        AdministrativeArea = AdministrativeArea("")
                                    )
                                }
                                searchAdapter.submitList(recentCities)
                                binding.tvSectionTitle.text = "Recent Searches"
                                showResults(true)
                            }
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("SearchFragment", "Error loading recent searches: ${e.message}")
                    if (_binding != null) {
                        showEmptyState("Failed to load recent searches")
                    }
                }
            }
        } else {
            showEmptyState("Start typing to search for cities")
        }
    }

    private fun addCityToFavorites(city: LocationSearchResult) {
        val userId = sessionManager.getCurrentUserId()
        if (userId != null) {
            lifecycleScope.launch {
                try {
                    // Check if city already exists
                    val existing = savedCityRepository.getSavedCitiesByUser(userId).firstOrNull()
                        ?.find { it.locationKey == city.Key }
                    
                    if (existing != null) {
                        Toast.makeText(requireActivity(), "${city.LocalizedName} is already in your favorites", Toast.LENGTH_SHORT).show()
                        return@launch
                    }
                    
                    // Add to favorites
                    val newCity = SavedCity(
                        userId = userId,
                        cityName = city.LocalizedName,
                        locationKey = city.Key,
                        country = city.Country.ID,
                        isPrimary = false
                    )
                    savedCityRepository.insertCity(newCity)
                    
                    // Save to search history
                    val searchHistoryItem = SearchHistory(
                        userId = userId,
                        cityName = city.LocalizedName,
                        locationKey = city.Key
                    )
                    searchHistoryRepository.insertSearch(searchHistoryItem)
                    
                    // Award points for adding city
                    gamificationRepository.addPoints(userId, 5)
                    
                    Toast.makeText(requireActivity(), "${city.LocalizedName} added to favorites! (+5 points)", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(requireActivity(), "Failed to add city: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            Toast.makeText(requireActivity(), "Please log in to save cities", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showLoading(show: Boolean) {
        if (_binding != null) {
            binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
            if (show) {
                binding.rvSearchResults.visibility = View.GONE
                binding.layoutEmptyState.visibility = View.GONE
            }
        }
    }

    private fun showResults(show: Boolean) {
        if (_binding != null) {
            binding.rvSearchResults.visibility = if (show) View.VISIBLE else View.GONE
            binding.layoutEmptyState.visibility = View.GONE
            binding.progressBar.visibility = View.GONE
        }
    }

    private fun showEmptyState(message: String) {
        if (_binding != null) {
            binding.tvEmptyState.text = message
            binding.layoutEmptyState.visibility = View.VISIBLE
            binding.rvSearchResults.visibility = View.GONE
            binding.progressBar.visibility = View.GONE
        }
    }
}

class CitySearchAdapter(
    private val onCityClick: (LocationSearchResult) -> Unit
) : RecyclerView.Adapter<CitySearchAdapter.CityViewHolder>() {

    private var cities: List<LocationSearchResult> = emptyList()

    fun submitList(newCities: List<LocationSearchResult>) {
        cities = newCities
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CityViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return CityViewHolder(view)
    }

    override fun onBindViewHolder(holder: CityViewHolder, position: Int) {
        holder.bind(cities[position])
    }

    override fun getItemCount(): Int = cities.size

    inner class CityViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val titleText: android.widget.TextView = view.findViewById(android.R.id.text1)
        private val subtitleText: android.widget.TextView = view.findViewById(android.R.id.text2)

        fun bind(city: LocationSearchResult) {
            titleText.text = city.LocalizedName
            subtitleText.text = buildString {
                if (city.AdministrativeArea.LocalizedName.isNotEmpty()) {
                    append(city.AdministrativeArea.LocalizedName)
                    append(", ")
                }
                append(city.Country.LocalizedName.ifEmpty { city.Country.ID })
            }
            
            itemView.setOnClickListener {
                onCityClick(city)
            }
        }
    }
}

