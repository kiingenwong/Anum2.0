package com.example.anum2.ui.screens.feature.scanner.domain

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.awaitCancellation
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.anum2.R
import com.example.anum2.core.ar.ScannerTrackingBridge
import com.example.anum2.core.ar.UnityReadyBridge
import com.example.anum2.core.ar.UnityScene
import com.example.anum2.core.model.DeviceModel
import com.example.anum2.core.repository.DeviceRepo
import com.example.anum2.core.repository.RecognitionRepo
import com.example.anum2.core.repository.UserProfileRepo
import com.google.firebase.auth.FirebaseAuth
import com.example.anum2.ui.general.design.FigmaActionIcon
import com.example.anum2.ui.general.design.FigmaTopBar
import com.example.anum2.ui.general.design.GuideStep

// The AR Water Scanner. The Unity camera (hosted by MainScaffold) does the actual recognition;
// this composable wires it up: when Unity reports a tracked target, we resolve it to a device,
// listen to that device's live data, and feed flow/usage back into Unity to draw the overlay.
// It's mostly a thin top bar + help dialog over the transparent Unity layer.
@Composable
fun WaterScanner() {

    val isTracked by ScannerTrackingBridge.isTracked.collectAsState()
    val trackedTargetName by ScannerTrackingBridge.trackedTargetName.collectAsState()
    val unityReady by UnityReadyBridge.ready.collectAsState()

    var companyCode by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@LaunchedEffect
        UserProfileRepo().loadProfile(uid).onSuccess { companyCode = it?.companyCode ?: "" }
    }
    val deviceRepo = remember(companyCode) { if (companyCode.isNotEmpty()) DeviceRepo(companyCode) else null }
    val recognitionRepo = remember(companyCode) { if (companyCode.isNotEmpty()) RecognitionRepo(companyCode) else null }

    var recognizedDeviceId by remember { mutableStateOf<String?>(null) }
    var deviceData by remember { mutableStateOf<DeviceModel?>(null) }
    var showGuide by remember { mutableStateOf(false) }

    // Switch Unity to the scanner scene once Unity has booted SceneRouter.
    LaunchedEffect(unityReady) {
        if (unityReady) UnityScene.loadScanner()
    }

    // When Unity recognises a new model target, look up its Firebase deviceId.
    LaunchedEffect(recognitionRepo, trackedTargetName) {
        val rr = recognitionRepo ?: return@LaunchedEffect
        val name = trackedTargetName.ifBlank { return@LaunchedEffect }
        rr.getRecognitionByLabel(name).onSuccess { model ->
            recognizedDeviceId = model?.deviceId
        }
    }

    // Subscribe to live data for the resolved device.
    LaunchedEffect(deviceRepo, recognizedDeviceId) {
        val dr = deviceRepo ?: return@LaunchedEffect
        val dId = recognizedDeviceId ?: return@LaunchedEffect
        deviceData = null
        val unsubscribe = dr.listenDevice(dId) { deviceData = it }
        try {
            awaitCancellation()
        } finally {
            unsubscribe()
        }
    }

    // Always clear overlay when tracking is lost, regardless of whether data is loaded.
    LaunchedEffect(isTracked) {
        if (!isTracked) UnityScene.clearScannerData()
    }

    // Forward live data to Unity once both tracking is active and data is available.
    LaunchedEffect(deviceData, isTracked) {
        val d = deviceData ?: return@LaunchedEffect
        if (isTracked) UnityScene.sendScannerData(d.flowRate, d.totalLitres, d.id, d.name.ifBlank { d.id })
    }

    // Reset tracking flag on disposal.
    DisposableEffect(Unit) {
        onDispose {
            ScannerTrackingBridge.reset()
            UnityScene.clearScannerData()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        FigmaTopBar(
            title = "Water Scanner",
            actions = {
                FigmaActionIcon(R.drawable.info, "Guide", onClick = { showGuide = true })
            }
        )

        if (showGuide) {
            AlertDialog(
                onDismissRequest = { showGuide = false },
                title = {
                    Text(
                        "How to Use Water Scanner",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.ExtraBold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        GuideStep("1", "Point the AR camera at the water system device.")
                        GuideStep("2", "Hold steady until the AR overlay locks onto the device.")
                        GuideStep("3", "Live flow rate and total usage appear on the AR overlay.")
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showGuide = false }) {
                        Text(
                            "Got it",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        }
    }
}
