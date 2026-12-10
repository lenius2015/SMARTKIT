package com.example.smartkit.feature.currency

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

sealed class RateResult {
    data class Success(
        val rates: Map<String, Double>,
        val lastUpdateMillis: Long,
        val lastUpdateFormatted: String,
        val isCached: Boolean,
        val statusMessage: String? = null
    ) : RateResult()

    data class Error(
        val cachedRates: Map<String, Double>?,
        val lastUpdateMillis: Long?,
        val lastUpdateFormatted: String?,
        val errorMessage: String
    ) : RateResult()
}

class ExchangeRateRepository(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("smartkit_currency_rates", Context.MODE_PRIVATE)

    companion object {
        private const val PRIMARY_API_URL = "https://open.er-api.com/v6/latest/USD"
        private const val FALLBACK_API_URL = "https://api.exchangerate-api.com/v4/latest/USD"

        private const val KEY_RATES_JSON = "rates_json"
        private const val KEY_LAST_UPDATE_MILLIS = "last_update_millis"
        private const val KEY_LAST_UPDATE_FORMATTED = "last_update_formatted"
    }

    suspend fun getRates(forceRefresh: Boolean = false): RateResult = withContext(Dispatchers.IO) {
        // Try fetching live rates first unless offline
        try {
            val liveResult = fetchFromApi(PRIMARY_API_URL) ?: fetchFromApi(FALLBACK_API_URL)
            if (liveResult != null) {
                // Save to cache
                saveRatesToCache(liveResult.rates, liveResult.lastUpdateMillis, liveResult.lastUpdateFormatted)
                return@withContext RateResult.Success(
                    rates = liveResult.rates,
                    lastUpdateMillis = liveResult.lastUpdateMillis,
                    lastUpdateFormatted = liveResult.lastUpdateFormatted,
                    isCached = false,
                    statusMessage = "Live exchange rates updated"
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Network failed or returned null -> Fall back to local cache
        val cached = loadRatesFromCache()
        if (cached != null) {
            return@withContext RateResult.Success(
                rates = cached.rates,
                lastUpdateMillis = cached.lastUpdateMillis,
                lastUpdateFormatted = cached.lastUpdateFormatted,
                isCached = true,
                statusMessage = "Offline mode: Showing rates cached on ${cached.lastUpdateFormatted}"
            )
        }

        // Fallback default rates if cache is also empty/unavailable
        val defaultRates = mapOf(
            "USD" to 1.0,
            "TZS" to 2600.0,
            "EUR" to 0.92,
            "GBP" to 0.79,
            "KES" to 129.0,
            "ZAR" to 18.2,
            "JPY" to 152.0,
            "CAD" to 1.38,
            "AUD" to 1.52,
            "CHF" to 0.88,
            "INR" to 83.2,
            "CNY" to 7.25
        )
        val defaultTimestamp = System.currentTimeMillis()
        val defaultFormatted = formatTimestamp(defaultTimestamp)
        return@withContext RateResult.Success(
            rates = defaultRates,
            lastUpdateMillis = defaultTimestamp,
            lastUpdateFormatted = defaultFormatted,
            isCached = true,
            statusMessage = "Offline mode: Using default fallback rates"
        )
    }

    private fun fetchFromApi(urlString: String): LiveRateData? {
        var connection: HttpURLConnection? = null
        return try {
            val url = URL(urlString)
            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 8000
            connection.readTimeout = 8000
            connection.setRequestProperty("Accept", "application/json")

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val response = StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    response.append(line)
                }
                reader.close()
                parseRatesJson(response.toString())
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            connection?.disconnect()
        }
    }

    private fun parseRatesJson(jsonString: String): LiveRateData? {
        return try {
            val root = JSONObject(jsonString)
            val ratesObj = root.optJSONObject("rates") ?: return null

            val ratesMap = mutableMapOf<String, Double>()
            val keys = ratesObj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val rate = ratesObj.optDouble(key, -1.0)
                if (rate > 0) {
                    ratesMap[key] = rate
                }
            }

            var updateMillis = System.currentTimeMillis()
            if (root.has("time_last_update_unix")) {
                val unixSec = root.optLong("time_last_update_unix", 0)
                if (unixSec > 0) {
                    updateMillis = unixSec * 1000
                }
            }

            val formattedDate = formatTimestamp(updateMillis)
            LiveRateData(ratesMap, updateMillis, formattedDate)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun saveRatesToCache(rates: Map<String, Double>, timestamp: Long, formattedDate: String) {
        val json = JSONObject(rates as Map<*, *>).toString()
        prefs.edit()
            .putString(KEY_RATES_JSON, json)
            .putLong(KEY_LAST_UPDATE_MILLIS, timestamp)
            .putString(KEY_LAST_UPDATE_FORMATTED, formattedDate)
            .apply()
    }

    private fun loadRatesFromCache(): LiveRateData? {
        val jsonString = prefs.getString(KEY_RATES_JSON, null) ?: return null
        val timestamp = prefs.getLong(KEY_LAST_UPDATE_MILLIS, 0)
        val formattedDate = prefs.getString(KEY_LAST_UPDATE_FORMATTED, null) ?: formatTimestamp(timestamp)

        return try {
            val root = JSONObject(jsonString)
            val ratesMap = mutableMapOf<String, Double>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val rate = root.optDouble(key, -1.0)
                if (rate > 0) {
                    ratesMap[key] = rate
                }
            }
            if (ratesMap.isEmpty()) null else LiveRateData(ratesMap, timestamp, formattedDate)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun formatTimestamp(millis: Long): String {
        if (millis <= 0) return "Unknown"
        val sdf = SimpleDateFormat("MMM d, yyyy, HH:mm", Locale.getDefault())
        sdf.timeZone = TimeZone.getDefault()
        return sdf.format(Date(millis))
    }

    private data class LiveRateData(
        val rates: Map<String, Double>,
        val lastUpdateMillis: Long,
        val lastUpdateFormatted: String
    )
}
