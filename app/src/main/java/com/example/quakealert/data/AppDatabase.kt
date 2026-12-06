package com.example.quakealert.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Earthquake::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun earthquakeDao(): EarthquakeDao

    companion object {

        @Volatile
        private var instance: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            val oldCopy = instance
            if (oldCopy != null) {
                return oldCopy
            }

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