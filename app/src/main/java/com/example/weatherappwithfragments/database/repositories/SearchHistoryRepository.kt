package com.example.weatherappwithfragments.database.repositories

import com.example.weatherappwithfragments.database.daos.SearchHistoryDao
import com.example.weatherappwithfragments.database.entities.SearchHistory
import kotlinx.coroutines.flow.Flow
class SearchHistoryRepository(
    private val searchHistoryDao: SearchHistoryDao
) {
    fun getRecentSearches(userId: Int, limit: Int = 10): Flow<List<SearchHistory>> = 
        searchHistoryDao.getRecentSearches(userId, limit)
    
    suspend fun insertSearchHistory(searchHistory: SearchHistory): Long = 
        searchHistoryDao.insertSearchHistory(searchHistory)
    
    suspend fun clearSearchHistory(userId: Int) = 
        searchHistoryDao.clearSearchHistory(userId)
    
    suspend fun deleteSearchById(userId: Int, searchId: Int) = 
        searchHistoryDao.deleteSearchById(userId, searchId)
    
    suspend fun searchCities(userId: Int, query: String): List<SearchHistory> = 
        searchHistoryDao.searchCities(userId, query)
    
    suspend fun insertSearch(searchHistory: SearchHistory): Long = 
        searchHistoryDao.insertSearch(searchHistory)
}
