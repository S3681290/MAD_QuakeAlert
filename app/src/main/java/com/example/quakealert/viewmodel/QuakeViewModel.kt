package com.example.quakealert.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quakealert.data.AppDatabase
import com.example.quakealert.data.AppPreferences
import com.example.quakealert.data.Earthquake
import com.example.quakealert.data.EarthquakeRepository
import kotlinx.coroutines.launch

class QuakeViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val preferences = AppPreferences(application)
    private val repository = EarthquakeRepository(database.earthquakeDao(), preferences)

    // the list of earthquakes shown on the screen
    var quakeList by mutableStateOf<List<Earthquake>>(emptyList())

    // true while new data is coming from the internet
    var isLoading by mutableStateOf(false)

    // a big error, only used when there is nothing to show at all
    var errorMessage by mutableStateOf<String?>(null)

    // a small message, for example when the saved data is shown without internet
    var infoMessage by mutableStateOf<String?>(null)

    // the time of the last update, 0 means never
    var lastUpdateTime by mutableStateOf(0L)

    // these two are used to stop too many refreshes
    private var lastRefreshTry = 0L
    private val waitTime = 10 * 1000L

    init {
        viewModelScope.launch {
            // first show what is saved on the phone, so the app opens fast
            quakeList = repository.getSavedEarthquakes()
            lastUpdateTime = repository.getLastUpdateTime()

            // then try to get new data
            downloadNewData()
        }
    }

    // this is called by the Refresh button and by the pull down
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
            // short messages for the user, with no technical details
            if (quakeList.isEmpty()) {
                errorMessage = "Could not load earthquakes. Please check your internet and try again."
            } else {
                infoMessage = "Could not get new data. Showing the last saved earthquakes."
            }
        }

        isLoading = false
    }
}