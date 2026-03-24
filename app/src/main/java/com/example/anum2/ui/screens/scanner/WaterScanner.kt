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
import com.example.anum2.ui.screens.scanner.components.CameraXPreview
import com.example.anum2.ui.screens.scanner.components.CreateRecognitionDialog
import com.example.anum2.ui.screens.scanner.components.DetectionResultCard
import com.example.anum2.ui.screens.scanner.components.QRCodeCard
import com.example.anum2.ui.screens.scanner.components.ScanFrameOverlay
import com.example.anum2.ui.screens.scanner.components.TopRightPanel
import com.example.anum2.ui.screens.scanner.components.ScannerModeControls
import com.example.anum2.ui.screens.scanner.model.RecognitionModel
import com.example.anum2.ui.screens.scanner.repository.RecognitionRepository
import com.example.anum2.ui.screens.scanner.utils.generateQRCode

@Composable
fun WaterScanner(
    onBackHomeClick: () -> Unit,
    onGuideClick: () -> Unit,
    onRankingClick: () -> Unit
) {

    var mode by remember { mutableStateOf(ScannerMode.RECOGNITION) }
    var detectionResult by remember { mutableStateOf<RecognitionModel?>(null) }
    val repository = RecognitionRepository()
    var showCreateDialog by remember { mutableStateOf(false) }
    var suggestedLabel by remember { mutableStateOf("") }
    var qrObjectId by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {

        key(mode) {
            CameraXPreview(
                modifier = Modifier.fillMaxSize(),
                enableBarcode = mode == ScannerMode.DETECTION,
                onBarcodeDetected = { qr ->
                    Log.d("QR", qr)

                    repository.getRecognitionModel(qr) { model ->
                        if (model != null) {
                            detectionResult = model
                        }
                    }
                }
            )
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
                onModeChange = { mode = it },
                onCreateClick = {

                    Log.d("SCANNER", "Create button clicked")

                    showCreateDialog = true
                }
            )
        }

        if (mode == ScannerMode.DETECTION) {
            detectionResult?.let { model ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 170.dp)
                ) {
                    DetectionResultCard(
                        objectName = model.name,
                        waterUsage = model.waterUsage,
                        createdAt = model.createdAt
                    )
                }
            }
        }
    }

    if (showCreateDialog) {

        CreateRecognitionDialog(
            suggestedLabel = suggestedLabel,
            onDismiss = {
                showCreateDialog = false
            },
            onSave = { name, waterUsage ->

                val id = "obj_" + System.currentTimeMillis()

                val model = RecognitionModel(
                    objectId = id,
                    name = name,
                    label = suggestedLabel,
                    waterUsage = waterUsage,
                    createdAt = System.currentTimeMillis()
                )

                repository.createRecognitionModel(model)

                qrObjectId = id

                showCreateDialog = false
            }
        )
    }

    qrObjectId?.let { id ->

        val bitmap = generateQRCode(id)

        QRCodeCard(
            objectId = id,
            bitmap = bitmap,
            onDismiss = {
                qrObjectId = null
            }
        )
    }
}
