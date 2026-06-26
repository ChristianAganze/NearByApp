package com.drcmind.nearbyapp.ui.components

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import com.drcmind.nearbyapp.domain.model.Place
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import androidx.compose.ui.viewinterop.AndroidView
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch


@Composable
fun NearbyContent(
    places: List<Place>,
    userLocation: Pair<Double, Double>?
) {
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    
    val context = androidx.compose.ui.platform.LocalContext.current
    
    // Initialize Osmdroid configuration
    LaunchedEffect(Unit) {
        Configuration.getInstance().load(context, context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
        Configuration.getInstance().userAgentValue = context.packageName
    }

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(15.0)
            userLocation?.let {
                controller.setCenter(GeoPoint(it.first, it.second))
            }
        }
    }

    // Update markers when places change
    LaunchedEffect(places) {
        mapView.overlays.clear()
        
        // Add user location overlay
        if (userLocation != null) {
            val locationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(context), mapView)
            locationOverlay.enableMyLocation()
            mapView.overlays.add(locationOverlay)
        }

        places.forEach { place ->
            val marker = Marker(mapView)
            marker.position = GeoPoint(place.latitude, place.longitude)
            marker.title = place.name
            marker.snippet = place.category
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            marker.setOnMarkerClickListener { m, _ ->
                scope.launch {
                    val index = places.indexOf(place)
                    if (index != -1) {
                        listState.animateScrollToItem(index)
                    }
                }
                m.showInfoWindow()
                true
            }
            mapView.overlays.add(marker)
        }
        mapView.invalidate()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            AndroidView(
                factory = { mapView },
                modifier = Modifier.fillMaxSize()
            )
        }
        
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(places) { place ->
                PlaceCard(
                    place = place,
                    onClick = {
                        scope.launch {
                            mapView.controller.animateTo(GeoPoint(place.latitude, place.longitude), 17.0, 1000L)
                        }
                    }
                )
            }
        }
    }
}
