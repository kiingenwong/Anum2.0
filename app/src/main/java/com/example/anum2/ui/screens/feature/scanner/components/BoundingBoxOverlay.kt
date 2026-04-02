package com.example.anum2.feature.scanner.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.anum2.core.model.DetectionBox

@Composable
fun BoundingBoxOverlay(
    boxes: List<DetectionBox>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {

        val canvasWidth = size.width
        val canvasHeight = size.height

        for (box in boxes) {

            // Convert from center → rectangle
            val left = (box.x - box.w / 2f) * canvasWidth
            val top = (box.y - box.h / 2f) * canvasHeight
            val right = (box.x + box.w / 2f) * canvasWidth
            val bottom = (box.y + box.h / 2f) * canvasHeight

            drawRect(
                color = Color.Red,
                topLeft = Offset(left, top),
                size = Size(
                    width = right - left,
                    height = bottom - top
                ),
                style = Stroke(width = 4f)
            )
        }
    }
}