package com.example.weatherappwithfragments.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.example.weatherappwithfragments.database.daos.*
import com.example.weatherappwithfragments.database.entities.*

@Database(
    entities = [
        User::class,
        SavedCity::class,
        SearchHistory::class,
        GamificationData::class,
        WeatherCache::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun savedCityDao(): SavedCityDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun gamificationDataDao(): GamificationDataDao
    abstract fun weatherCacheDao(): WeatherCacheDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "skycast_database"
                )
                    .fallbackToDestructiveMigration() // For development only
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

