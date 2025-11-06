package com.example.weatherappwithfragments.database.repositories

import com.example.weatherappwithfragments.database.daos.SavedCityDao
import com.example.weatherappwithfragments.database.entities.SavedCity
import kotlinx.coroutines.flow.Flow
class SavedCityRepository(
    private val savedCityDao: SavedCityDao
) {
    fun getSavedCitiesByUser(userId: Int): Flow<List<SavedCity>> = 
        savedCityDao.getSavedCitiesByUser(userId)
    
    suspend fun getSavedCity(userId: Int, locationKey: String): SavedCity? = 
        savedCityDao.getSavedCity(userId, locationKey)
    
    suspend fun insertSavedCity(savedCity: SavedCity): Long = 
        savedCityDao.insertSavedCity(savedCity)
    
    suspend fun deleteSavedCity(savedCity: SavedCity) = 
        savedCityDao.deleteSavedCity(savedCity)
    
    suspend fun deleteSavedCityByLocationKey(userId: Int, locationKey: String) = 
        savedCityDao.deleteSavedCityByLocationKey(userId, locationKey)
    
    suspend fun setPrimaryCity(userId: Int, locationKey: String) {
        savedCityDao.clearPrimaryCities(userId)
        savedCityDao.setPrimaryCity(userId, locationKey)
    }
    
    suspend fun getPrimaryCity(userId: Int): SavedCity? = 
        savedCityDao.getPrimaryCity(userId)
    
    suspend fun updateCity(city: SavedCity) = 
        savedCityDao.updateCity(city)
    
    suspend fun deleteCity(city: SavedCity) = 
        savedCityDao.deleteCity(city)
    
    suspend fun insertCity(city: SavedCity): Long = 
        savedCityDao.insertSavedCity(city)
}
