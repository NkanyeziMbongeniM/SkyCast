package com.example.weatherappwithfragments.database.repositories

import com.example.weatherappwithfragments.database.daos.UserDao
import com.example.weatherappwithfragments.database.entities.User
import kotlinx.coroutines.flow.Flow
class UserRepository(
    private val userDao: UserDao
) {
    suspend fun getUserByEmail(email: String): User? = userDao.getUserByEmail(email)
    
    suspend fun getUserById(userId: Int): User? = userDao.getUserById(userId)
    
    suspend fun insertUser(user: User): Long = userDao.insertUser(user)
    
    suspend fun updateUser(user: User) = userDao.updateUser(user)
    
    suspend fun updatePreferredUnits(userId: Int, units: String) = 
        userDao.updatePreferredUnits(userId, units)
    
    suspend fun updateDisplayName(userId: Int, displayName: String) = 
        userDao.updateDisplayName(userId, displayName)
    
    fun getUserFlow(userId: Int): Flow<User?> = userDao.getUserFlow(userId)
}
