package com.example.quakealert.data

// The whole answer from the website
data class EarthquakeResponse(
    val features: List<Feature>?
)

// One earthquake in the answer
data class Feature(
    val id: String?,
    val properties: Properties?,
    val geometry: Geometry?
)

// The main details of the earthquake
data class Properties(
    val mag: Double?,
    val place: String?,
    val time: Long?
)

// The position of the earthquake
// The list has longitude, latitude and depth in this order
data class Geometry(
    val coordinates: List<Double>?
)