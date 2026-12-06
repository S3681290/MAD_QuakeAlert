package com.example.quakealert.screens

import android.content.Context
import android.graphics.Color as AndroidColor
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.quakealert.data.Earthquake
import com.example.quakealert.ui.theme.MediumQuakeColor
import com.example.quakealert.ui.theme.SmallQuakeColor
import com.example.quakealert.ui.theme.StrongQuakeColor
import com.example.quakealert.viewmodel.QuakeViewModel
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker

@Composable
fun MapScreen(viewModel: QuakeViewModel, onQuakeClick: (String) -> Unit) {

    val context = LocalContext.current

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(2.5)
            controller.setCenter(GeoPoint(20.0, 0.0))

            overlays.add(CopyrightOverlay(context))
        }
    }

    DisposableEffect(Unit) {
        onDispose { mapView.onDetach() }
    }

    val quakes = viewModel.filteredList

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {

        ScreenHeader(
            title = "Earthquake Map",
            subtitle = quakes.size.toString() + " earthquakes on the map"
        )

        Spacer(modifier = Modifier.height(8.dp))

        FilterBar(viewModel)

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LegendItem(SmallQuakeColor, "Small")
            LegendItem(MediumQuakeColor, "Medium")
            LegendItem(StrongQuakeColor, "Strong")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { mapView },
                update = { map ->
                    drawMarkers(map, quakes, onQuakeClick)
                }
            )
        }
    }
}

@Composable
fun LegendItem(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

fun drawMarkers(map: MapView, quakes: List<Earthquake>, onQuakeClick: (String) -> Unit) {

    map.overlays.removeAll { overlay -> overlay is Marker }

    for (quake in quakes) {
        val marker = Marker(map)
        marker.position = GeoPoint(quake.latitude, quake.longitude)
        marker.title = quake.place
        marker.icon = makeMarkerIcon(map.context, quake.magnitude)
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)

        marker.setOnMarkerClickListener { _, _ ->
            onQuakeClick(quake.id)
            true
        }

        map.overlays.add(marker)
    }

    map.invalidate()
}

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