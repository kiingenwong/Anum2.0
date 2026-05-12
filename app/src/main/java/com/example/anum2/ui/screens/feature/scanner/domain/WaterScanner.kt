package com.example.anum2.ui.screens.feature.scanner.domain

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.anum2.R
import com.example.anum2.core.ar.ScannerTrackingBridge
import com.example.anum2.core.ar.UnityReadyBridge
import com.example.anum2.core.ar.UnityScene
import com.example.anum2.core.model.DeviceModel
import com.example.anum2.core.model.RecognitionModel
import com.example.anum2.core.repository.DeviceRepo
import com.example.anum2.core.repository.RecognitionRepo
import com.example.anum2.ui.general.design.FigmaActionIcon
import com.example.anum2.ui.general.design.FigmaTopBar
import com.example.anum2.ui.general.design.GuideStep
import com.example.anum2.ui.screens.feature.meter.UnityPlayerView
import com.example.anum2.ui.screens.home.feature.scanner.components.DetectionResultCard

@Composable
fun WaterScanner() {

    val isTracked by ScannerTrackingBridge.isTracked.collectAsState()
    val unityReady by UnityReadyBridge.ready.collectAsState()

    val recognitionRepo = remember { RecognitionRepo() }
    val deviceRepo = remember { DeviceRepo() }

    var recognition by remember { mutableStateOf<RecognitionModel?>(null) }
    var deviceData by remember { mutableStateOf<DeviceModel?>(null) }
    var showGuide by remember { mutableStateOf(false) }

    // Switch Unity to the scanner scene once Unity has booted SceneRouter.
    LaunchedEffect(unityReady) {
        if (unityReady) UnityScene.loadScanner()
    }

    // First successful Vuforia track → resolve the Firebase recognition entry once.
    LaunchedEffect(isTracked) {
        if (isTracked && recognition == null) {
            recognitionRepo.getRecognitionByLabel("water_system") { model ->
                recognition = model
            }
        }
    }

    // Once we know the deviceId, subscribe to live flow data.
    LaunchedEffect(recognition?.deviceId) {
        val id = recognition?.deviceId ?: return@LaunchedEffect
        deviceRepo.listenDevice(id) { deviceData = it }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        UnityPlayerView(modifier = Modifier.fillMaxSize())

        FigmaTopBar(
            title = "Water Scanner",
            actions = {
                FigmaActionIcon(R.drawable.info, "Guide", onClick = { showGuide = true })
            }
        )

        if (isTracked && recognition != null) {
            val model = recognition!!
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 170.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    DetectionResultCard(
                        objectName = model.name,
                        flowRate = deviceData?.flowRate ?: 0f,
                        totalLitres = deviceData?.totalLitres ?: 0f
                    )
                }
            }
        }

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
                        GuideStep("3", "Live flow rate and total usage appear on the card below.")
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
