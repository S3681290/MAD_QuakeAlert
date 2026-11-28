package com.example.quakealert.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface EarthquakeDao {

    // gets all saved earthquakes, newest first
    @Query("SELECT * FROM earthquakes ORDER BY time DESC")
    suspend fun getAllEarthquakes(): List<Earthquake>

    // saves a list of earthquakes
    // if the id is already there, the old row is replaced with the new one
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(earthquakes: List<Earthquake>)

    // removes the earthquakes that are older than the given time
    @Query("DELETE FROM earthquakes WHERE time < :limitTime")
    suspend fun deleteOlderThan(limitTime: Long)

    // finds one earthquake by its id, the answer is null if it is not found
    @Query("SELECT * FROM earthquakes WHERE id = :quakeId LIMIT 1")
    suspend fun getEarthquakeById(quakeId: String): Earthquake?
}