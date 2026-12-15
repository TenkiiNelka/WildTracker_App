package com.example.wildlifetracker
//Initializes the Room database and connects entities with DAO

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// CHANGED: version = 3
@Database(entities = [ObservationEntity::class], version = 3, exportSchema = false)
abstract class WildlifeDatabase : RoomDatabase() {
    abstract fun observationDao(): ObservationDao

    companion object {
        @Volatile
        private var INSTANCE: WildlifeDatabase? = null

        fun getDatabase(context: Context): WildlifeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WildlifeDatabase::class.java,
                    "wildlife_database"
                )
                    .fallbackToDestructiveMigration() // This safely resets the DB for the new fields
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}