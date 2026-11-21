package com.example.quakealert.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// This class holds one earthquake and it is also one row in the database table
@Entity(tableName = "earthquakes")
data class Earthquake(
    @PrimaryKey val id: String,
    val place: String,
    val magnitude: Double,
    val depth: Double,
    val time: Long,
    val latitude: Double,
    val longitude: Double
)