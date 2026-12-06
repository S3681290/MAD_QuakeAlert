package com.example.quakealert

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.quakealert.navigation.AppNavigation
import com.example.quakealert.ui.theme.QuakeAlertTheme
import org.osmdroid.config.Configuration
import java.io.File

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()


        val mapConfig = Configuration.getInstance()
        mapConfig.userAgentValue = packageName
        mapConfig.osmdroidBasePath = File(cacheDir, "osmdroid")
        mapConfig.osmdroidTileCache = File(cacheDir, "osmdroid/tiles")

        setContent {
            QuakeAlertTheme {
                AppNavigation()
            }
        }
    }
}