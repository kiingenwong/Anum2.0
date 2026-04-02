package com.example.anum2.ui.screens.home.feature.scanner.components

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.example.anum2.core.ml.TFLiteDetector
import com.example.anum2.core.model.DetectionBox
import com.example.anum2.feature.scanner.ui.BoundingBoxOverlay
import com.example.anum2.ui.screens.home.feature.scanner.model.RecognitionModel
import java.util.concurrent.Executors

@SuppressLint("UnsafeOptInUsageError")
@Composable
fun MLScreen(
    modifier: Modifier = Modifier,
    onResult: (RecognitionModel?) -> Unit,
    onCameraReady: ((ProcessCameraProvider) -> Unit)? = null,
) {

    val context = LocalContext.current
    var boxes by remember { mutableStateOf<List<DetectionBox>>(emptyList()) }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->

            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

            cameraProviderFuture.addListener({

                val cameraProvider = cameraProviderFuture.get()
                onCameraReady?.invoke(cameraProvider)

                val preview = Preview.Builder().build()
                preview.setSurfaceProvider(previewView.surfaceProvider)

                val detector = TFLiteDetector(ctx)

                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                val executor = Executors.newSingleThreadExecutor()

                var lastAnalyzedTime = 0L

                imageAnalysis.setAnalyzer(executor) { imageProxy ->

                    try {
                        val currentTime = System.currentTimeMillis()

                        // Throttle (reduce lag)
                        if (currentTime - lastAnalyzedTime < 800) {
                            imageProxy.close()
                            return@setAnalyzer
                        }

                        lastAnalyzedTime = currentTime

                        Log.d("TFLite", "Running detection...")

                        val detectedBoxes = detector.detect(imageProxy)

                        Handler(Looper.getMainLooper()).post {

                            boxes = detectedBoxes

                            val confidence = detectedBoxes.maxOfOrNull { it.confidence } ?: 0f

                            Log.d("TFLite", "Detections: ${detectedBoxes.size}, Max confidence: $confidence")

                            if (confidence > 0.1f) {
                                onResult(
                                    RecognitionModel(
                                        objectId = "tflite",
                                        name = "Pipe Detected",
                                        label = "Confidence: ${"%.2f".format(confidence)}",
                                        waterUsage = 1000.0,
                                        createdAt = System.currentTimeMillis()
                                    )
                                )
                            } else {
                                onResult(null)
                            }
                        }

                    } catch (e: Exception) {
                        Log.e("TFLite", "Error: ${e.message}")
                        imageProxy.close()
                    }
                }

                cameraProvider.unbindAll()

                cameraProvider.bindToLifecycle(
                    ctx as LifecycleOwner,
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