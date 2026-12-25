package com.example.quakealert.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {

    LaunchedEffect(Unit) {
        delay(2000)
        onFinished()
    }

    val gradient = Brush.verticalGradient(
        listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
    )
    val textColor = MaterialTheme.colorScheme.onPrimary

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient),
        contentAlignment = Alignment.Center
    ) {

        Canvas(modifier = Modifier.size(320.dp)) {
            val middle = Offset(size.width / 2, size.height / 2)
            val radiusList = listOf(150.dp, 115.dp, 80.dp)
            for (radius in radiusList) {
                drawCircle(
                    color = textColor.copy(alpha = 0.25f),
                    radius = radius.toPx(),
                    center = middle,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "QuakeAlert logo",
                modifier = Modifier.size(64.dp),
                tint = textColor
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "QuakeAlert",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            Text(
                text = "Nearby Earthquake Tracker",
                fontSize = 16.sp,
                color = textColor
            )
        }
    }
}