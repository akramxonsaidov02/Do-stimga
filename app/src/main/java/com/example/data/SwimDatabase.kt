package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SwimSession::class, SwimLap::class],
    version = 1,
    exportSchema = false
)
abstract class SwimDatabase : RoomDatabase() {
    abstract fun swimDao(): SwimDao

    companion object {
        @Volatile
        private var INSTANCE: SwimDatabase? = null

        fun getInstance(context: Context): SwimDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SwimDatabase::class.java,
                    "swim_timer_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
