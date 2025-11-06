package com.example.weatherappwithfragments.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "gamification_data",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [androidx.room.Index(value = ["userId"])]
)
data class GamificationData(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val points: Int = 0,
    val streakCount: Int = 0,
    val lastCheckDate: Long = System.currentTimeMillis(),
    val badgesEarned: String = "" // JSON string of badge IDs
)
