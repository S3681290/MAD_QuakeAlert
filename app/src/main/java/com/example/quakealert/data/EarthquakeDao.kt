package com.example.quakealert.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface EarthquakeDao {


    @Query("SELECT * FROM earthquakes ORDER BY time DESC")
    suspend fun getAllEarthquakes(): List<Earthquake>


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(earthquakes: List<Earthquake>)

    @Query("DELETE FROM earthquakes WHERE time < :limitTime")
    suspend fun deleteOlderThan(limitTime: Long)

    @Query("SELECT * FROM earthquakes WHERE id = :quakeId LIMIT 1")
    suspend fun getEarthquakeById(quakeId: String): Earthquake?

    @Query("DELETE FROM earthquakes")
    suspend fun deleteAll()
}