package com.example.weatherappwithfragments.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val email: String,
    val passwordHash: String,
    val preferredUnits: String = "celsius", // "celsius" or "fahrenheit"
    val createdAt: Long = System.currentTimeMillis(),
    val displayName: String = ""
)
