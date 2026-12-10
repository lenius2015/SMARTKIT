package com.example.smartkit.feature.currency

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartkit.core.database.ActivityHistoryDao
import com.example.smartkit.core.database.ActivityHistoryEntity
import com.example.smartkit.core.database.AppDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CurrencyViewModel(application: Application) : AndroidViewModel(application) {

    private val historyDao: ActivityHistoryDao = AppDatabase.getDatabase(application).activityHistoryDao()
    private val repository = ExchangeRateRepository(application)
    private val engine = CurrencyEngine()

    private val _uiState = MutableStateFlow(CurrencyUiState())
    val uiState: StateFlow<CurrencyUiState> = _uiState.asStateFlow()

    init {
        // Observe conversion history
        viewModelScope.launch {
            historyDao.getAllHistory().collect { allHistory ->
                val currencyHistory = allHistory.filter { it.toolName.startsWith("Currency") }
                _uiState.update { it.copy(historyList = currencyHistory) }
            }
        }

        // Fetch rates on startup
        loadExchangeRates(forceRefresh = false)
    }

    fun loadExchangeRates(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = repository.getRates(forceRefresh)) {
                is RateResult.Success -> {
                    val availableCurrencies = CurrencyData.getAllSupportedCurrencies(result.rates.keys)
                    _uiState.update {
                        it.copy(
                            ratesMap = result.rates,
                            availableCurrencies = availableCurrencies,
                            lastUpdateFormatted = result.lastUpdateFormatted,
                            isLoading = false,
                            isOffline = result.isCached,
                            statusMessage = result.statusMessage,
                            errorMessage = null
                        )
                    }
                    recalculate()
                }
                is RateResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.errorMessage
                        )
                    }
                }
            }
        }
    }

    fun onSourceAmountChange(newInput: String) {
        val sanitized = engine.sanitizeInput(newInput)
        _uiState.update { it.copy(sourceAmountInput = sanitized) }
        recalculate()
    }

    fun onSourceCurrencySelect(currency: CurrencyItem) {
        if (_uiState.value.sourceCurrency.code == currency.code) return
        _uiState.update { it.copy(sourceCurrency = currency) }
        recalculate()
    }

    fun onTargetCurrencySelect(currency: CurrencyItem) {
        if (_uiState.value.targetCurrency.code == currency.code) return
        _uiState.update { it.copy(targetCurrency = currency) }
        recalculate()
    }

    fun swapCurrencies() {
        val currentSource = _uiState.value.sourceCurrency
        val currentTarget = _uiState.value.targetCurrency
        _uiState.update {
            it.copy(
                sourceCurrency = currentTarget,
                targetCurrency = currentSource
            )
        }
        recalculate()
    }

    fun setQuickAmount(amount: String) {
        onSourceAmountChange(amount)
    }

    fun saveConversionToHistory() {
        val currentState = _uiState.value
        val amountStr = currentState.sourceAmountInput.ifEmpty { "0" }
        if (currentState.convertedAmount.isEmpty() || amountStr == "0") return

        val expression = "$amountStr ${currentState.sourceCurrency.code}"
        val resultStr = "${currentState.convertedAmount} ${currentState.targetCurrency.code}"

        viewModelScope.launch {
            historyDao.insertHistory(
                ActivityHistoryEntity(
                    toolName = "Currency Converter",
                    expression = expression,
                    result = resultStr,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    private fun recalculate() {
        val currentState = _uiState.value
        if (currentState.ratesMap.isEmpty()) return

        val result = engine.convert(
            amountStr = currentState.sourceAmountInput,
            sourceCurrency = currentState.sourceCurrency,
            targetCurrency = currentState.targetCurrency,
            ratesMap = currentState.ratesMap
        )

        _uiState.update {
            it.copy(
                convertedAmount = result.formattedResult,
                rawConvertedValue = result.rawResult,
                rateText = result.rateText,
                inverseRateText = result.inverseRateText
            )
        }
    }
}
