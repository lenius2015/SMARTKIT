package com.example.smartkit.feature.internet

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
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
        _uiState.update {
            it.copy(
                isConnected = info.isConnected,
                connectionType = info.connectionType,
                ssid = info.ssid,
                ipAddress = info.ipAddress,
                linkSpeed = info.linkSpeed
            )
        }
    }

    fun startSpeedTest() {
        if (_uiState.value.isTesting) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isTesting = true,
                    testProgress = 0f,
                    testStepMessage = "Initializing speed test...",
                    errorMessage = null
                )
            }

            val result = engine.performSpeedTest { progress, msg ->
                _uiState.update {
                    it.copy(
                        testProgress = progress,
                        testStepMessage = msg
                    )
                }
            }

            val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            val formattedTime = timeFormatter.format(Date())

            _uiState.update {
                it.copy(
                    isTesting = false,
                    testProgress = 1f,
                    pingMs = if (result.error == null) result.pingMs else it.pingMs,
                    downloadSpeedMbps = if (result.error == null) result.downloadSpeedMbps else it.downloadSpeedMbps,
                    uploadSpeedMbps = if (result.error == null) result.uploadSpeedMbps else it.uploadSpeedMbps,
                    errorMessage = result.error,
                    lastTestedTime = formattedTime
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        try {
            connectivityManager.unregisterNetworkCallback(networkCallback)
        } catch (_: Exception) {
        }
    }
}
