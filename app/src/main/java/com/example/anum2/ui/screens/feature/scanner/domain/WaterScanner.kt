package com.example.anum2.ui.screens.feature.scanner.domain

import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.anum2.ui.components.BackHomeButton
import com.example.anum2.ui.screens.home.feature.scanner.components.*
import com.example.anum2.core.model.RecognitionModel
import com.example.anum2.core.model.DeviceModel
import com.example.anum2.core.repository.DeviceRepo
import com.example.anum2.ui.screens.feature.scanner.components.MLScreen

@Composable
fun WaterScanner(
    onBackHomeClick: () -> Unit,
    onGuideClick: () -> Unit,
    onRankingClick: () -> Unit
) {

    var detectionResult by remember { mutableStateOf<RecognitionModel?>(null) }
    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var isDetected by remember { mutableStateOf(false) }
    var stableCount by remember { mutableStateOf(0) }

    val deviceRepo = remember { DeviceRepo() }
    var deviceData by remember { mutableStateOf<DeviceModel?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            cameraProvider?.unbindAll()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        MLScreen(
            modifier = Modifier.fillMaxSize(),
            onResult = { result ->
                detectionResult = result
            },
            onDetectionStateChanged = {
                isDetected = it
            },
            onCameraReady = {
                cameraProvider = it
            }
        )

        // Top bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 90.dp)
        ) {

            BackHomeButton(
                onBackHomeClick = onBackHomeClick,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 16.dp)
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(
                        RoundedCornerShape(
                            topStart = 32.dp,
                            bottomStart = 32.dp
                        )
                    )
                    .background(MaterialTheme.colorScheme.primary)
            ) {
                TopRightPanel(
                    onGuideClick = onGuideClick,
                    onRankingClick = onRankingClick
                )
            }
        }

        // Scan Frame
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            ScanFrameOverlay()
        }

        // Result card + device data
        if (detectionResult != null) {

            val model = detectionResult!!
            val deviceId = model.deviceId

            LaunchedEffect(deviceId) {
                deviceRepo.listenDevice(deviceId) {
                    deviceData = it
                }
            }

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
    }
}