package com.example.quakealert.data

// the choices for the size filter
// ALL uses a very small number, so every earthquake is shown
enum class SizeFilter(val label: String, val minMagnitude: Double) {
    ALL("All sizes", -10.0),
    THREE("3.0 and above", 3.0),
    FOUR("4.0 and above", 4.0),
    FIVE("5.0 and above", 5.0)
}

// the choices for the time filter, hours is how far back the app looks
enum class TimeFilter(val label: String, val hours: Int) {
    HOUR("Last hour", 1),
    DAY("Last day", 24),
    WEEK("Last week", 168)
}