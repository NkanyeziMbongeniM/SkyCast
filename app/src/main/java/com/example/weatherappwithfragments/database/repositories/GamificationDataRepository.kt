package com.example.weatherappwithfragments.database.repositories

import com.example.weatherappwithfragments.database.daos.GamificationDataDao
import com.example.weatherappwithfragments.database.entities.GamificationData
import kotlinx.coroutines.flow.Flow
class GamificationDataRepository(
    private val gamificationDataDao: GamificationDataDao
) {
    suspend fun getGamificationData(userId: Int): GamificationData? = 
        gamificationDataDao.getGamificationData(userId)
    
    fun getGamificationDataFlow(userId: Int): Flow<GamificationData?> = 
        gamificationDataDao.getGamificationDataFlow(userId)
    
    suspend fun insertGamificationData(data: GamificationData): Long = 
        gamificationDataDao.insertGamificationData(data)
    
    suspend fun updateGamificationData(data: GamificationData) = 
        gamificationDataDao.updateGamificationData(data)
    
    suspend fun addPoints(userId: Int, pointsToAdd: Int) = 
        gamificationDataDao.addPoints(userId, pointsToAdd)
    
    suspend fun updateStreak(userId: Int, streakCount: Int, lastCheckDate: Long) = 
        gamificationDataDao.updateStreak(userId, streakCount, lastCheckDate)
    
    suspend fun updateBadges(userId: Int, badgesJson: String) = 
        gamificationDataDao.updateBadges(userId, badgesJson)
}
