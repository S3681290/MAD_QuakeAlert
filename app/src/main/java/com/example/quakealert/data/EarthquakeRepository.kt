package com.example.quakealert.data

class EarthquakeRepository(
    private val dao: EarthquakeDao,
    private val prefs: AppPreferences
) {

    // how many days the earthquakes stay on the phone
    private val daysToKeep = 7

    // gets the earthquakes that are saved on the phone
    suspend fun getSavedEarthquakes(): List<Earthquake> {
        return dao.getAllEarthquakes()
    }

    // gets one earthquake for the detail screen
    suspend fun getEarthquakeById(id: String): Earthquake? {
        return dao.getEarthquakeById(id)
    }

    fun getLastUpdateTime(): Long {
        return prefs.getLastUpdateTime()
    }

    // gets new data from the internet and saves it on the phone
    // if there is no internet, this function gives an error and the ViewModel catches it
    suspend fun refreshFromInternet() {
        val response = RetrofitClient.api.getEarthquakes()
        val features = response.features ?: emptyList()

        val cleanList = mutableListOf<Earthquake>()

        for (feature in features) {
            val id = feature.id
            val properties = feature.properties
            val coordinates = feature.geometry?.coordinates

            // skip this earthquake if something is missing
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

        // remove the old earthquakes so the phone does not keep data it does not need
        val oneDay = 24L * 60 * 60 * 1000
        val limitTime = System.currentTimeMillis() - (daysToKeep * oneDay)
        dao.deleteOlderThan(limitTime)

        // save the new earthquakes and the time of this update
        dao.insertAll(cleanList)
        prefs.saveLastUpdateTime(System.currentTimeMillis())
    }
}