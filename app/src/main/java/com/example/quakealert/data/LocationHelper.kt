package com.example.quakealert.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.tasks.Tasks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun isLocationAllowed(context: Context): Boolean {
    val result = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
    return result == PackageManager.PERMISSION_GRANTED
}

@SuppressLint("MissingPermission")
suspend fun getApproximateLocation(context: Context): Pair<Double, Double>? {

    if (!isLocationAllowed(context)) {
        return null
    }

    return withContext(Dispatchers.IO) {
        try {
            val client = LocationServices.getFusedLocationProviderClient(context)
            val cancelSource = CancellationTokenSource()

            var location = Tasks.await(
                client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cancelSource.token)
            )

            if (location == null) {
                location = Tasks.await(client.lastLocation)
            }

            if (location == null) {
                null
            } else {
                Pair(roundToOneDecimal(location.latitude), roundToOneDecimal(location.longitude))
            }
        } catch (e: Exception) {
            null
        }
    }
}

fun roundToOneDecimal(number: Double): Double {
    return Math.round(number * 10.0) / 10.0
}

fun distanceInKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val results = FloatArray(1)
    Location.distanceBetween(lat1, lon1, lat2, lon2, results)
    return results[0] / 1000.0
}