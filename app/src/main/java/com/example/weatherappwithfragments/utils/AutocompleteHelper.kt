package com.example.weatherappwithfragments.utils

import android.widget.AutoCompleteTextView
import android.widget.ArrayAdapter
import android.widget.Filter
import android.widget.Filterable
import com.example.weatherappwithfragments.models.LocationSearchResult
import kotlinx.coroutines.*
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView

class AutocompleteHelper(
    private val autoCompleteTextView: AutoCompleteTextView,
    private val onCitySelected: (LocationSearchResult) -> Unit
) {
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var currentJob: Job? = null
    private val adapter = CityAutocompleteAdapter(autoCompleteTextView.context)
    private var currentCities: List<LocationSearchResult> = emptyList()
    
    init {
        autoCompleteTextView.setAdapter(adapter)
        autoCompleteTextView.threshold = 3 // Show suggestions after 3 characters
        
        autoCompleteTextView.setOnItemClickListener { _, _, position, _ ->
            val selectedCity = currentCities.getOrNull(position)
            if (selectedCity != null) {
                android.util.Log.d("AutocompleteHelper", "City selected: ${selectedCity.LocalizedName}")
                onCitySelected(selectedCity)
            }
        }
        
        // Listen for text changes
        autoCompleteTextView.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                val query = s?.toString()?.trim() ?: ""
                android.util.Log.d("AutocompleteHelper", "Text changed to: '$query'")
                if (query.length >= 3) {
                    searchCities(query)
                } else {
                    clearResults()
                }
            }
        })
    }
    
    private fun searchCities(query: String) {
        android.util.Log.d("AutocompleteHelper", "Starting search for: '$query'")
        
        // Cancel previous search
        currentJob?.cancel()
        
        currentJob = scope.launch {
            try {
                // Add a small delay to debounce rapid typing
                delay(150) // Reduced delay for faster response
                
                android.util.Log.d("AutocompleteHelper", "Making API call for: '$query'")
                val result = com.example.weatherappwithfragments.api.ApiService.autocompleteCities(query)
                result.onSuccess { cities ->
                    // Only update if this job hasn't been cancelled
                    if (isActive) {
                        android.util.Log.d("AutocompleteHelper", "API returned ${cities.size} cities")
                        currentCities = cities.take(5) // Limit to 5 suggestions
                        
                        adapter.updateCities(currentCities)
                        
                        android.util.Log.d("AutocompleteHelper", "Updated suggestions: ${currentCities.map { "${it.LocalizedName}, ${it.AdministrativeArea.LocalizedName}" }}")
                        
                        // Force show dropdown on UI thread
                        autoCompleteTextView.post {
                            if (currentCities.isNotEmpty()) {
                                autoCompleteTextView.showDropDown()
                                android.util.Log.d("AutocompleteHelper", "Dropdown shown")
                            }
                        }
                    } else {
                        android.util.Log.d("AutocompleteHelper", "Job was cancelled, not updating UI")
                    }
                }.onFailure { error ->
                    if (isActive) {
                        android.util.Log.e("AutocompleteHelper", "Search failed: ${error.message}")
                        clearResults()
                    } else {
                        android.util.Log.d("AutocompleteHelper", "Job was cancelled, not handling error")
                    }
                }
            } catch (e: Exception) {
                if (isActive) {
                    android.util.Log.e("AutocompleteHelper", "Exception: ${e.message}")
                    clearResults()
                } else {
                    android.util.Log.d("AutocompleteHelper", "Job was cancelled, not handling exception")
                }
            }
        }
    }
    
    private fun clearResults() {
        currentCities = emptyList()
        adapter.updateCities(emptyList())
        autoCompleteTextView.dismissDropDown()
    }
    
    fun cleanup() {
        currentJob?.cancel()
        scope.cancel()
    }
}

class CityAutocompleteAdapter(context: Context) : ArrayAdapter<LocationSearchResult>(context, android.R.layout.simple_dropdown_item_1line), Filterable {
    private var cities: List<LocationSearchResult> = emptyList()
    private var filteredCities: List<LocationSearchResult> = emptyList()

    fun updateCities(newCities: List<LocationSearchResult>) {
        cities = newCities
        filteredCities = newCities
        notifyDataSetChanged()
    }

    override fun getCount(): Int = filteredCities.size

    override fun getItem(position: Int): LocationSearchResult? = filteredCities.getOrNull(position)

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(android.R.layout.simple_dropdown_item_1line, parent, false)
        val textView = view.findViewById<TextView>(android.R.id.text1)
        
        val city = filteredCities[position]
        val displayText = "${city.LocalizedName}, ${city.AdministrativeArea.LocalizedName}"
        textView.text = displayText
        
        return view
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val results = FilterResults()
                if (constraint.isNullOrEmpty()) {
                    results.values = cities
                    results.count = cities.size
                } else {
                    val filterPattern = constraint.toString().lowercase().trim()
                    val filtered = cities.filter { city ->
                        city.LocalizedName.lowercase().contains(filterPattern) ||
                        city.AdministrativeArea.LocalizedName.lowercase().contains(filterPattern)
                    }
                    results.values = filtered
                    results.count = filtered.size
                }
                return results
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                if (results != null) {
                    @Suppress("UNCHECKED_CAST")
                    filteredCities = results.values as List<LocationSearchResult>
                    notifyDataSetChanged()
                }
            }
        }
    }
}