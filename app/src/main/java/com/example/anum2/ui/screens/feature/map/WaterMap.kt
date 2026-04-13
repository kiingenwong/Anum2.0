package com.example.anum2.ui.screens.feature.map

import android.os.Bundle
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.maps.*
import com.google.android.gms.maps.model.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun WaterMap(modifier: Modifier = Modifier) {

    val context = androidx.compose.ui.platform.LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember {
        MapView(context).apply {
            onCreate(Bundle())
        }
    }

    // 🔥 Handle lifecycle (VERY IMPORTANT)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> {}
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    AndroidView(
        modifier = modifier,
        factory = {

            mapView.getMapAsync { googleMap ->

                // 🔥 TEMPORARY: Hardcoded location for testing map integration
                // TODO: Replace this with real-time location data from Firebase (lat, lng)
                // Future:
                // - Fetch device coordinates from Firebase Realtime Database
                // - Dynamically update markers for each device
                val deviceLocation = LatLng(3.1390, 101.6869) // Kuala Lumpur

                googleMap.uiSettings.isZoomControlsEnabled = true

                googleMap.moveCamera(
                    CameraUpdateFactory.newLatLngZoom(deviceLocation, 15f)
                )

                googleMap.addMarker(
                    MarkerOptions()
                        .position(deviceLocation)
                        .title("Water Device - Demo")
                        .snippet("Temporary location")
                )
            }

            mapView
        }
    )
}