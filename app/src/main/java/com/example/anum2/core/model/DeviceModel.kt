package com.example.anum2.core.model

// One water device/meter as stored in Firebase under devices/{companyCode}/{deviceId}.
// Defaults are here so Firebase can deserialize it even when some fields are missing.
data class DeviceModel(
    val flowRate: Float = 0f,        // live flow rate coming from the Arduino sensor
    val totalLitres: Float = 0f,     // running total volume measured
    val dailyUsage: Float = 0f,
    val online: Boolean = true,      // used by the (planned) leak detection feature
    val id: String = "",
    val name: String = "",
    val latitude: Double = 0.0,      // map pin location
    val longitude: Double = 0.0
)
