package com.example.quakealert.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quakealert.data.Earthquake
import com.example.quakealert.data.EarthquakeRepository
import kotlinx.coroutines.launch

class QuakeViewModel : ViewModel() {

    private val repository = EarthquakeRepository()

    // the list of earthquakes shown on the screen
    var quakeList by mutableStateOf<List<Earthquake>>(emptyList())

    // true while the data is loading
    var isLoading by mutableStateOf(false)

    // null means there is no error
    var errorMessage by mutableStateOf<String?>(null)

    // this runs as soon as the ViewModel is made, so the data loads during the splash screen
    init {
        loadQuakes()
    }

    fun loadQuakes() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try {
                val data = repository.getRecentEarthquakes()
                // newest earthquake first
                quakeList = data.sortedByDescending { it.time }
            } catch (e: Exception) {
                // a short message for the user, with no technical details
                errorMessage = "Could not load earthquakes. Please check your internet and try again."
            }

            isLoading = false
        }
    }
}