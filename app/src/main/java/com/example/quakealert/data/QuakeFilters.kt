package com.example.quakealert.data

enum class SizeFilter(val label: String, val minMagnitude: Double) {
    ALL("All sizes", -10.0),
    THREE("3.0 and above", 3.0),
    FOUR("4.0 and above", 4.0),
    FIVE("5.0 and above", 5.0)
}

enum class TimeFilter(val label: String, val hours: Int) {
    HOUR("Last hour", 1),
    DAY("Last day", 24),
    WEEK("Last week", 168)
}

enum class DistanceFilter(val label: String, val maxKm: Double) {
    ANY("Any distance", 100000.0),
    KM100("Within 100 km", 100.0),
    KM300("Within 300 km", 300.0),
    KM1000("Within 1000 km", 1000.0)
}

enum class AlertSize(val label: String, val value: Double) {
    TWO_HALF("2.5 and above", 2.5),
    FOUR("4.0 and above", 4.0),
    FIVE("5.0 and above", 5.0),
    SIX("6.0 and above", 6.0)
}

enum class AlertDistance(val label: String, val km: Double) {
    KM100("100 km", 100.0),
    KM300("300 km", 300.0),
    KM500("500 km", 500.0),
    KM1000("1000 km", 1000.0)
}