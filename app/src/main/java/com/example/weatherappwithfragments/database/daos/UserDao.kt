package com.example.weatherappwithfragments.database.daos

import androidx.room.*
import com.example.weatherappwithfragments.database.entities.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Int): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Update
    suspend fun updateUser(user: User)

    @Query("UPDATE users SET preferredUnits = :units WHERE id = :userId")
    suspend fun updatePreferredUnits(userId: Int, units: String)

    @Query("UPDATE users SET displayName = :displayName WHERE id = :userId")
    suspend fun updateDisplayName(userId: Int, displayName: String)

    @Query("SELECT * FROM users WHERE id = :userId")
    fun getUserFlow(userId: Int): Flow<User?>
}
