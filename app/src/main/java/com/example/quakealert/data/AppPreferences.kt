package com.example.quakealert.data

import android.content.Context

class AppPreferences(context: Context) {

    // MODE_PRIVATE means only this app can read the file
    private val prefs = context.getSharedPreferences("quakealert_prefs", Context.MODE_PRIVATE)

    fun saveLastUpdateTime(time: Long) {
        prefs.edit().putLong("last_update_time", time).apply()
    }

    // 0 means the app was never updated
    fun getLastUpdateTime(): Long {
        return prefs.getLong("last_update_time", 0L)
    }
}