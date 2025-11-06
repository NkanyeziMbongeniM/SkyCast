package com.example.weatherappwithfragments.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Filter
import android.widget.Filterable
import android.widget.TextView
import com.example.weatherappwithfragments.R
import com.example.weatherappwithfragments.models.LocationSearchResult
import kotlinx.coroutines.*
import java.util.*

class CityAutocompleteAdapter(
    private val context: Context,
    private val onCitySelected: (LocationSearchResult) -> Unit
) : BaseAdapter(), Filterable {

    private var cities: List<LocationSearchResult> = emptyList()
    private var filteredCities: List<LocationSearchResult> = emptyList()
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var currentQuery = ""

    override fun getCount(): Int = filteredCities.size

    override fun getItem(position: Int): LocationSearchResult = filteredCities[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(android.R.layout.simple_dropdown_item_1line, parent, false)
        
        val textView = view.findViewById<TextView>(android.R.id.text1)
        val city = getItem(position)
        textView.text = city.LocalizedName
        
        return view
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val results = FilterResults()
                
                if (constraint.isNullOrBlank()) {
                    results.values = emptyList<LocationSearchResult>()
                    results.count = 0
                    return results
                }
                
                val query = constraint.toString().trim()
                if (query.length < 2) {
                    results.values = emptyList<LocationSearchResult>()
                    results.count = 0
                    return results
                }
                
                // Store current query and start search
                currentQuery = query
                searchCities(query)
                
                // Return empty results initially
                results.values = emptyList<LocationSearchResult>()
                results.count = 0
                return results
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                // Results will be updated by searchCities()
            }
        }
    }
    
    private fun searchCities(query: String) {
        scope.launch {
            try {
                val searchResult = com.example.weatherappwithfragments.api.ApiService.searchCities(query)
                searchResult.onSuccess { cityList ->
                    // Only update if this is still the current query
                    if (query == currentQuery) {
                        cities = cityList
                        filteredCities = cityList.take(5) // Limit to 5 suggestions
                        notifyDataSetChanged()
                    }
                }.onFailure { error ->
                    android.util.Log.e("CityAutocomplete", "Search failed: ${error.message}")
                }
            } catch (e: Exception) {
                android.util.Log.e("CityAutocomplete", "Exception: ${e.message}")
            }
        }
    }
    
    fun onItemClick(position: Int) {
        if (position < filteredCities.size) {
            onCitySelected(filteredCities[position])
        }
    }
    
    fun cleanup() {
        scope.cancel()
    }
}
