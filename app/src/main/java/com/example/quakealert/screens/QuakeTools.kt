package com.example.quakealert.screens

import androidx.compose.ui.graphics.Color
import com.example.quakealert.ui.theme.MediumQuakeColor
import com.example.quakealert.ui.theme.SmallQuakeColor
import com.example.quakealert.ui.theme.StrongQuakeColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun getMagnitudeColor(magnitude: Double): Color {
    return if (magnitude >= 5.0) {
        StrongQuakeColor
    } else if (magnitude >= 3.0) {
        MediumQuakeColor
    } else {
        SmallQuakeColor
    }
}


fun getSizeLevel(magnitude: Double): String {
    return if (magnitude >= 5.0) {
        "Strong earthquake"
    } else if (magnitude >= 3.0) {
        "Medium earthquake"
    } else {
        "Small earthquake"
    }
}

fun formatTime(timeInMillis: Long): String {
    val format = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    return format.format(Date(timeInMillis))
}


fun timeAgo(timeInMillis: Long, now: Long = System.currentTimeMillis()): String {
    val minutes = (now - timeInMillis) / (60 * 1000)

    return if (minutes < 1) {
        "Just now"
    } else if (minutes < 60) {
        minutes.toString() + " min ago"
    } else if (minutes < 60 * 24) {
        (minutes / 60).toString() + " h ago"
    } else {
        (minutes / (60 * 24)).toString() + " days ago"
    }
}