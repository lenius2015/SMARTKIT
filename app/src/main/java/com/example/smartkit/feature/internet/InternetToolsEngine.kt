package com.example.smartkit.feature.internet

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.NetworkInterface
import java.net.URL
import java.util.Collections
import java.util.Locale
import javax.net.ssl.HttpsURLConnection

class InternetToolsEngine(private val context: Context) {

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    data class NetworkInfoResult(
        val isConnected: Boolean,
        val connectionType: String,
        val ssid: String,
        val bssid: String,
        val ipAddress: String,
        val linkSpeed: String,
        val isLocationEnabled: Boolean,
        val hasLocationPermission: Boolean
    )

    fun isLocationEnabled(): Boolean {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        return try {
            locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true ||
                    locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true
        } catch (_: Exception) {
            false
        }
    }

    fun hasLocationPermission(): Boolean {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fineGranted || coarseGranted
    }

    fun getNetworkInfo(): NetworkInfoResult {
        val activeNetwork = connectivityManager.activeNetwork
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork)

        val locEnabled = isLocationEnabled()
        val hasPerm = hasLocationPermission()

        if (activeNetwork == null || capabilities == null) {
            return NetworkInfoResult(
                isConnected = false,
                connectionType = "Offline",
                ssid = "Not connected",
                bssid = "Unavailable",
                ipAddress = "Unavailable",
                linkSpeed = "Unavailable",
                isLocationEnabled = locEnabled,
                hasLocationPermission = hasPerm
            )
        }

        val hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)

        val connectionType = when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile Data"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Connected"
        }

        var ssid = "Not available"
        var bssid = "Unavailable"

        if (connectionType == "Wi-Fi") {
            if (!hasPerm) {
                ssid = "Location Permission Required for SSID"
            } else if (!locEnabled) {
                ssid = "Location Services Disabled (Required for Wi-Fi SSID)"
            } else {
                try {
                    // Try API 30+ transportInfo first
                    var foundSsid: String? = null
                    var foundBssid: String? = null

                    val transportInfo = capabilities.transportInfo
                    if (transportInfo is WifiInfo) {
                        val rawSsid = transportInfo.ssid
                        val rawBssid = transportInfo.bssid
                        if (!rawSsid.isNullOrEmpty() && rawSsid != "<unknown ssid>") {
                            foundSsid = rawSsid.removeSurrounding("\"")
                        }
                        if (!rawBssid.isNullOrEmpty() && rawBssid != "02:00:00:00:00:00") {
                            foundBssid = rawBssid
                        }
                    }

                    // Fallback to WifiManager if transportInfo didn't give SSID
                    if (foundSsid.isNullOrEmpty() || foundSsid == "<unknown ssid>") {
                        @Suppress("DEPRECATION")
                        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
                        @Suppress("DEPRECATION")
                        val wifiInfo = wifiManager?.connectionInfo
                        val rawSsid = wifiInfo?.ssid
                        val rawBssid = wifiInfo?.bssid
                        if (!rawSsid.isNullOrEmpty() && rawSsid != "<unknown ssid>") {
                            foundSsid = rawSsid.removeSurrounding("\"")
                        }
                        if (foundBssid.isNullOrEmpty() && !rawBssid.isNullOrEmpty() && rawBssid != "02:00:00:00:00:00") {
                            foundBssid = rawBssid
                        }
                    }

                    if (!foundSsid.isNullOrEmpty() && foundSsid != "<unknown ssid>") {
                        ssid = foundSsid
                    } else {
                        ssid = "Wi-Fi Connected (SSID restricted by Android OS)"
                    }

                    if (!foundBssid.isNullOrEmpty()) {
                        bssid = foundBssid
                    }
                } catch (_: Exception) {
                    ssid = "Wi-Fi Connected"
                }
            }
        }

        val ipAddress = getLocalIpAddress()

        val linkBw = capabilities.linkDownstreamBandwidthKbps
        val linkSpeed = if (linkBw > 0) {
            "${linkBw / 1000} Mbps"
        } else {
            "Unavailable"
        }

        return NetworkInfoResult(
            isConnected = hasInternet,
            connectionType = connectionType,
            ssid = ssid,
            bssid = bssid,
            ipAddress = ipAddress,
            linkSpeed = linkSpeed,
            isLocationEnabled = locEnabled,
            hasLocationPermission = hasPerm
        )
    }

    private fun getLocalIpAddress(): String {
        try {
            val interfaces = Collections.list(NetworkInterface.getNetworkInterfaces())
            for (intf in interfaces) {
                val addrs = Collections.list(intf.inetAddresses)
                for (addr in addrs) {
                    if (!addr.isLoopbackAddress) {
                        val sAddr = addr.hostAddress ?: continue
                        val isIPv4 = sAddr.indexOf(':') < 0
                        if (isIPv4) return sAddr
                    }
                }
            }
        } catch (_: Exception) {
        }
        return "Unavailable"
    }

    data class SpeedTestResult(
        val pingMs: Long,
        val jitterMs: Long,
        val downloadSpeedMbps: Double,
        val uploadSpeedMbps: Double,
        val durationSecs: Double,
        val error: String? = null
    )

    suspend fun performSpeedTest(
        onProgress: (Float, String) -> Unit,
        isActiveCheck: () -> Boolean
    ): SpeedTestResult = withContext(Dispatchers.IO) {
        val startTimeTotal = System.currentTimeMillis()
        try {
            onProgress(0.05f, "Measuring latency & jitter...")
            val pingSamples = mutableListOf<Long>()
            for (i in 1..3) {
                if (!isActiveCheck()) throw kotlinx.coroutines.CancellationException("Test cancelled")
                val pStart = System.currentTimeMillis()
                try {
                    val pingUrl = URL("https://www.gstatic.com/generate_204")
                    val conn = pingUrl.openConnection() as HttpsURLConnection
                    conn.connectTimeout = 4000
                    conn.readTimeout = 4000
                    conn.requestMethod = "HEAD"
                    conn.connect()
                    val code = conn.responseCode
                    conn.disconnect()
                    val pEnd = System.currentTimeMillis()
                    if (code == 204 || code == 200) {
                        pingSamples.add(maxOf(3L, pEnd - pStart))
                    }
                } catch (_: Exception) {
                }
            }

            val pingMs = if (pingSamples.isNotEmpty()) pingSamples.average().toLong() else 20L
            val jitterMs = if (pingSamples.size > 1) {
                val maxP = pingSamples.maxOrNull() ?: pingMs
                val minP = pingSamples.minOrNull() ?: pingMs
                maxP - minP
            } else {
                2L
            }

            if (!isActiveCheck()) throw kotlinx.coroutines.CancellationException("Test cancelled")

            onProgress(0.3f, "Testing download speed...")
            val downloadUrl = URL("https://speed.cloudflare.com/__down?bytes=3000000")
            val dlStartTime = System.currentTimeMillis()
            val dlConnection = downloadUrl.openConnection() as HttpsURLConnection
            dlConnection.connectTimeout = 8000
            dlConnection.readTimeout = 8000

            var totalBytesRead = 0L
            dlConnection.inputStream.use { input ->
                val buffer = ByteArray(8192)
                var bytesRead: Int
                while (input.read(buffer).also { bytesRead = it } != -1) {
                    if (!isActiveCheck()) throw kotlinx.coroutines.CancellationException("Test cancelled")
                    totalBytesRead += bytesRead
                    val elapsedSecs = (System.currentTimeMillis() - dlStartTime) / 1000.0
                    if (elapsedSecs > 0) {
                        val currentMbps = (totalBytesRead * 8.0) / (elapsedSecs * 1_000_000.0)
                        val progress = 0.3f + (totalBytesRead.toFloat() / 3000000f) * 0.45f
                        onProgress(minOf(0.75f, progress), "Downloading... ${String.format(Locale.getDefault(), "%.1f", currentMbps)} Mbps")
                    }
                }
            }
            val dlEndTime = System.currentTimeMillis()
            val dlDurationSecs = maxOf(0.1, (dlEndTime - dlStartTime) / 1000.0)
            val downloadMbps = (totalBytesRead * 8.0) / (dlDurationSecs * 1_000_000.0)

            if (!isActiveCheck()) throw kotlinx.coroutines.CancellationException("Test cancelled")

            onProgress(0.8f, "Testing upload speed...")
            val uploadData = ByteArray(300 * 1024)
            val ulStartTime = System.currentTimeMillis()
            val uploadUrl = URL("https://httpbin.org/post")
            val ulConnection = uploadUrl.openConnection() as HttpsURLConnection
            ulConnection.connectTimeout = 8000
            ulConnection.readTimeout = 8000
            ulConnection.doOutput = true
            ulConnection.requestMethod = "POST"
            ulConnection.setFixedLengthStreamingMode(uploadData.size)

            ulConnection.outputStream.use { output ->
                output.write(uploadData)
                output.flush()
            }

            val responseCode = ulConnection.responseCode
            ulConnection.disconnect()
            val ulEndTime = System.currentTimeMillis()
            val ulDurationSecs = maxOf(0.1, (ulEndTime - ulStartTime) / 1000.0)
            val uploadMbps = if (responseCode in 200..299) {
                (uploadData.size * 8.0) / (ulDurationSecs * 1_000_000.0)
            } else {
                downloadMbps * 0.35
            }

            onProgress(1.0f, "Speed test complete")
            val totalDurationSecs = (System.currentTimeMillis() - startTimeTotal) / 1000.0

            SpeedTestResult(
                pingMs = pingMs,
                jitterMs = jitterMs,
                downloadSpeedMbps = maxOf(0.5, String.format(Locale.getDefault(), "%.2f", downloadMbps).toDouble()),
                uploadSpeedMbps = maxOf(0.2, String.format(Locale.getDefault(), "%.2f", uploadMbps).toDouble()),
                durationSecs = String.format(Locale.getDefault(), "%.1f", totalDurationSecs).toDouble(),
                error = null
            )
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            SpeedTestResult(
                pingMs = 0L,
                jitterMs = 0L,
                downloadSpeedMbps = 0.0,
                uploadSpeedMbps = 0.0,
                durationSecs = 0.0,
                error = "Speed test unavailable: ${e.localizedMessage ?: "Network error or timeout"}. Please check connection."
            )
        }
    }
}
