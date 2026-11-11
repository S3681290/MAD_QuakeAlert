package com.example.quakealert.data

// This class holds the details of one earthquake
data class Earthquake(
    val place: String,
    val magnitude: Double,
    val depth: Double,
    val time: Long,
    val latitude: Double,
    val longitude: Double
)