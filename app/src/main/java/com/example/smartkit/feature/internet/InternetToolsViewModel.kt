package com.example.smartkit.feature.internet

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InternetToolsViewModel(application: Application) : AndroidViewModel(application) {

    private val engine = InternetToolsEngine(application)
    private val connectivityManager =
        application.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _uiState = MutableStateFlow(InternetToolsUiState())
    val uiState: StateFlow<InternetToolsUiState> = _uiState.asStateFlow()

    private var speedTestJob: Job? = null

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            refreshNetworkInfo()
        }

        override fun onLost(network: Network) {
            refreshNetworkInfo()
        }

        override fun onCapabilitiesChanged(network: Network, networkCapabilities: android.net.NetworkCapabilities) {
            refreshNetworkInfo()
        }
    }

    init {
        try {
            connectivityManager.registerDefaultNetworkCallback(networkCallback)
        } catch (_: Exception) {
        }
        refreshNetworkInfo()
    }

    fun refreshNetworkInfo() {
        val info = engine.getNetworkInfo()
        _uiState.update { currentState ->
            val autoSsid = info.ssid
            val newSsidInput = if (currentState.ssidInput.isBlank() || currentState.ssidInput == currentState.detectedSsid) {
                if (!autoSsid.contains("Required") && !autoSsid.contains("Disabled") && !autoSsid.contains("restricted")) {
                    autoSsid
                } else {
                    currentState.ssidInput
                }
            } else {
                currentState.ssidInput
            }

            currentState.copy(
                isConnected = info.isConnected,
                connectionType = info.connectionType,
                detectedSsid = autoSsid,
                ssidInput = newSsidInput,
                bssid = info.bssid,
                ipAddress = info.ipAddress,
                linkSpeed = info.linkSpeed,
                isLocationEnabled = info.isLocationEnabled,
                hasLocationPermission = info.hasLocationPermission
            )
        }
    }

    fun updateSsidInput(ssid: String) {
        _uiState.update { it.copy(ssidInput = ssid) }
    }

    fun updateWifiPassword(password: String) {
        _uiState.update { it.copy(wifiPasswordInput = password) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun startSpeedTest() {
        if (_uiState.value.isTesting) return

        speedTestJob?.cancel()
        speedTestJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isTesting = true,
                    testProgress = 0f,
                    testStepMessage = "Initializing speed test...",
                    errorMessage = null
                )
            }

            val result = engine.performSpeedTest(
                onProgress = { progress, msg ->
                    _uiState.update {
                        it.copy(
                            testProgress = progress,
                            testStepMessage = msg
                        )
                    }
                },
                isActiveCheck = { coroutineContext.isActive }
            )

            val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            val formattedTime = timeFormatter.format(Date())

            _uiState.update {
                it.copy(
                    isTesting = false,
                    testProgress = 1f,
                    pingMs = if (result.error == null) result.pingMs else it.pingMs,
                    jitterMs = if (result.error == null) result.jitterMs else it.jitterMs,
                    downloadSpeedMbps = if (result.error == null) result.downloadSpeedMbps else it.downloadSpeedMbps,
                    uploadSpeedMbps = if (result.error == null) result.uploadSpeedMbps else it.uploadSpeedMbps,
                    testDurationSecs = if (result.error == null) result.durationSecs else it.testDurationSecs,
                    errorMessage = result.error,
                    lastTestedTime = formattedTime
                )
            }
        }
    }

    fun cancelSpeedTest() {
        speedTestJob?.cancel()
        _uiState.update {
            it.copy(
                isTesting = false,
                testStepMessage = "Test cancelled by user",
                errorMessage = "Speed test was cancelled."
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        speedTestJob?.cancel()
        try {
            connectivityManager.unregisterNetworkCallback(networkCallback)
        } catch (_: Exception) {
        }
    }
}
