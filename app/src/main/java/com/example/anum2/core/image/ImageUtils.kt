package com.example.anum2.core.image

import android.graphics.*
import androidx.camera.core.ImageProxy
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

// Convert YUV → Bitmap + FIX ROTATION
fun imageProxyToBitmap(image: ImageProxy): Bitmap {
    val yBuffer = image.planes[0].buffer
    val uBuffer = image.planes[1].buffer
    val vBuffer = image.planes[2].buffer

    val ySize = yBuffer.remaining()
    val uSize = uBuffer.remaining()
    val vSize = vBuffer.remaining()

    val nv21 = ByteArray(ySize + uSize + vSize)

    yBuffer.get(nv21, 0, ySize)
    vBuffer.get(nv21, ySize, vSize)
    uBuffer.get(nv21, ySize + vSize, uSize)

    val yuvImage = YuvImage(nv21, ImageFormat.NV21, image.width, image.height, null)

    val out = ByteArrayOutputStream()
    yuvImage.compressToJpeg(Rect(0, 0, image.width, image.height), 100, out)
    val bytes = out.toByteArray()

    var bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)

    // 🔥 FIX ROTATION
    val rotation = image.imageInfo.rotationDegrees
    val matrix = Matrix().apply { postRotate(rotation.toFloat()) }

    bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)

    return bitmap
}

// 🔥 KEEP ASPECT RATIO (NO STRETCH)
fun resizeAndCrop(bitmap: Bitmap, size: Int = 640): Bitmap {
    val scale = maxOf(
        size.toFloat() / bitmap.width,
        size.toFloat() / bitmap.height
    )

    val newW = (bitmap.width * scale).toInt()
    val newH = (bitmap.height * scale).toInt()

    val scaled = Bitmap.createScaledBitmap(bitmap, newW, newH, true)

    val x = (newW - size) / 2
    val y = (newH - size) / 2

    return Bitmap.createBitmap(scaled, x, y, size, size)
}

// Bitmap → ByteBuffer (RGB normalized)
fun bitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
    val inputSize = 640
    val cropped = resizeAndCrop(bitmap, inputSize)

    val buffer = ByteBuffer.allocateDirect(1 * inputSize * inputSize * 3 * 4)
    buffer.order(ByteOrder.nativeOrder())

    val pixels = IntArray(inputSize * inputSize)
    cropped.getPixels(pixels, 0, inputSize, 0, 0, inputSize, inputSize)

    for (pixel in pixels) {
        val r = ((pixel shr 16) and 0xFF) / 255f
        val g = ((pixel shr 8) and 0xFF) / 255f
        val b = (pixel and 0xFF) / 255f

        buffer.putFloat(r)
        buffer.putFloat(g)
        buffer.putFloat(b)
    }

    buffer.rewind()
    return buffer
}

fun imageProxyToByteBuffer(image: ImageProxy): ByteBuffer {
    val bitmap = imageProxyToBitmap(image)
    return bitmapToByteBuffer(bitmap)
}