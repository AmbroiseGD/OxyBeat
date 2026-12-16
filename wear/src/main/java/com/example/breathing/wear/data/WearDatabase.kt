package com.example.breathing.wear.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [StandaloneSessionEntity::class], version = 1, exportSchema = false)
abstract class WearDatabase : RoomDatabase() {
    abstract fun sessionDao(): StandaloneSessionDao

    companion object {
        @Volatile
        private var INSTANCE: WearDatabase? = null

        fun getDatabase(context: Context): WearDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WearDatabase::class.java,
                    "wear_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
