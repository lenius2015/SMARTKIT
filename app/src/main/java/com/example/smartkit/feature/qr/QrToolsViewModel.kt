package com.example.smartkit.feature.qr

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.io.File
import java.io.FileOutputStream

data class QrToolsUiState(
    val selectedTab: Int = 0, // 0 = Generate, 1 = Scan
    val inputType: QrInputType = QrInputType.TEXT,
    val textInput: String = "",
    val urlInput: String = "https://",
    val wifiSsid: String = "",
    val wifiPassword: String = "",
    val wifiSecurity: WifiSecurityType = WifiSecurityType.WPA,
    val generatedBitmap: Bitmap? = null,
    val scannedResult: String? = null,
    val isCopied: Boolean = false,
    val saveMessage: String? = null
)

class QrToolsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(QrToolsUiState())
    val uiState: StateFlow<QrToolsUiState> = _uiState.asStateFlow()

    init {
        updateGeneratedCode()
    }

    fun setSelectedTab(tab: Int) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun setInputType(type: QrInputType) {
        _uiState.update { it.copy(inputType = type) }
        updateGeneratedCode()
    }

    fun setTextInput(text: String) {
        _uiState.update { it.copy(textInput = text) }
        updateGeneratedCode()
    }

    fun setUrlInput(url: String) {
        _uiState.update { it.copy(urlInput = url) }
        updateGeneratedCode()
    }

    fun setWifiSsid(ssid: String) {
        _uiState.update { it.copy(wifiSsid = ssid) }
        updateGeneratedCode()
    }

    fun setWifiPassword(pass: String) {
        _uiState.update { it.copy(wifiPassword = pass) }
        updateGeneratedCode()
    }

    fun setWifiSecurity(sec: WifiSecurityType) {
        _uiState.update { it.copy(wifiSecurity = sec) }
        updateGeneratedCode()
    }

    fun setScannedResult(result: String?) {
        _uiState.update { it.copy(scannedResult = result, isCopied = false) }
    }

    fun setCopied(copied: Boolean) {
        _uiState.update { it.copy(isCopied = copied) }
    }

    fun setSaveMessage(msg: String?) {
        _uiState.update { it.copy(saveMessage = msg) }
    }

    fun updateGeneratedCode() {
        val state = _uiState.value
        val content = when (state.inputType) {
            QrInputType.TEXT -> state.textInput
            QrInputType.URL -> state.urlInput
            QrInputType.WIFI -> {
                if (state.wifiSsid.isBlank()) ""
                else QrCodeEngine.formatWifiString(state.wifiSsid, state.wifiPassword, state.wifiSecurity)
            }
        }
        val bitmap = if (content.isNotBlank()) QrCodeEngine.generateQrCode(content) else null
        _uiState.update { it.copy(generatedBitmap = bitmap) }
    }

    fun saveQrCode(context: Context): Uri? {
        val bitmap = _uiState.value.generatedBitmap ?: return null
        try {
            val imagesDir = File(context.getExternalFilesDir(null), "QrCodes")
            if (!imagesDir.exists()) imagesDir.mkdirs()
            val file = File(imagesDir, "QR_${System.currentTimeMillis()}.png")
            val fos = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
            fos.flush()
            fos.close()
            _uiState.update { it.copy(saveMessage = "Saved to ${file.absolutePath}") }
            return Uri.fromFile(file)
        } catch (e: Exception) {
            e.printStackTrace()
            _uiState.update { it.copy(saveMessage = "Failed to save: ${e.localizedMessage}") }
            return null
        }
    }
}
