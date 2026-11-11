package com.example.quakealert.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.quakealert.screens.AlertsSettingsScreen
import com.example.quakealert.screens.MapDetailScreen
import com.example.quakealert.screens.RecentQuakesScreen
import com.example.quakealert.screens.SplashScreen
import com.example.quakealert.viewmodel.QuakeViewModel

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    // one ViewModel for the whole app
    val quakeViewModel: QuakeViewModel = viewModel()

    // this tells us which screen is open now
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            // do not show the bottom bar on the splash screen
            if (currentRoute != Screen.Splash.route) {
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
                        // remove the splash screen so back does not return to it
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                })
            }

            composable(Screen.RecentQuakes.route) {
                RecentQuakesScreen(quakeViewModel)
            }

            composable(Screen.MapDetail.route) {
                MapDetailScreen()
            }

            composable(Screen.AlertsSettings.route) {
                AlertsSettingsScreen()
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
            selected = currentRoute == Screen.MapDetail.route,
            onClick = { goToScreen(navController, Screen.MapDetail.route) },
            icon = { Icon(Icons.Default.Place, contentDescription = "Map") },
            label = { Text("Map") }
        )

        NavigationBarItem(
            selected = currentRoute == Screen.AlertsSettings.route,
            onClick = { goToScreen(navController, Screen.AlertsSettings.route) },
            icon = { Icon(Icons.Default.Settings, contentDescription = "Alerts and Settings") },
            label = { Text("Alerts") }
        )
    }
}

// this moves to a screen without making many copies of it
fun goToScreen(navController: NavController, route: String) {
    navController.navigate(route) {
        popUpTo(Screen.RecentQuakes.route)
        launchSingleTop = true
    }
}