package com.example.anum2.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object HomeScreen

@Serializable
data class WaterScanner(val model: String)

@Serializable
object WaterMap

@Serializable
object WaterMeter