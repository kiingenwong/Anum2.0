package com.example.anum2.core.model

data class DetectionBox(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val confidence: Float
)