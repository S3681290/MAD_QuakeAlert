package com.example.quakealert.data

class EarthquakeRepository(
    private val dao: EarthquakeDao,
    private val prefs: AppPreferences
) {

    private val daysToKeep = 7

    suspend fun getSavedEarthquakes(): List<Earthquake> {
        return dao.getAllEarthquakes()
    }

    suspend fun getEarthquakeById(id: String): Earthquake? {
        return dao.getEarthquakeById(id)
    }

    fun getLastUpdateTime(): Long {
        return prefs.getLastUpdateTime()
    }

    suspend fun deleteAllData() {
        dao.deleteAll()
    }

    suspend fun refreshFromInternet() {
        val response = RetrofitClient.api.getEarthquakes()
        val features = response.features ?: emptyList()

        val cleanList = mutableListOf<Earthquake>()

        for (feature in features) {
            val id = feature.id
            val properties = feature.properties
            val coordinates = feature.geometry?.coordinates

            if (id == null || properties == null || coordinates == null || coordinates.size < 3) {
                continue
            }

            val magnitude = properties.mag
            val place = properties.place
            val time = properties.time

            if (magnitude == null || place == null || time == null) {
                continue
            }

            val earthquake = Earthquake(
                id = id,
                place = place,
                magnitude = magnitude,
                depth = coordinates[2],
                time = time,
                latitude = coordinates[1],
                longitude = coordinates[0]
            )
            cleanList.add(earthquake)
        }

        val oneDay = 24L * 60 * 60 * 1000
        val limitTime = System.currentTimeMillis() - (daysToKeep * oneDay)
        dao.deleteOlderThan(limitTime)

        dao.insertAll(cleanList)
        prefs.saveLastUpdateTime(System.currentTimeMillis())
    }
}