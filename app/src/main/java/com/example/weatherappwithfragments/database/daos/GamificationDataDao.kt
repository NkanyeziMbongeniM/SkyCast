package com.example.weatherappwithfragments.database.daos

import androidx.room.*
import com.example.weatherappwithfragments.database.entities.GamificationData
import kotlinx.coroutines.flow.Flow

@Dao
interface GamificationDataDao {
    @Query("SELECT * FROM gamification_data WHERE userId = :userId LIMIT 1")
    suspend fun getGamificationData(userId: Int): GamificationData?

    @Query("SELECT * FROM gamification_data WHERE userId = :userId LIMIT 1")
    fun getGamificationDataFlow(userId: Int): Flow<GamificationData?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGamificationData(data: GamificationData): Long

    @Update
    suspend fun updateGamificationData(data: GamificationData)

    @Query("UPDATE gamification_data SET points = points + :pointsToAdd WHERE userId = :userId")
    suspend fun addPoints(userId: Int, pointsToAdd: Int)

    @Query("UPDATE gamification_data SET streakCount = :streakCount, lastCheckDate = :lastCheckDate WHERE userId = :userId")
    suspend fun updateStreak(userId: Int, streakCount: Int, lastCheckDate: Long)

    @Query("UPDATE gamification_data SET badgesEarned = :badgesJson WHERE userId = :userId")
    suspend fun updateBadges(userId: Int, badgesJson: String)
}
