package com.example.quakealert.alerts

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.quakealert.data.AppDatabase
import com.example.quakealert.data.AppPreferences
import com.example.quakealert.data.EarthquakeRepository
import com.example.quakealert.data.distanceInKm

class QuakeCheckWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {

        val preferences = AppPreferences(applicationContext)

        if (!preferences.isAlertsOn()) {
            return Result.success()
        }

        val dao = AppDatabase.getDatabase(applicationContext).earthquakeDao()
        val repository = EarthquakeRepository(dao, preferences)

        try {
            repository.refreshFromInternet()
        } catch (e: Exception) {
            return Result.success()
        }

        if (!preferences.hasUserLocation()) {
            return Result.success()
        }

        val userLatitude = preferences.getUserLatitude()
        val userLongitude = preferences.getUserLongitude()
        val smallestSize = preferences.getAlertSize().value
        val biggestDistance = preferences.getAlertDistance().km

        val sixHours = 6L * 60 * 60 * 1000
        val limitTime = System.currentTimeMillis() - sixHours

        val quakes = repository.getSavedEarthquakes()

        for (quake in quakes) {

            if (quake.time < limitTime) {
                continue
            }
            if (quake.magnitude < smallestSize) {
                continue
            }
            if (preferences.hasAlerted(quake.id)) {
                continue
            }

            val distance = distanceInKm(userLatitude, userLongitude, quake.latitude, quake.longitude)
            if (distance > biggestDistance) {
                continue
            }

            val sent = AlertNotifier.sendQuakeAlert(applicationContext, quake, distance)
            if (sent) {
                preferences.saveAlerted(quake.id)
            }
        }

        return Result.success()
    }
}