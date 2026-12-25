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
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import com.example.quakealert.data.Earthquake
import com.example.quakealert.viewmodel.QuakeViewModel

@Composable
fun QuakeDetailScreen(quakeId: String, viewModel: QuakeViewModel, onBack: () -> Unit) {

    var quake by remember { mutableStateOf<Earthquake?>(null) }

    var finishedLoading by remember { mutableStateOf(false) }

    LaunchedEffect(quakeId) {
        quake = viewModel.findQuake(quakeId)
        finishedLoading = true
    }

    val shownQuake = quake

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        TextButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            Spacer(modifier = Modifier.width(6.dp))
            Text("Back")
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
            QuakeDetails(shownQuake, viewModel.distanceTo(shownQuake))
        }
    }
}

@Composable
fun QuakeDetails(quake: Earthquake, distanceKm: Double?) {

    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                QuakeBadge(magnitude = quake.magnitude, boxSize = 84.dp, textSize = 34)

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = getSizeLevel(quake.magnitude),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = getMagnitudeColor(quake.magnitude)
                    )
                    Text(
                        text = timeAgo(quake.time),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = quake.place,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            DetailRow("Depth", "%.1f".format(quake.depth) + " km")
            DetailRow("Time", formatTime(quake.time))
            DetailRow("Latitude", "%.3f".format(quake.latitude))
            DetailRow("Longitude", "%.3f".format(quake.longitude))

            // the distance is only shown when the location is known
            if (distanceKm != null) {
                DetailRow("Distance from you", "%.0f".format(distanceKm) + " km")
            }
        }
    }

    if (quake.magnitude >= 5.0) {
        Spacer(modifier = Modifier.height(12.dp))
        AppCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "This is a strong earthquake. Open the Safety tab to read what to do.",
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = value)
    }
}