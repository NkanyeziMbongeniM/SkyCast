package com.example.weatherappwithfragments.database.daos

import androidx.room.*
import com.example.weatherappwithfragments.database.entities.SearchHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface SearchHistoryDao {
    @Query("SELECT * FROM search_history WHERE userId = :userId ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentSearches(userId: Int, limit: Int = 10): Flow<List<SearchHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearchHistory(searchHistory: SearchHistory): Long

    @Query("DELETE FROM search_history WHERE userId = :userId")
    suspend fun clearSearchHistory(userId: Int)

    @Query("DELETE FROM search_history WHERE userId = :userId AND id = :searchId")
    suspend fun deleteSearchById(userId: Int, searchId: Int)

    @Query("SELECT * FROM search_history WHERE userId = :userId AND cityName LIKE :query ORDER BY timestamp DESC LIMIT 5")
    suspend fun searchCities(userId: Int, query: String): List<SearchHistory>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearch(searchHistory: SearchHistory): Long
}
