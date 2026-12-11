package com.example.smartkit.feature.internet

data class InternetToolsUiState(
    val isConnected: Boolean = true,
    val connectionType: String = "Unknown",
    val detectedSsid: String = "Not available",
    val ssidInput: String = "",
    val bssid: String = "Unavailable",
    val ipAddress: String = "Unavailable",
    val linkSpeed: String = "Unavailable",
    val wifiPasswordInput: String = "",
    val isPasswordVisible: Boolean = false,
    val isLocationEnabled: Boolean = true,
    val hasLocationPermission: Boolean = true,
    val pingMs: Long = 0L,
    val jitterMs: Long = 0L,
    val downloadSpeedMbps: Double = 0.0,
    val uploadSpeedMbps: Double = 0.0,
    val testDurationSecs: Double = 0.0,
    val isTesting: Boolean = false,
    val testProgress: Float = 0f,
    val testStepMessage: String = "",
    val errorMessage: String? = null,
    val lastTestedTime: String? = null
)
