package com.example.quakealert.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object RecentQuakes : Screen("recent_quakes")
    object QuakeMap : Screen("quake_map")
    object AlertsSettings : Screen("alerts_settings")
    object SafetyTips : Screen("safety_tips")

    object QuakeDetail : Screen("quake_detail/{quakeId}") {
        fun createRoute(quakeId: String): String {
            return "quake_detail/" + quakeId
        }
    }
}