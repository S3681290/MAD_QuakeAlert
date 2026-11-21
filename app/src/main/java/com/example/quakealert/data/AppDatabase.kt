package com.example.quakealert.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Earthquake::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun earthquakeDao(): EarthquakeDao

    companion object {

        // this keeps the one copy of the database
        @Volatile
        private var instance: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            val oldCopy = instance
            if (oldCopy != null) {
                return oldCopy
            }

            // synchronized makes sure two parts of the app do not build it at the same time
            return synchronized(this) {
                val checkAgain = instance
                if (checkAgain != null) {
                    checkAgain
                } else {
                    val newCopy = Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "quakealert_database"
                    ).build()
                    instance = newCopy
                    newCopy
                }
            }
        }
    }
}