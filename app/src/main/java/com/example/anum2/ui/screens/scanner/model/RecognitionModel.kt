package com.example.anum2.ui.screens.scanner.model

data class RecognitionModel(
    val objectID: String = "",
    val name: String = "",
    val waterUsage: Double = 0.0,
    val createdAt: Long = 0L,
    val timePerUse: String,
    val cost: Double
)