package com.example.weatherappwithfragments.database.daos

import androidx.room.*
import com.example.weatherappwithfragments.database.entities.SavedCity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedCityDao {
    @Query("SELECT * FROM saved_cities WHERE userId = :userId ORDER BY isPrimary DESC, cityName ASC")
    fun getSavedCitiesByUser(userId: Int): Flow<List<SavedCity>>

    @Query("SELECT * FROM saved_cities WHERE userId = :userId AND locationKey = :locationKey LIMIT 1")
    suspend fun getSavedCity(userId: Int, locationKey: String): SavedCity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedCity(savedCity: SavedCity): Long

    @Delete
    suspend fun deleteSavedCity(savedCity: SavedCity)

    @Query("DELETE FROM saved_cities WHERE userId = :userId AND locationKey = :locationKey")
    suspend fun deleteSavedCityByLocationKey(userId: Int, locationKey: String)

    @Query("UPDATE saved_cities SET isPrimary = 0 WHERE userId = :userId")
    suspend fun clearPrimaryCities(userId: Int)

    @Query("UPDATE saved_cities SET isPrimary = 1 WHERE userId = :userId AND locationKey = :locationKey")
    suspend fun setPrimaryCity(userId: Int, locationKey: String)

    @Query("SELECT * FROM saved_cities WHERE userId = :userId AND isPrimary = 1 LIMIT 1")
    suspend fun getPrimaryCity(userId: Int): SavedCity?

    @Update
    suspend fun updateCity(city: SavedCity)

    @Delete
    suspend fun deleteCity(city: SavedCity)
}
