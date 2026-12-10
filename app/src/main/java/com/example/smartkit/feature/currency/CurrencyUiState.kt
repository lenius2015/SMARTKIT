package com.example.smartkit.feature.currency

import com.example.smartkit.core.database.ActivityHistoryEntity

data class CurrencyUiState(
    val sourceCurrency: CurrencyItem = CurrencyData.USD,
    val targetCurrency: CurrencyItem = CurrencyData.TZS,
    val sourceAmountInput: String = "100",
    val convertedAmount: String = "",
    val rawConvertedValue: Double = 0.0,
    val rateText: String = "",
    val inverseRateText: String = "",
    val lastUpdateFormatted: String = "",
    val isLoading: Boolean = false,
    val isOffline: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val ratesMap: Map<String, Double> = emptyMap(),
    val availableCurrencies: List<CurrencyItem> = CurrencyData.defaultCurrencies,
    val historyList: List<ActivityHistoryEntity> = emptyList()
)
