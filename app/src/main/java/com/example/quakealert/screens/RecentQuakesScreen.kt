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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.quakealert.data.Earthquake
import com.example.quakealert.viewmodel.QuakeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecentQuakesScreen(viewModel: QuakeViewModel, onQuakeClick: (String) -> Unit) {

    val error = viewModel.errorMessage
    val info = viewModel.infoMessage

    val shownList = viewModel.filteredList

    val lastUpdateText = if (viewModel.lastUpdateTime == 0L) {
        "Not updated yet"
    } else {
        "Updated " + timeAgo(viewModel.lastUpdateTime)
    }

    val strongest = shownList.maxOfOrNull { it.magnitude }
    val summary = if (strongest == null) {
        "No earthquakes to show"
    } else {
        shownList.size.toString() + " earthquakes, strongest " + "%.1f".format(strongest)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {

        ScreenHeader(title = "Recent Earthquakes", subtitle = summary)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = lastUpdateText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = { viewModel.refreshQuakes() }) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Refresh")
            }
        }


        FilterBar(viewModel)

        Spacer(modifier = Modifier.height(8.dp))


        if (info != null) {
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = info,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (viewModel.isLoading && viewModel.quakeList.isEmpty()) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (error != null && viewModel.quakeList.isEmpty()) {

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

            PullToRefreshBox(
                isRefreshing = viewModel.isLoading,
                onRefresh = { viewModel.refreshQuakes() },
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    if (shownList.isEmpty()) {
                        item {
                            Text(
                                text = if (viewModel.quakeList.isEmpty()) {
                                    "No earthquakes to show."
                                } else {
                                    "No earthquakes match the filters."
                                },
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                    items(shownList, key = { it.id }) { quake ->
                        QuakeItem(
                            quake = quake,
                            distanceKm = viewModel.distanceTo(quake),
                            onClick = { onQuakeClick(quake.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuakeItem(quake: Earthquake, distanceKm: Double?, onClick: () -> Unit) {

    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // the size badge, with a colour for the size
            QuakeBadge(magnitude = quake.magnitude)

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = quake.place,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Depth " + "%.1f".format(quake.depth) + " km  •  " + timeAgo(quake.time),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )


                if (distanceKm != null) {
                    Text(
                        text = "%.0f".format(distanceKm) + " km from you",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}