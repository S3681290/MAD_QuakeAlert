package com.example.quakealert.data

class EarthquakeRepository {

    suspend fun getRecentEarthquakes(): List<Earthquake> {
        val response = RetrofitClient.api.getEarthquakes()
        val features = response.features ?: emptyList()

        val result = mutableListOf<Earthquake>()

        for (feature in features) {
            val properties = feature.properties
            val coordinates = feature.geometry?.coordinates

            // skip this earthquake if something is missing
            if (properties == null || coordinates == null || coordinates.size < 3) {
                continue
            }

            val magnitude = properties.mag
            val place = properties.place
            val time = properties.time

            if (magnitude == null || place == null || time == null) {
                continue
            }

            val earthquake = Earthquake(
                place = place,
                magnitude = magnitude,
                depth = coordinates[2],
                time = time,
                latitude = coordinates[1],
                longitude = coordinates[0]
            )
            result.add(earthquake)
        }

        return result
    }
}