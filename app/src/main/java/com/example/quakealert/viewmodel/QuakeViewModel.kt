package com.example.quakealert.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quakealert.alerts.AlertScheduler
import com.example.quakealert.data.AlertDistance
import com.example.quakealert.data.AlertSize
import com.example.quakealert.data.AppDatabase
import com.example.quakealert.data.AppPreferences
import com.example.quakealert.data.DistanceFilter
import com.example.quakealert.data.Earthquake
import com.example.quakealert.data.EarthquakeRepository
import com.example.quakealert.data.SizeFilter
import com.example.quakealert.data.TimeFilter
import com.example.quakealert.data.distanceInKm
import com.example.quakealert.data.getApproximateLocation
import kotlinx.coroutines.launch

class QuakeViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application
    private val database = AppDatabase.getDatabase(application)
    private val preferences = AppPreferences(application)
    private val repository = EarthquakeRepository(database.earthquakeDao(), preferences)

    var quakeList by mutableStateOf<List<Earthquake>>(emptyList())

    var isLoading by mutableStateOf(false)

    var errorMessage by mutableStateOf<String?>(null)

    var infoMessage by mutableStateOf<String?>(null)

    var lastUpdateTime by mutableStateOf(0L)

    var selectedSize by mutableStateOf(SizeFilter.ALL)
    var selectedTime by mutableStateOf(TimeFilter.WEEK)
    var selectedDistance by mutableStateOf(DistanceFilter.ANY)

    var userLatitude by mutableStateOf<Double?>(null)
    var userLongitude by mutableStateOf<Double?>(null)

    val hasLocation: Boolean
        get() = userLatitude != null && userLongitude != null

    var alertsOn by mutableStateOf(preferences.isAlertsOn())
    var alertSize by mutableStateOf(preferences.getAlertSize())
    var alertDistance by mutableStateOf(preferences.getAlertDistance())

    val filteredList: List<Earthquake>
        get() {
            val oneHour = 60L * 60 * 1000
            val limitTime = System.currentTimeMillis() - (selectedTime.hours * oneHour)

            return quakeList.filter { quake ->
                val bigEnough = quake.magnitude >= selectedSize.minMagnitude
                val newEnough = quake.time >= limitTime

                var closeEnough = true
                if (hasLocation && selectedDistance != DistanceFilter.ANY) {
                    val distance = distanceTo(quake)
                    closeEnough = distance != null && distance <= selectedDistance.maxKm
                }

                bigEnough && newEnough && closeEnough
            }
        }

    private var lastRefreshTry = 0L
    private val waitTime = 10 * 1000L

    init {
        if (preferences.hasUserLocation()) {
            userLatitude = preferences.getUserLatitude()
            userLongitude = preferences.getUserLongitude()
        }

        refreshLocation()

        viewModelScope.launch {
            quakeList = repository.getSavedEarthquakes()
            lastUpdateTime = repository.getLastUpdateTime()

            // then try to get new data
            downloadNewData()
        }
    }

    fun refreshLocation() {
        viewModelScope.launch {
            val location = getApproximateLocation(app)
            if (location != null) {
                userLatitude = location.first
                userLongitude = location.second
                preferences.saveUserLocation(location.first, location.second)
            }
        }
    }

    fun distanceTo(quake: Earthquake): Double? {
        val lat = userLatitude
        val lon = userLongitude
        if (lat == null || lon == null) {
            return null
        }
        return distanceInKm(lat, lon, quake.latitude, quake.longitude)
    }

    fun changeSizeFilter(filter: SizeFilter) {
        selectedSize = filter
    }

    fun changeTimeFilter(filter: TimeFilter) {
        selectedTime = filter
    }

    fun changeDistanceFilter(filter: DistanceFilter) {
        selectedDistance = filter
    }

    fun changeAlertsOn(on: Boolean) {
        alertsOn = on
        preferences.setAlertsOn(on)

        if (on) {
            AlertScheduler.startChecks(app)
        } else {
            AlertScheduler.stopChecks(app)
        }
    }

    fun changeAlertSize(size: AlertSize) {
        alertSize = size
        preferences.saveAlertSize(size)
    }

    fun changeAlertDistance(distance: AlertDistance) {
        alertDistance = distance
        preferences.saveAlertDistance(distance)
    }

    fun deleteAllData() {
        viewModelScope.launch {
            AlertScheduler.stopChecks(app)

            repository.deleteAllData()
            preferences.clearAll()

            quakeList = emptyList()
            lastUpdateTime = 0L
            userLatitude = null
            userLongitude = null
            alertsOn = false
            alertSize = preferences.getAlertSize()
            alertDistance = preferences.getAlertDistance()
            selectedSize = SizeFilter.ALL
            selectedTime = TimeFilter.WEEK
            selectedDistance = DistanceFilter.ANY
            errorMessage = null
            infoMessage = "All saved data was deleted. Press Refresh to get new earthquakes."
        }
    }

    suspend fun findQuake(id: String): Earthquake? {
        return repository.getEarthquakeById(id)
    }

    fun refreshQuakes() {
        val now = System.currentTimeMillis()
        if (now - lastRefreshTry < waitTime) {
            infoMessage = "Please wait a few seconds before refreshing again."
            return
        }

        viewModelScope.launch {
            downloadNewData()
        }
    }

    private suspend fun downloadNewData() {
        lastRefreshTry = System.currentTimeMillis()
        isLoading = true
        errorMessage = null
        infoMessage = null

        try {
            repository.refreshFromInternet()
            quakeList = repository.getSavedEarthquakes()
            lastUpdateTime = repository.getLastUpdateTime()
        } catch (e: Exception) {
            if (quakeList.isEmpty()) {
                errorMessage = "Could not load earthquakes. Please check your internet and try again."
            } else {
                infoMessage = "Could not get new data. Showing the last saved earthquakes."
            }
        }

        isLoading = false
    }
}