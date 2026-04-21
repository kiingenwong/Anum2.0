package com.example.anum2.ui.screens.feature.scanner.components

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.anum2.core.ml.TFLiteDetector
import com.example.anum2.core.model.DetectionBox
import com.example.anum2.feature.scanner.ui.BoundingBoxOverlay
import com.example.anum2.core.model.RecognitionModel
import com.example.anum2.core.repository.RecognitionRepo
import java.util.concurrent.Executors

@SuppressLint("UnsafeOptInUsageError")
@Composable
fun MLScreen(
    modifier: Modifier = Modifier,
    onResult: (RecognitionModel?) -> Unit,
    onDetectionStateChanged: (Boolean) -> Unit,
    onCameraReady: ((ProcessCameraProvider) -> Unit)? = null,
) {

    var boxes by remember { mutableStateOf<List<DetectionBox>>(emptyList()) }
    var isDetected by remember { mutableStateOf(false) }

    val repo = remember { RecognitionRepo() }

    val lifecycleOwner = LocalLifecycleOwner.current

    // ✅ ONE executor only
    val executor = remember { Executors.newSingleThreadExecutor() }

    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }

    // ✅ CLEANUP when leaving screen
    DisposableEffect(Unit) {
        onDispose {
            cameraProvider?.unbindAll()
            executor.shutdown()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->

            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

            cameraProviderFuture.addListener({

                val provider = cameraProviderFuture.get()
                cameraProvider = provider
                onCameraReady?.invoke(provider)

                val preview = Preview.Builder().build()
                preview.setSurfaceProvider(previewView.surfaceProvider)

                val detector = TFLiteDetector(ctx)

                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                var isProcessing = false
                var lastAnalyzedTime = 0L

                imageAnalysis.setAnalyzer(executor) { imageProxy ->

                    val currentTime = System.currentTimeMillis()

                    if (currentTime - lastAnalyzedTime < 300) {
                        imageProxy.close()
                        return@setAnalyzer
                    }

                    if (isProcessing) {
                        imageProxy.close()
                        return@setAnalyzer
                    }

                    isProcessing = true
                    lastAnalyzedTime = currentTime

                    try {
                        val detectedBoxes = detector.detect(imageProxy)

                        Handler(Looper.getMainLooper()).post {

                            val bestBox = detectedBoxes.maxByOrNull { it.confidence }

                            boxes = if (bestBox != null && bestBox.confidence > 0.6f) {
                                listOf(bestBox)
                            } else {
                                emptyList()
                            }

                            val confidence = detectedBoxes.maxOfOrNull { it.confidence } ?: 0f

                            if (confidence > 0.6f) {
                                if (!isDetected) {
                                    isDetected = true
                                    onDetectionStateChanged(true)

                                    val label = "water_system"
                                    repo.getRecognitionByLabel(label) {
                                        onResult(it)
                                    }
                                }
                            } else {
                                isDetected = false
                                onDetectionStateChanged(false)
                                onResult(null)
                            }
                        }

                    } catch (e: Exception) {
                        Log.e("ML", "Error: ${e.message}")
                    } finally {
                        imageProxy.close()
                        isProcessing = false
                    }
                }

                provider.unbindAll()

                provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageAnalysis
                )

            }, ContextCompat.getMainExecutor(ctx))

            previewView
        }
    )

    BoundingBoxOverlay(
        boxes = boxes,
        modifier = Modifier.fillMaxSize()
    )
}