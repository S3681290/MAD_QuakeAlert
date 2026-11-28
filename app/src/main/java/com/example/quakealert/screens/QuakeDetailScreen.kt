package com.example.quakealert.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quakealert.data.Earthquake
import com.example.quakealert.viewmodel.QuakeViewModel

@Composable
fun QuakeDetailScreen(quakeId: String, viewModel: QuakeViewModel, onBack: () -> Unit) {

    // the earthquake that is read from the database
    var quake by remember { mutableStateOf<Earthquake?>(null) }

    // false while the database is still being read
    var finishedLoading by remember { mutableStateOf(false) }

    LaunchedEffect(quakeId) {
        quake = viewModel.findQuake(quakeId)
        finishedLoading = true
    }

    // I copy it into a normal variable so I can check it for null
    val shownQuake = quake

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        TextButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            Text("  Back")
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (!finishedLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (shownQuake == null) {
            // the earthquake is not in the database
            Text("This earthquake could not be found.")
        } else {
            QuakeDetails(shownQuake)
        }
    }
}

@Composable
fun QuakeDetails(quake: Earthquake) {

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {

            // the big size number with its colour
            Text(
                text = "%.1f".format(quake.magnitude),
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = getMagnitudeColor(quake.magnitude)
            )
            Text(
                text = getSizeLevel(quake.magnitude),
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = quake.place,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(16.dp))

            DetailRow("Depth", "%.1f".format(quake.depth) + " km")
            DetailRow("Time", formatTime(quake.time))
            DetailRow("Latitude", "%.3f".format(quake.latitude))
            DetailRow("Longitude", "%.3f".format(quake.longitude))
        }
    }
}

// one line with a name on the left and a value on the right
@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontWeight = FontWeight.SemiBold)
        Text(text = value)
    }
}

// a short word for the size of the earthquake
fun getSizeLevel(magnitude: Double): String {
    return if (magnitude >= 5.0) {
        "Strong earthquake"
    } else if (magnitude >= 3.0) {
        "Medium earthquake"
    } else {
        "Small earthquake"
    }
}