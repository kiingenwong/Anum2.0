package com.example.anum2.core.model

data class DeviceModel(
    val flowRate: Float = 0f,
    val totalLitres: Float = 0f,
    val dailyUsage: Float = 0f,
    val peakFlow: Float = 0f,
    val online: Boolean = true,
    val id: String = "",
    val name: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
)
