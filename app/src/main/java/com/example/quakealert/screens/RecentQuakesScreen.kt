package com.example.quakealert.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quakealert.data.Earthquake
import com.example.quakealert.viewmodel.QuakeViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecentQuakesScreen(viewModel: QuakeViewModel, onQuakeClick: (String) -> Unit) {

    // I copy these into normal variables so I can check them easily
    val error = viewModel.errorMessage
    val info = viewModel.infoMessage

    // the earthquakes after the size and time filters are used
    val shownList = viewModel.filteredList

    // the text for the time of the last update
    val lastUpdateText = if (viewModel.lastUpdateTime == 0L) {
        "Not updated yet"
    } else {
        "Last updated " + formatTime(viewModel.lastUpdateTime)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // the title and the refresh button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent Earthquakes",
                style = MaterialTheme.typography.headlineSmall
            )
            Button(onClick = { viewModel.refreshQuakes() }) {
                Text("Refresh")
            }
        }

        Text(
            text = lastUpdateText,
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        // the size and time filters
        FilterBar(viewModel)

        Spacer(modifier = Modifier.height(8.dp))

        // a small message box, for example when there is no internet
        if (info != null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = info,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (viewModel.isLoading && viewModel.quakeList.isEmpty()) {
            // nothing is saved yet, so show a loading circle in the middle
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (error != null && viewModel.quakeList.isEmpty()) {
            // show the error message and a try again button
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { viewModel.refreshQuakes() }) {
                        Text("Try again")
                    }
                }
            }
        } else {
            // show the list, the user can pull it down to refresh
            PullToRefreshBox(
                isRefreshing = viewModel.isLoading,
                onRefresh = { viewModel.refreshQuakes() },
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    if (shownList.isEmpty()) {
                        item {
                            if (viewModel.quakeList.isEmpty()) {
                                Text("No earthquakes to show.")
                            } else {
                                Text("No earthquakes match the filters.")
                            }
                        }
                    }
                    items(shownList, key = { it.id }) { quake ->
                        QuakeItem(
                            quake = quake,
                            onClick = { onQuakeClick(quake.id) }
                        )
                    }
                }
            }
        }
    }
}

// This shows one earthquake as a card, the user can tap it
@Composable
fun QuakeItem(quake: Earthquake, onClick: () -> Unit) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // the magnitude number, with a colour for the size
            Text(
                text = "%.1f".format(quake.magnitude),
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = getMagnitudeColor(quake.magnitude)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = quake.place,
                    fontWeight = FontWeight.SemiBold
                )
                Text(text = "Depth: " + "%.1f".format(quake.depth) + " km")
                Text(text = formatTime(quake.time))
            }
        }
    }
}

// small earthquakes are green, medium are orange and strong are red
fun getMagnitudeColor(magnitude: Double): Color {
    return if (magnitude >= 5.0) {
        Color(0xFFD32F2F)
    } else if (magnitude >= 3.0) {
        Color(0xFFF57C00)
    } else {
        Color(0xFF388E3C)
    }
}

// changes the time number into a date that people can read
fun formatTime(timeInMillis: Long): String {
    val format = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    return format.format(Date(timeInMillis))
}