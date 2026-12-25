package com.example.quakealert.data

import android.content.Context

class AppPreferences(context: Context) {

    private val prefs = context.getSharedPreferences("quakealert_prefs", Context.MODE_PRIVATE)


    fun saveLastUpdateTime(time: Long) {
        prefs.edit().putLong("last_update_time", time).apply()
    }

    fun getLastUpdateTime(): Long {
        return prefs.getLong("last_update_time", 0L)
    }


    fun saveUserLocation(latitude: Double, longitude: Double) {
        prefs.edit()
            .putFloat("user_latitude", latitude.toFloat())
            .putFloat("user_longitude", longitude.toFloat())
            .apply()
    }

    fun hasUserLocation(): Boolean {
        return prefs.contains("user_latitude") && prefs.contains("user_longitude")
    }

    fun getUserLatitude(): Double {
        return prefs.getFloat("user_latitude", 0f).toDouble()
    }

    fun getUserLongitude(): Double {
        return prefs.getFloat("user_longitude", 0f).toDouble()
    }



    fun setAlertsOn(on: Boolean) {
        prefs.edit().putBoolean("alerts_on", on).apply()
    }

    fun isAlertsOn(): Boolean {
        return prefs.getBoolean("alerts_on", false)
    }

    fun saveAlertSize(size: AlertSize) {
        prefs.edit().putString("alert_size", size.name).apply()
    }

    fun getAlertSize(): AlertSize {
        val name = prefs.getString("alert_size", AlertSize.FIVE.name)
        for (size in AlertSize.entries) {
            if (size.name == name) {
                return size
            }
        }
        return AlertSize.FIVE
    }

    fun saveAlertDistance(distance: AlertDistance) {
        prefs.edit().putString("alert_distance", distance.name).apply()
    }

    fun getAlertDistance(): AlertDistance {
        val name = prefs.getString("alert_distance", AlertDistance.KM300.name)
        for (distance in AlertDistance.entries) {
            if (distance.name == name) {
                return distance
            }
        }
        return AlertDistance.KM300
    }


    fun hasAlerted(id: String): Boolean {
        val ids = prefs.getStringSet("alerted_ids", emptySet()) ?: emptySet()
        return ids.contains(id)
    }

    fun saveAlerted(id: String) {
        val oldIds = prefs.getStringSet("alerted_ids", emptySet()) ?: emptySet()


        val newIds = HashSet(oldIds)


        if (newIds.size > 200) {
            newIds.clear()
        }

        newIds.add(id)
        prefs.edit().putStringSet("alerted_ids", newIds).apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }
}