package com.example.anum2.ui.screens.scanner.ml

import android.media.Image
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.objects.ObjectDetection
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions

class ObjectDetectorHelper {

    private val options = ObjectDetectorOptions.Builder()
        .setDetectorMode(ObjectDetectorOptions.STREAM_MODE)
        .enableClassification()
        .enableMultipleObjects()
        .build()

    private val detector = ObjectDetection.getClient(options)

    fun detect(
        mediaImage: Image,
        rotation: Int,
        onResult: (String?) -> Unit
    ) {

        val image = InputImage.fromMediaImage(mediaImage, rotation)

        detector.process(image)
            .addOnSuccessListener { objects ->

                Log.d("MLKIT_RAW", "Objects size = ${objects.size}")

                val label = objects.firstOrNull()
                    ?.labels
                    ?.firstOrNull()
                    ?.text

                onResult(label)
            }
            .addOnFailureListener {

                Log.e("MLKIT_RAW", "Detection failed", it)

                onResult(null)
            }
    }
}