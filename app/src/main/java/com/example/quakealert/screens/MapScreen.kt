package com.example.quakealert.screens

import android.content.Context
import android.graphics.Color as AndroidColor
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.quakealert.data.Earthquake
import com.example.quakealert.viewmodel.QuakeViewModel
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker

@Composable
fun MapScreen(viewModel: QuakeViewModel, onQuakeClick: (String) -> Unit) {

    val context = LocalContext.current

    // the map is made one time and then kept
    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(2.5)
            controller.setCenter(GeoPoint(20.0, 0.0))

            // the map credit that OpenStreetMap needs
            overlays.add(CopyrightOverlay(context))
        }
    }

    // when the screen is closed, the map is released
    DisposableEffect(Unit) {
        onDispose { mapView.onDetach() }
    }

    // the earthquakes after the size and time filters are used
    // this is the same list that the Quakes screen shows
    val quakes = viewModel.filteredList

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "Earthquake Map",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        FilterBar(viewModel)

        Spacer(modifier = Modifier.height(8.dp))

        AndroidView(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            factory = { mapView },
            update = { map ->
                drawMarkers(map, quakes, onQuakeClick)
            }
        )
    }
}

// puts one marker on the map for each earthquake
fun drawMarkers(map: MapView, quakes: List<Earthquake>, onQuakeClick: (String) -> Unit) {

    // remove the old markers, but keep the credit text
    map.overlays.removeAll { overlay -> overlay is Marker }

    for (quake in quakes) {
        val marker = Marker(map)
        marker.position = GeoPoint(quake.latitude, quake.longitude)
        marker.title = quake.place
        marker.icon = makeMarkerIcon(map.context, quake.magnitude)
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)

        // tapping the marker opens the detail screen
        marker.setOnMarkerClickListener { _, _ ->
            onQuakeClick(quake.id)
            true
        }

        map.overlays.add(marker)
    }

    map.invalidate()
}

// makes a coloured circle, a stronger earthquake gets a bigger circle
fun makeMarkerIcon(context: Context, magnitude: Double): Drawable {

    val sizeInDp = if (magnitude >= 5.0) {
        32
    } else if (magnitude >= 3.0) {
        22
    } else {
        14
    }
    val sizeInPixels = (sizeInDp * context.resources.displayMetrics.density).toInt()

    val circle = GradientDrawable()
    circle.shape = GradientDrawable.OVAL
    circle.setColor(getMagnitudeColor(magnitude).toArgb())
    circle.setStroke(3, AndroidColor.WHITE)
    circle.setSize(sizeInPixels, sizeInPixels)
    return circle
}