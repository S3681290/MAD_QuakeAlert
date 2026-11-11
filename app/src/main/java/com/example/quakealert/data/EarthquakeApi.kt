package com.example.quakealert.data

import retrofit2.http.GET

interface EarthquakeApi {

    // This gets all the earthquakes from the last day
    @GET("earthquakes/feed/v1.0/summary/all_day.geojson")
    suspend fun getEarthquakes(): EarthquakeResponse
}