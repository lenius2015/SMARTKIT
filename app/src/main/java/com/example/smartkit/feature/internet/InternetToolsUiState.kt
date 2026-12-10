package com.example.smartkit.feature.internet

data class InternetToolsUiState(
    val isConnected: Boolean = true,
    val connectionType: String = "Unknown",
    val ssid: String = "Not available",
    val ipAddress: String = "Unavailable",
    val linkSpeed: String = "Unavailable",
    val pingMs: Long = 0L,
    val downloadSpeedMbps: Double = 0.0,
    val uploadSpeedMbps: Double = 0.0,
    val isTesting: Boolean = false,
    val testProgress: Float = 0f,
    val testStepMessage: String = "",
    val errorMessage: String? = null,
    val lastTestedTime: String? = null
)
