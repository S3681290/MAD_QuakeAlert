package com.example.quakealert.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.quakealert.alerts.AlertNotifier
import com.example.quakealert.alerts.AlertScheduler
import com.example.quakealert.data.AlertDistance
import com.example.quakealert.data.AlertSize
import com.example.quakealert.data.isLocationAllowed
import com.example.quakealert.ui.theme.SmallQuakeColor
import com.example.quakealert.ui.theme.StrongQuakeColor
import com.example.quakealert.viewmodel.QuakeViewModel

@Composable
fun AlertsSettingsScreen(viewModel: QuakeViewModel) {

    val context = LocalContext.current

    var locationAllowed by remember { mutableStateOf(isLocationAllowed(context)) }
    var notificationsAllowed by remember { mutableStateOf(AlertNotifier.areNotificationsAllowed(context)) }

    var testMessage by remember { mutableStateOf("") }

    var showDeleteWindow by remember { mutableStateOf(false) }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        locationAllowed = granted
        if (granted) {
            viewModel.refreshLocation()
        }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsAllowed = granted
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {

        ScreenHeader(
            title = "Alerts and Settings",
            subtitle = "Choose how QuakeAlert warns you"
        )

        Spacer(modifier = Modifier.height(16.dp))

        AppCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                SectionTitle(Icons.Default.Place, "Location")
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "QuakeAlert uses your approximate location to find earthquakes near you. " +
                            "The location stays on this phone and is never sent to any server."
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (locationAllowed) {
                    if (viewModel.hasLocation) {
                        StatusLine(true, "Location is on")
                    } else {
                        StatusLine(false, "Allowed, but the location was not found yet")
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(onClick = { viewModel.refreshLocation() }) {
                            Text("Find my location again")
                        }
                    }
                } else {
                    StatusLine(false, "Location is off")
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = {
                        locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    }) {
                        Text("Allow approximate location")
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "The app still works if you say no. You just do not get distances and alerts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        AppCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                SectionTitle(Icons.Default.Notifications, "Notifications")
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "QuakeAlert needs notifications to warn you about a strong earthquake that is close. " +
                            "The alert shows only the place, the size and the distance."
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (notificationsAllowed) {
                    StatusLine(true, "Notifications are on")
                } else {
                    StatusLine(false, "Notifications are off")
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = {
                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }) {
                        Text("Allow notifications")
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "The app still works if you say no. You just do not get alerts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        AppCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                SectionTitle(Icons.Default.Settings, "Alert settings")
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Earthquake alerts")
                    Switch(
                        checked = viewModel.alertsOn,
                        onCheckedChange = { viewModel.changeAlertsOn(it) }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Smallest size",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (option in AlertSize.entries) {
                        FilterChip(
                            selected = viewModel.alertSize == option,
                            onClick = { viewModel.changeAlertSize(option) },
                            label = { Text(option.label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Distance",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (option in AlertDistance.entries) {
                        FilterChip(
                            selected = viewModel.alertDistance == option,
                            onClick = { viewModel.changeAlertDistance(option) },
                            label = { Text(option.label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "The app checks for new earthquakes about every 15 minutes, so the alerts are not instant.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        AppCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                SectionTitle(Icons.Default.Notifications, "Test the alerts")
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(onClick = {
                    if (AlertNotifier.areNotificationsAllowed(context)) {
                        AlertNotifier.sendTestAlert(context)
                        testMessage = "Test alert sent."
                    } else {
                        testMessage = "Please allow notifications first."
                    }
                }) {
                    Text("Send a test alert")
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(onClick = {
                    if (viewModel.alertsOn) {
                        AlertScheduler.checkNow(context)
                        testMessage = "Check started. An alert shows if a strong earthquake is close."
                    } else {
                        testMessage = "Please turn on earthquake alerts first."
                    }
                }) {
                    Text("Check for alerts now")
                }

                if (testMessage != "") {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = testMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        AppCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                SectionTitle(Icons.Default.Delete, "Your data")
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "QuakeAlert has no account and does not send your data anywhere. " +
                            "You can remove everything that the app saved on this phone."
                )
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { showDeleteWindow = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete all data")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        AppCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                SectionTitle(Icons.Default.Info, "About")
                Spacer(modifier = Modifier.height(8.dp))

                Text("QuakeAlert version 1.0")
                Text(
                    text = "Earthquake data from the United States Geological Survey. " +
                            "Map from OpenStreetMap contributors. " +
                            "QuakeAlert is not an official early warning system.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }

    if (showDeleteWindow) {
        AlertDialog(
            onDismissRequest = { showDeleteWindow = false },
            title = { Text("Delete all data") },
            text = {
                Text(
                    "This removes the saved earthquakes, your approximate location, " +
                            "your alert settings and your filters from this phone. " +
                            "It cannot be undone."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteAllData()
                    showDeleteWindow = false
                    testMessage = "All data was deleted."
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteWindow = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun StatusLine(isOn: Boolean, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(if (isOn) SmallQuakeColor else StrongQuakeColor)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, style = MaterialTheme.typography.bodyMedium)
    }
}