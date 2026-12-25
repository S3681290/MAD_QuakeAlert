package com.example.quakealert.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.quakealert.screens.AlertsSettingsScreen
import com.example.quakealert.screens.MapScreen
import com.example.quakealert.screens.QuakeDetailScreen
import com.example.quakealert.screens.RecentQuakesScreen
import com.example.quakealert.screens.SafetyTipsScreen
import com.example.quakealert.screens.SplashScreen
import com.example.quakealert.viewmodel.QuakeViewModel

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    val quakeViewModel: QuakeViewModel = viewModel()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = currentRoute != null && currentRoute != Screen.Splash.route

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomBar(navController, currentRoute)
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {

            composable(Screen.Splash.route) {
                SplashScreen(onFinished = {
                    navController.navigate(Screen.RecentQuakes.route) {
                        // remove the splash screen, so the back button does not return to it
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                })
            }

            composable(Screen.RecentQuakes.route) {
                RecentQuakesScreen(
                    viewModel = quakeViewModel,
                    onQuakeClick = { id ->
                        navController.navigate(Screen.QuakeDetail.createRoute(id))
                    }
                )
            }

            composable(Screen.QuakeMap.route) {
                MapScreen(
                    viewModel = quakeViewModel,
                    onQuakeClick = { id ->
                        navController.navigate(Screen.QuakeDetail.createRoute(id))
                    }
                )
            }

            composable(
                route = Screen.QuakeDetail.route,
                arguments = listOf(navArgument("quakeId") { type = NavType.StringType })
            ) { entry ->
                val quakeId = entry.arguments?.getString("quakeId")
                if (quakeId != null) {
                    QuakeDetailScreen(
                        quakeId = quakeId,
                        viewModel = quakeViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            composable(Screen.AlertsSettings.route) {
                AlertsSettingsScreen(quakeViewModel)
            }

            composable(Screen.SafetyTips.route) {
                SafetyTipsScreen()
            }
        }
    }
}

@Composable
fun BottomBar(navController: NavController, currentRoute: String?) {

    NavigationBar {
        NavigationBarItem(
            selected = currentRoute == Screen.RecentQuakes.route,
            onClick = { goToScreen(navController, Screen.RecentQuakes.route) },
            icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Recent Quakes") },
            label = { Text("Quakes") }
        )

        NavigationBarItem(
            selected = currentRoute == Screen.QuakeMap.route,
            onClick = { goToScreen(navController, Screen.QuakeMap.route) },
            icon = { Icon(Icons.Default.Place, contentDescription = "Map") },
            label = { Text("Map") }
        )

        NavigationBarItem(
            selected = currentRoute == Screen.AlertsSettings.route,
            onClick = { goToScreen(navController, Screen.AlertsSettings.route) },
            icon = { Icon(Icons.Default.Settings, contentDescription = "Alerts and Settings") },
            label = { Text("Alerts") }
        )

        NavigationBarItem(
            selected = currentRoute == Screen.SafetyTips.route,
            onClick = { goToScreen(navController, Screen.SafetyTips.route) },
            icon = { Icon(Icons.Default.Info, contentDescription = "Safety Tips") },
            label = { Text("Safety") }
        )
    }
}

fun goToScreen(navController: NavController, route: String) {
    navController.navigate(route) {
        popUpTo(Screen.RecentQuakes.route)
        launchSingleTop = true
    }
}