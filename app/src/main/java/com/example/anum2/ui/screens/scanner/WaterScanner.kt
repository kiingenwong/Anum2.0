package com.example.anum2.ui.screens.scanner

import android.util.Log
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
import com.example.anum2.scanner.components.CameraXPreview
import com.example.anum2.ui.screens.scanner.components.DetectionResultCard
import com.example.anum2.ui.screens.scanner.components.ScanFrameOverlay
import com.example.anum2.ui.screens.scanner.components.TopRightPanel
import com.example.anum2.ui.screens.scanner.components.ScannerModeControls
import com.example.anum2.ui.screens.scanner.model.RecognitionModel
import com.example.anum2.ui.screens.scanner.repository.RecognitionRepository

@Composable
fun WaterScanner(
    onBackHomeClick: () -> Unit,
    onGuideClick: () -> Unit,
    onRankingClick: () -> Unit
) {

    var mode by remember { mutableStateOf(ScannerMode.RECOGNITION) }
    var detectionResult by remember { mutableStateOf<RecognitionModel?>(null) }
    val repository = RecognitionRepository()

    fun runDetection() {

        val objectId = "obj_test"

        repository.getRecognitionModel(objectId) { model ->
            detectionResult = model
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        CameraXPreview(
            modifier = Modifier.fillMaxSize(),
            onDetect = { runDetection() }
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 64.dp),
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
                .padding(bottom = 126.dp), // leave space for BottomBar
            contentAlignment = Alignment.Center
        ) {
            ScannerModeControls(
                mode = mode,
                onModeChange = { mode = it },
                onCreateClick = {

                    Log.d("SCANNER", "Create button clicked")

                    val id = "obj_" + System.currentTimeMillis()

                    // Dummy Data
                    val model = RecognitionModel(
                        objectID = id,
                        name = "Cooling Tower",
                        waterUsage = 100.0,
                        createdAt = System.currentTimeMillis(),
                        timePerUse = "30 min",
                        cost = 0.71
                    )
                    repository.createRecognitionModel(model)
                }
            )
        }

        detectionResult?.let { model ->

            DetectionResultCard(
                objectName = model.name,
                waterUsage = model.waterUsage,
                createdAt = model.createdAt
            )
        }
    }
}
