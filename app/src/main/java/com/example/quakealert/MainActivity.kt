package com.example.quakealert

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.quakealert.navigation.AppNavigation
import com.example.quakealert.ui.theme.QuakeAlertTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            QuakeAlertTheme {
                AppNavigation()
            }
        }
    }
}