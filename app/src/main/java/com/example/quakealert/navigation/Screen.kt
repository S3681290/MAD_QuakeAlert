package com.example.quakealert.navigation

sealed class Screen(val route: String) {
    object RecentQuakes : Screen("recent_quakes")
    object QuakeMap : Screen("quake_map")
    object AlertsSettings : Screen("alerts_settings")

    // the detail screen needs the id of the earthquake
    object QuakeDetail : Screen("quake_detail/{quakeId}") {
        fun createRoute(quakeId: String): String {
            return "quake_detail/" + quakeId
        }
    }
}