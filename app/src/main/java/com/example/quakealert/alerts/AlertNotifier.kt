package com.example.quakealert.alerts

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.quakealert.MainActivity
import com.example.quakealert.data.Earthquake

object AlertNotifier {

    private const val CHANNEL_ID = "quake_alerts"

    fun areNotificationsAllowed(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < 33) {
            return true
        }
        val result = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
        return result == PackageManager.PERMISSION_GRANTED
    }


    private fun makeChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Earthquake alerts",
            NotificationManager.IMPORTANCE_HIGH
        )
        channel.description = "Alerts for strong earthquakes near you"
        channel.enableVibration(true)
        channel.vibrationPattern = longArrayOf(0, 500, 200, 500)

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }


    fun sendQuakeAlert(context: Context, quake: Earthquake, distanceKm: Double): Boolean {
        if (!areNotificationsAllowed(context)) {
            return false
        }

        val title = "Earthquake " + "%.1f".format(quake.magnitude) + " near you"
        val text = "%.0f".format(distanceKm) + " km away. " + quake.place

        showNotification(context, quake.id.hashCode(), title, text)
        return true
    }


    fun sendTestAlert(context: Context): Boolean {
        if (!areNotificationsAllowed(context)) {
            return false
        }

        showNotification(context, 1, "Test alert", "This is a test. The alerts work on this phone.")
        return true
    }

    @SuppressLint("MissingPermission")
    private fun showNotification(context: Context, notificationId: Int, title: String, text: String) {
        makeChannel(context)

        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}