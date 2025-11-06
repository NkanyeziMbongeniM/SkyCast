package com.example.weatherappwithfragments.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherappwithfragments.database.AppDatabase
import com.example.weatherappwithfragments.database.entities.SavedCity
import com.example.weatherappwithfragments.database.repositories.SavedCityRepository
import com.example.weatherappwithfragments.databinding.FragmentCityManagementBinding
import com.example.weatherappwithfragments.utils.SessionManager
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class CityManagementFragment : Fragment() {

    private var _binding: FragmentCityManagementBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private lateinit var savedCityRepository: SavedCityRepository
    private lateinit var cityAdapter: SavedCityAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCityManagementBinding.inflate(inflater, container, false)
        
        // Initialize dependencies
        sessionManager = SessionManager(requireActivity())
        val database = AppDatabase.getDatabase(requireActivity())
        savedCityRepository = SavedCityRepository(database.savedCityDao())
        
        setupRecyclerView()
        loadSavedCities()
        
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupRecyclerView() {
        cityAdapter = SavedCityAdapter(
            onSetPrimary = { city -> setPrimarCity(city) },
            onDelete = { city -> deleteCity(city) }
        )
        
        binding.rvSavedCities.apply {
            layoutManager = LinearLayoutManager(requireActivity())
            adapter = cityAdapter
        }
    }

    private fun loadSavedCities() {
        val userId = sessionManager.getCurrentUserId()
        if (userId != null) {
            lifecycleScope.launch {
                savedCityRepository.getSavedCitiesByUser(userId).collect { cities ->
                    if (cities.isEmpty()) {
                        binding.tvEmptyState.visibility = View.VISIBLE
                        binding.rvSavedCities.visibility = View.GONE
                    } else {
                        binding.tvEmptyState.visibility = View.GONE
                        binding.rvSavedCities.visibility = View.VISIBLE
                        cityAdapter.submitList(cities)
                    }
                }
            }
        }
    }

    private fun setPrimarCity(city: SavedCity) {
        val userId = sessionManager.getCurrentUserId()
        if (userId != null) {
            lifecycleScope.launch {
                try {
                    // First, unset all cities as primary
                    val cities = savedCityRepository.getSavedCitiesByUser(userId).firstOrNull() ?: emptyList()
                    cities.forEach { savedCity ->
                        if (savedCity.isPrimary) {
                            savedCityRepository.updateCity(savedCity.copy(isPrimary = false))
                        }
                    }
                    
                    // Set the selected city as primary
                    savedCityRepository.updateCity(city.copy(isPrimary = true))
                    Toast.makeText(requireActivity(), "${city.cityName} set as primary location", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(requireActivity(), "Failed to set primary city", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun deleteCity(city: SavedCity) {
        lifecycleScope.launch {
            try {
                savedCityRepository.deleteCity(city)
                Toast.makeText(requireActivity(), "${city.cityName} removed", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(requireActivity(), "Failed to remove city", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

class SavedCityAdapter(
    private val onSetPrimary: (SavedCity) -> Unit,
    private val onDelete: (SavedCity) -> Unit
) : RecyclerView.Adapter<SavedCityAdapter.CityViewHolder>() {

    private var cities: List<SavedCity> = emptyList()

    fun submitList(newCities: List<SavedCity>) {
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

        fun bind(city: SavedCity) {
            titleText.text = "${city.cityName}, ${city.country}"
            subtitleText.text = if (city.isPrimary) "Primary Location" else "Tap to set as primary"
            
            itemView.setOnClickListener {
                if (!city.isPrimary) {
                    onSetPrimary(city)
                }
            }
            
            itemView.setOnLongClickListener {
                onDelete(city)
                true
            }
        }
    }
}

