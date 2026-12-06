package com.example.quakealert.data

data class EarthquakeResponse(
    val features: List<Feature>?
)

data class Feature(
    val id: String?,
    val properties: Properties?,
    val geometry: Geometry?
)

data class Properties(
    val mag: Double?,
    val place: String?,
    val time: Long?
)

data class Geometry(
    val coordinates: List<Double>?
)