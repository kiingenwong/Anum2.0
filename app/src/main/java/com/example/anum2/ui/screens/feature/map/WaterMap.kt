package com.example.anum2.ui.screens.feature.map

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.anum2.R
import com.example.anum2.ui.general.design.FigmaActionIcon
import com.example.anum2.ui.general.design.FigmaTopBar
import com.example.anum2.ui.general.design.GlassCard
import com.example.anum2.ui.theme.DarkPrimaryBlue
import com.example.anum2.ui.theme.DarkPrimaryContainer
import com.example.anum2.ui.theme.LocalDarkTheme
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import android.graphics.BitmapFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import androidx.core.graphics.scale
import com.example.anum2.ui.general.design.GuideStep
import com.example.anum2.core.model.DeviceModel
import com.example.anum2.core.repository.DeviceRepo
import com.example.anum2.core.repository.UserProfileRepo
import com.google.firebase.auth.FirebaseAuth
import com.example.anum2.BuildConfig

private val MAPS_API_KEY = BuildConfig.MAPS_API_KEY

// One travel mode's route result from the Google Directions API (status, ETA text, arrival time).
private data class RouteInfo(
    val status: String,
    val durationText: String,
    val arrivalTime: String
)

// The Water Map screen. Shows every device as a pin on a Google Map, follows the light/dark
// theme, and when a pin is tapped fetches walk/bike/car routes from the user's location and
// offers to launch Google Maps navigation. Can also be opened pre-focused on one device (from
// a notification) via initialDeviceId.

@SuppressLint("LocalContextResourcesRead")
@Composable
fun WaterMap(
    modifier: Modifier = Modifier,
    onRankingClick: () -> Unit,
    initialDeviceId: String = ""
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var selectedMarker by remember { mutableStateOf<Pair<LatLng, String>?>(null) }
    var currentLocation by remember { mutableStateOf<LatLng?>(null) }
    var routeInfos by remember { mutableStateOf<Map<String, RouteInfo>>(emptyMap()) }
    var isLoadingRoutes by remember { mutableStateOf(false) }
    var googleMapRef by remember { mutableStateOf<GoogleMap?>(null) }
    var showCarUnavailableAlert by remember { mutableStateOf(false) }
    var carAlertShown by remember { mutableStateOf(false) }
    var showGuide by remember { mutableStateOf(false) }
    var showDevicePicker by remember { mutableStateOf(false) }
    var devices by remember { mutableStateOf<List<DeviceModel>>(emptyList()) }
    val devicePinBitmap = remember {
        BitmapFactory.decodeResource(context.resources, R.drawable.device_pin)?.scale(128, 128, false)
    }
    var hasInitiallyZoomed by remember { mutableStateOf(false) }
    var initialDeviceHandled by remember { mutableStateOf(false) }

    var companyCode by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@LaunchedEffect
        UserProfileRepo().loadProfile(uid).onSuccess { companyCode = it?.companyCode ?: "" }
    }
    val deviceRepo = remember(companyCode) {
        if (companyCode.isNotEmpty()) DeviceRepo(companyCode) else null
    }

    DisposableEffect(deviceRepo) {
        val cancel = deviceRepo?.listenAllDevices { devices = it }
        onDispose { cancel?.invoke() }
    }

    var locationPermissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> locationPermissionGranted = granted }

    LaunchedEffect(Unit) {
        if (
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        } else {
            locationPermissionGranted = true
        }
    }

    LaunchedEffect(locationPermissionGranted) {
        if (locationPermissionGranted) {
            try {
                val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
                fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
                    Log.d("LOCATION_DEBUG", "Location = $loc")
                    if (loc != null) {
                        currentLocation = LatLng(loc.latitude, loc.longitude)
                    } else {
                        Log.d("LOCATION_DEBUG", "Location is NULL")
                    }
                }
            } catch (e: SecurityException) {
                Log.d("LOCATION_DEBUG", "SecurityException")
            }
        }
    }

    val isDark = LocalDarkTheme.current

    LaunchedEffect(googleMapRef, locationPermissionGranted) {
        val map = googleMapRef ?: return@LaunchedEffect
        if (locationPermissionGranted) {
            try { map.isMyLocationEnabled = true } catch (_: SecurityException) {}
        }
    }

    // Swap the map's JSON style whenever dark mode toggles.
    LaunchedEffect(isDark, googleMapRef) {
        val map = googleMapRef ?: return@LaunchedEffect
        val styleRes = if (isDark) R.raw.map_style_dark else R.raw.map_style_light
        map.setMapStyle(MapStyleOptions.loadRawResourceStyle(context, styleRes))
    }

    LaunchedEffect(selectedMarker) {
        carAlertShown = false
        showCarUnavailableAlert = false
        routeInfos = emptyMap()
    }

    LaunchedEffect(routeInfos) {
        if (!carAlertShown && routeInfos.isNotEmpty() && routeInfos["driving"]?.status != "OK") {
            showCarUnavailableAlert = true
            carAlertShown = true
        }
    }

    LaunchedEffect(selectedMarker, currentLocation) {
        val dest = selectedMarker?.first ?: return@LaunchedEffect
        val origin = currentLocation ?: return@LaunchedEffect
        isLoadingRoutes = true
        routeInfos = emptyMap()
        // Ask the Directions API for an ETA in each travel mode (off the main thread).
        val modes = listOf("walking", "bicycling", "driving")
        val results = mutableMapOf<String, RouteInfo>()
        withContext(Dispatchers.IO) {
            modes.forEach { mode ->
                try {
                    val urlStr = "https://maps.googleapis.com/maps/api/directions/json" +
                        "?origin=${origin.latitude},${origin.longitude}" +
                        "&destination=${dest.latitude},${dest.longitude}" +
                        "&mode=$mode&key=$MAPS_API_KEY"
                    val conn = URL(urlStr).openConnection() as HttpURLConnection
                    conn.connectTimeout = 8000
                    conn.readTimeout = 8000
                    val json = JSONObject(conn.inputStream.bufferedReader().readText())
                    val topStatus = json.getString("status")
                    if (topStatus == "OK") {
                        val leg = json.getJSONArray("routes")
                            .getJSONObject(0).getJSONArray("legs").getJSONObject(0)
                        val durationSecs = leg.getJSONObject("duration").getLong("value")
                        val durationText = leg.getJSONObject("duration").getString("text")
                        val cal = Calendar.getInstance().apply { add(Calendar.SECOND, durationSecs.toInt()) }
                        val arrivalTime = SimpleDateFormat("h:mm a", Locale.getDefault()).format(cal.time)
                        results[mode] = RouteInfo("OK", durationText, arrivalTime)
                    } else {
                        results[mode] = RouteInfo(topStatus, "-", "-")
                    }
                } catch (_: Exception) {
                    results[mode] = RouteInfo("ERROR", "-", "-")
                }
            }
        }
        routeInfos = results
        isLoadingRoutes = false
    }

    // Redraw all the device pins whenever the device list or map changes.
    LaunchedEffect(devices, googleMapRef) {
        val map = googleMapRef ?: return@LaunchedEffect
        val bitmap = devicePinBitmap ?: return@LaunchedEffect
        map.clear()
        val locatedDevices = devices.filter { it.latitude != 0.0 || it.longitude != 0.0 }
        locatedDevices.forEach { device ->
            map.addMarker(
                MarkerOptions()
                    .position(LatLng(device.latitude, device.longitude))
                    .title(device.name.ifEmpty { device.id })
                    .icon(BitmapDescriptorFactory.fromBitmap(bitmap))
            )
        }
        if (!hasInitiallyZoomed && locatedDevices.isNotEmpty() && initialDeviceId.isEmpty()) {
            map.moveCamera(
                CameraUpdateFactory.newLatLngZoom(
                    LatLng(locatedDevices.first().latitude, locatedDevices.first().longitude), 15f
                )
            )
            hasInitiallyZoomed = true
        }
    }

    // When navigated from a notification, zoom to and select that specific device.
    LaunchedEffect(devices, googleMapRef) {
        if (initialDeviceId.isEmpty() || initialDeviceHandled) return@LaunchedEffect
        val map = googleMapRef ?: return@LaunchedEffect
        val device = devices.firstOrNull { it.id == initialDeviceId } ?: return@LaunchedEffect
        if (device.latitude == 0.0 && device.longitude == 0.0) return@LaunchedEffect
        val pos = LatLng(device.latitude, device.longitude)
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(pos, 17f))
        selectedMarker = pos to device.name.ifEmpty { device.id }
        initialDeviceHandled = true
    }

    // A MapView (the classic Android view) embedded in Compose; we forward lifecycle events to it.
    val mapView = remember { MapView(context).apply { onCreate(Bundle()) } }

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
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = {
                mapView.getMapAsync { googleMap ->
                    googleMapRef = googleMap
                    googleMap.setPadding(0, 0, 0, 200)
                    googleMap.uiSettings.isZoomControlsEnabled = false
                    googleMap.uiSettings.isMyLocationButtonEnabled = false
                    googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(3.1390, 101.6869), 12f))
                    googleMap.setOnMarkerClickListener { marker ->
                        selectedMarker = marker.position to (marker.title ?: "Device")
                        true
                    }
                    if (locationPermissionGranted) {
                        try { googleMap.isMyLocationEnabled = true } catch (_: SecurityException) {}
                    }
                }
                mapView
            }
        )

        FigmaTopBar(
            title = "Water Map",
            actions = {
                FigmaActionIcon(R.drawable.info, "Info", onClick = { showGuide = true })
                FigmaActionIcon(R.drawable.list_text, "List", onClick = onRankingClick)
            }
        )

        // Overlay buttons: below FigmaTopBar (123 dp) on the right side
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 133.dp, end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Button 1: snap camera to user's current location
            MapOverlayButton(
                icon = R.drawable.location_pin,
                contentDescription = "My Location",
                onClick = {
                    currentLocation?.let {
                        googleMapRef?.animateCamera(CameraUpdateFactory.newLatLngZoom(it, 15f))
                    }
                }
            )
            // Button 2: snap camera to the first water device from Firebase
            MapOverlayButton(
                icon = R.drawable.device_pin,
                contentDescription = "Go to Device",
                onClick = {
                    val first = devices.firstOrNull { it.latitude != 0.0 || it.longitude != 0.0 }
                    if (first != null) {
                        googleMapRef?.animateCamera(
                            CameraUpdateFactory.newLatLngZoom(LatLng(first.latitude, first.longitude), 15f)
                        )
                    }
                }
            )
            // Button 3: open device picker to select a specific device
            MapOverlayButton(
                icon = R.drawable.select,
                contentDescription = "Select Device",
                onClick = { showDevicePicker = true }
            )
        }

        selectedMarker?.let { (dest, title) ->
            RouteBottomSheet(
                deviceTitle = title,
                routeInfos = routeInfos,
                isLoading = isLoadingRoutes,
                hasLocation = currentLocation != null,
                onNavigate = { mode ->
                    val modeChar = when (mode) { "walking" -> "w"; "bicycling" -> "b"; else -> "d" }
                    val navUri = Uri.parse("google.navigation:q=${dest.latitude},${dest.longitude}&mode=$modeChar")
                    try {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, navUri).apply { setPackage("com.google.android.apps.maps") }
                        )
                    } catch (_: Exception) {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(
                                "https://www.google.com/maps/dir/?api=1&destination=${dest.latitude},${dest.longitude}&travelmode=$mode"
                            ))
                        )
                    }
                },
                onDismiss = { selectedMarker = null }
            )
        }

        if (showCarUnavailableAlert) {
            AlertDialog(
                onDismissRequest = { showCarUnavailableAlert = false },
                title = {
                    Text("Car Route Unavailable", color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.ExtraBold)
                },
                text = {
                    Text(
                        "This destination cannot be reached by car. The location may be inaccessible by road, or on a pedestrian-only area. Please use walking or bicycle navigation instead.",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                        fontSize = 13.sp
                    )
                },
                confirmButton = {
                    TextButton(onClick = { showCarUnavailableAlert = false }) {
                        Text("OK", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        if (showGuide) {
            AlertDialog(
                onDismissRequest = { showGuide = false },
                title = {
                    Text("How to Use Water Map", color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.ExtraBold)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        GuideStep("1", "Tap a device pin on the map to open route options.")
                        GuideStep("2", "Choose your transport mode: Walk, Bicycle, or Car.")
                        GuideStep("3", "View the estimated arrival time for your chosen mode.")
                        GuideStep("4", "Tap Start Navigation to launch Google Maps navigation.")
                        GuideStep("5", "Tap the location pin button (right) to snap the map to your position.")
                        GuideStep("6", "Tap the device pin button below it to return to the water device marker.")
                        GuideStep("7", "Tap the list button to pick a specific device from the list.")
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showGuide = false }) {
                        Text("Got it", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        if (showDevicePicker) {
            DevicePickerDialog(
                devices = devices.filter { it.latitude != 0.0 || it.longitude != 0.0 },
                onSelect = { device ->
                    showDevicePicker = false
                    googleMapRef?.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(LatLng(device.latitude, device.longitude), 15f)
                    )
                },
                onDismiss = { showDevicePicker = false }
            )
        }
    }
}

@Composable
private fun MapOverlayButton(
    @DrawableRes icon: Int,
    contentDescription: String?,
    onClick: () -> Unit
) {
    val isDark = LocalDarkTheme.current
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            tint = if (isDark) DarkPrimaryBlue else Color(0xFF5DA9F7),
            modifier = Modifier.size(22.dp)
        )
    }
}

// Bottom sheet that pops up when a device pin is tapped: pick a travel mode, see the ETA, and
// hit "Start Navigation" to hand off to Google Maps.
@Composable
private fun RouteBottomSheet(
    deviceTitle: String,
    routeInfos: Map<String, RouteInfo>,
    isLoading: Boolean,
    hasLocation: Boolean,
    onNavigate: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedMode by remember { mutableStateOf("driving") }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.4f))
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = onDismiss
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = {}
                )
        ) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {

                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f))
                            .align(Alignment.CenterHorizontally)
                    )

                    Spacer(Modifier.height(16.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.location_pin),
                            contentDescription = null,
                            tint = if (LocalDarkTheme.current) DarkPrimaryBlue else Color(0xFF5DA9F7),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = deviceTitle,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "X",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .size(32.dp)
                                .clickable(onClick = onDismiss)
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    when {
                        isLoading -> {
                            Box(
                                modifier = Modifier.fillMaxWidth().height(160.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = if (LocalDarkTheme.current) DarkPrimaryBlue else Color(0xFF5DA9F7), strokeWidth = 3.dp)
                                    Spacer(Modifier.height(12.dp))
                                    Text("Calculating routes...", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f), fontSize = 12.sp)
                                }
                            }
                        }
                        !hasLocation -> {
                            Box(
                                modifier = Modifier.fillMaxWidth().height(160.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Getting your location...", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f), fontSize = 13.sp)
                            }
                        }
                        else -> {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                listOf(
                                    Triple("walking", "Walk", R.drawable.ic_walk),
                                    Triple("bicycling", "Bicycle", R.drawable.ic_bicycle),
                                    Triple("driving", "Car", R.drawable.ic_car)
                                ).forEach { (mode, label, icon) ->
                                    ModeCard(
                                        label = label,
                                        icon = icon,
                                        isSelected = selectedMode == mode,
                                        isAvailable = routeInfos[mode]?.status == "OK",
                                        modifier = Modifier.weight(1f),
                                        onClick = { selectedMode = mode }
                                    )
                                }
                            }

                            Spacer(Modifier.height(24.dp))

                            val info = routeInfos[selectedMode]
                            if (info?.status == "OK") {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        "Estimated Arrival",
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                        fontSize = 12.sp
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        info.arrivalTime,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        fontSize = 38.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "About ${info.durationText} away",
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                        fontSize = 13.sp
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier.fillMaxWidth().height(80.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "Route unavailable for this mode",
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            Spacer(Modifier.height(20.dp))

                            val canNavigate = routeInfos[selectedMode]?.status == "OK"
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (canNavigate) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                                    .clickable(enabled = canNavigate) { onNavigate(selectedMode) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Start Navigation",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(120.dp))
                }
            }
        }
    }
}

@Composable
private fun ModeCard(
    label: String,
    @DrawableRes icon: Int,
    isSelected: Boolean,
    isAvailable: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(82.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0.45f))
            .border(
                width = 1.2.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                painter = painterResource(icon),
                contentDescription = label,
                tint = when {
                    isSelected -> Color.White
                    isAvailable -> if (LocalDarkTheme.current) DarkPrimaryBlue else Color(0xFF5DA9F7)
                    else -> Color.Gray.copy(alpha = 0.5f)
                },
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.height(5.dp))
            Text(
                label,
                color = when {
                    isSelected -> Color.White
                    isAvailable -> if (LocalDarkTheme.current) DarkPrimaryBlue else Color(0xFF5DA9F7)
                    else -> Color.Gray.copy(alpha = 0.5f)
                },
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// Dialog listing all located devices so the user can jump the camera straight to one.
@Composable
private fun DevicePickerDialog(
    devices: List<DeviceModel>,
    onSelect: (DeviceModel) -> Unit,
    onDismiss: () -> Unit
) {
    val isDark = LocalDarkTheme.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Select Device", color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.ExtraBold)
        },
        text = {
            if (devices.isEmpty()) {
                Text(
                    "No devices with location data available.",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    fontSize = 13.sp
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(devices) { device ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelect(device) }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.device_pin),
                                contentDescription = null,
                                tint = if (isDark) DarkPrimaryBlue else Color(0xFF5DA9F7),
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = device.name.ifEmpty { device.id },
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(if (device.online) Color(0xFF4CAF50) else Color(0xFFBDBDBD))
                                    )
                                    Text(
                                        text = if (device.online) "Online" else "Offline",
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
        }
    )
}
