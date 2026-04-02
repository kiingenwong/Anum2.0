package com.example.anum2.ui.screens.home.feature.scanner.domain

import android.util.Log
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.anum2.ui.components.BackHomeButton
import com.example.anum2.ar.ARScreen
import com.example.anum2.ui.screens.home.feature.scanner.components.DetectionResultCard
import com.example.anum2.ui.screens.home.feature.scanner.components.MLScreen
import com.example.anum2.ui.screens.home.feature.scanner.components.ScanFrameOverlay
import com.example.anum2.ui.screens.home.feature.scanner.components.TopRightPanel
import com.example.anum2.ui.screens.home.feature.scanner.components.ScannerModeControls
import com.example.anum2.ui.screens.home.feature.scanner.model.RecognitionModel
import com.example.anum2.ui.screens.home.feature.scanner.repository.RecognitionRepository

@Composable
fun WaterScanner(
    onBackHomeClick: () -> Unit,
    onGuideClick: () -> Unit,
    onRankingClick: () -> Unit
) {

    var mode by remember { mutableStateOf(ScannerMode.RECOGNITION) }
    var detectionResult by remember { mutableStateOf<RecognitionModel?>(null) }
    var selectedModel by remember { mutableStateOf<String?>(null) }
    val repository = RecognitionRepository()
    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var isMLActive by remember { mutableStateOf(true) }

    DisposableEffect(Unit) {
        onDispose {
            cameraProvider?.unbindAll()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        key(mode) {
            when (mode) {
                ScannerMode.RECOGNITION -> {
                    MLScreen(
                        modifier = Modifier.fillMaxSize(),
                        onResult = { result ->
                            detectionResult = result
                        },
                        onCameraReady = {
                            cameraProvider = it
                        }
                    )
                }

                ScannerMode.DETECTION -> {
                    Log.d("AR_DEBUG", "SelectedModel = $selectedModel")
                    ARScreen(
                        modifier = Modifier.fillMaxSize(),
                        modelPath = selectedModel
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 90 .dp)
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
                            bottomStart = 32.dp,
                            topEnd = 0.dp,
                            bottomEnd = 0.dp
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

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            ScanFrameOverlay()
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(alignment = Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 90.dp), // leave space for BottomBar
            contentAlignment = Alignment.Center
        ) {
            ScannerModeControls(
                mode = mode,
                onModeChange = { mode = it }
            )
        }

        if (mode == ScannerMode.RECOGNITION) {
            detectionResult?.let { model ->

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 170.dp)
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        DetectionResultCard(
                            objectName = model.name,
                            waterUsage = model.waterUsage,
                            createdAt = model.createdAt
                        )

                        Button(
                            onClick = {
                                isMLActive = false
                                cameraProvider?.unbindAll()
                                selectedModel = "models/water_pump.glb"
                                mode = ScannerMode.DETECTION
                            },
                            elevation = ButtonDefaults.buttonElevation(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(
                                "View in AR",
                                color = MaterialTheme.colorScheme.surface
                            )
                        }
                    }
                }
            }
        }
    }
}
