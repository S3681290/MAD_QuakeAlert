package com.example.quakealert.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object RecentQuakes : Screen("recent_quakes")
    object MapDetail : Screen("map_detail")
    object AlertsSettings : Screen("alerts_settings")
}