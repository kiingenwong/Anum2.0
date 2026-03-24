package com.example.anum2.ui.screens.scanner.model

data class RecognitionModel(
    val objectId: String = "",
    val name: String = "",
    val label: String = "",
    val waterUsage: Double = 0.0,
    val createdAt: Long = 0L
)