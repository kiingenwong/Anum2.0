package com.example.anum2.ui.screens.feature.map

import android.os.Bundle
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.maps.*
import com.google.android.gms.maps.model.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.anum2.ui.components.BackHomeButton
import com.example.anum2.ui.theme.PrimaryBlue

@Composable
fun WaterMap(
    modifier: Modifier = Modifier,
    onBackHomeClick: () -> Unit
) {

    val context = androidx.compose.ui.platform.LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember {
        MapView(context).apply {
            onCreate(Bundle())
        }
    }

    // Lifecycle handling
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

    // 👇 MAIN LAYOUT (same pattern as scanner)
    Box(modifier = modifier.fillMaxSize()) {

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = {

                mapView.getMapAsync { googleMap ->

                    val deviceLocation = LatLng(3.0851, 101.5328)

                    // ✅ Fix overlap issue
                    googleMap.setPadding(
                        0,
                        0,
                        0,
                        200   // 👈 push Google UI up (adjust if needed)
                    )

                    // Optional: cleaner UI
                    googleMap.uiSettings.isZoomControlsEnabled = false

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

        // 👇 TOP BAR (same style as scanner)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 90.dp)
        ) {

            BackHomeButton(
                onBackHomeClick = onBackHomeClick,
                iconColor = PrimaryBlue,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 16.dp)
            )
        }
    }
}