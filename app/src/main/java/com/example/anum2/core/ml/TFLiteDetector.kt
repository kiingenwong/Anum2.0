package com.example.anum2.core.ml

import android.content.Context
import android.util.Log
import androidx.camera.core.ImageProxy
import com.example.anum2.core.image.imageProxyToByteBuffer
import com.example.anum2.core.model.DetectionBox
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder

class TFLiteDetector(context: Context) {

    private val interpreter: Interpreter

    init {
        val model = context.assets.open("best_float16.tflite").readBytes()

        val buffer = ByteBuffer.allocateDirect(model.size)
        buffer.order(ByteOrder.nativeOrder())
        buffer.put(model)
        buffer.rewind()

        interpreter = Interpreter(buffer)
    }

    fun detect(imageProxy: ImageProxy): List<DetectionBox> {
        return try {
            val input = imageProxyToByteBuffer(imageProxy)

            val output = Array(1) { Array(5) { FloatArray(8400) } }

            interpreter.run(input, output)

            val results = mutableListOf<DetectionBox>()
            var maxConfidence = 0f

            for (i in 0 until 8400) {
                val conf = output[0][4][i]

                if (conf > maxConfidence) maxConfidence = conf

                if (conf > 0.05f) {
                    results.add(
                        DetectionBox(
                            x = output[0][0][i],
                            y = output[0][1][i],
                            w = output[0][2][i],
                            h = output[0][3][i],
                            confidence = conf
                        )
                    )
                }
            }

            Log.d("TFLite", "Detections: ${results.size}, Max confidence: $maxConfidence")

            nms(results)

        } catch (e: Exception) {
            Log.e("TFLite", "Error: ${e.message}")
            emptyList()
        }
    }

    fun iou(a: DetectionBox, b: DetectionBox): Float {
        val x1 = maxOf(a.x, b.x)
        val y1 = maxOf(a.y, b.y)
        val x2 = minOf(a.x + a.w, b.x + b.w)
        val y2 = minOf(a.y + a.h, b.y + b.h)

        val interArea = maxOf(0f, x2 - x1) * maxOf(0f, y2 - y1)

        val areaA = a.w * a.h
        val areaB = b.w * b.h

        return interArea / (areaA + areaB - interArea)
    }

    fun nms(boxes: List<DetectionBox>, iouThreshold: Float = 0.5f): List<DetectionBox> {

        val sorted = boxes.sortedByDescending { it.confidence }.toMutableList()
        val selected = mutableListOf<DetectionBox>()

        while (sorted.isNotEmpty()) {
            val first = sorted.removeAt(0)
            selected.add(first)

            val iterator = sorted.iterator()
            while (iterator.hasNext()) {
                val box = iterator.next()
                if (iou(first, box) > iouThreshold) {
                    iterator.remove()
                }
            }
        }

        return selected
    }
}