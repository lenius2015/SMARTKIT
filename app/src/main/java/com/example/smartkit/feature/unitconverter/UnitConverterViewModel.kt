package com.example.smartkit.feature.unitconverter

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

class UnitConverterViewModel(application: Application) : AndroidViewModel(application) {

    private val historyDao: ActivityHistoryDao = AppDatabase.getDatabase(application).activityHistoryDao()
    private val engine = UnitConverterEngine()

    private val _uiState = MutableStateFlow(UnitConverterUiState())
    val uiState: StateFlow<UnitConverterUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            historyDao.getAllHistory().collect { allHistory ->
                val converterHistory = allHistory.filter { it.toolName.startsWith("Unit Converter") }
                _uiState.update { it.copy(historyList = converterHistory) }
            }
        }
        recalculate()
    }

    fun selectCategory(newCategory: UnitCategory) {
        if (_uiState.value.category == newCategory) return
        val units = UnitConverterEngine.getUnitsForCategory(newCategory)
        val defaultSource = units.getOrNull(0) ?: return
        val defaultTarget = units.getOrNull(1) ?: defaultSource

        _uiState.update {
            it.copy(
                category = newCategory,
                availableUnits = units,
                sourceUnit = defaultSource,
                targetUnit = defaultTarget,
                inputValue = "1"
            )
        }
        recalculate()
    }

    fun setSourceUnit(unit: UnitItem) {
        if (_uiState.value.sourceUnit.id == unit.id) return
        _uiState.update { it.copy(sourceUnit = unit) }
        recalculate()
    }

    fun setTargetUnit(unit: UnitItem) {
        if (_uiState.value.targetUnit.id == unit.id) return
        _uiState.update { it.copy(targetUnit = unit) }
        recalculate()
    }

    fun swapUnits() {
        val currentSource = _uiState.value.sourceUnit
        val currentTarget = _uiState.value.targetUnit

        _uiState.update {
            it.copy(
                sourceUnit = currentTarget,
                targetUnit = currentSource
            )
        }
        recalculate()
    }

    fun onInputValueChange(newInput: String) {
        // Sanitize numeric input (allow single decimal point, optional minus at start for temperature)
        val category = _uiState.value.category
        val filtered = sanitizeInput(newInput, category == UnitCategory.TEMPERATURE)

        _uiState.update { it.copy(inputValue = filtered) }
        recalculate()
    }

    fun onCharacterInput(char: String) {
        val current = _uiState.value.inputValue
        if (char == ".") {
            if (current.contains(".")) return
            val updated = if (current.isEmpty() || current == "-") current + "0." else current + "."
            onInputValueChange(updated)
            return
        }

        if (char == "±" || char == "-") {
            if (_uiState.value.category != UnitCategory.TEMPERATURE) return
            val updated = if (current.startsWith("-")) current.substring(1) else "-$current"
            onInputValueChange(updated)
            return
        }

        val updated = if (current == "0") char else current + char
        onInputValueChange(updated)
    }

    fun onDelete() {
        val current = _uiState.value.inputValue
        if (current.isNotEmpty()) {
            val updated = current.dropLast(1)
            onInputValueChange(updated)
        }
    }

    fun onClear() {
        onInputValueChange("")
    }

    fun saveCurrentConversionToHistory() {
        val state = _uiState.value
        if (state.isError || state.inputValue.isBlank()) return

        val expr = "${state.inputValue} ${state.sourceUnit.symbol}"
        val res = "${state.formattedResult} ${state.targetUnit.symbol}"

        viewModelScope.launch {
            val entity = ActivityHistoryEntity(
                toolName = "Unit Converter",
                expression = expr,
                result = res,
                timestamp = System.currentTimeMillis()
            )
            historyDao.insertHistory(entity)
        }
    }

    fun toggleHistorySheet() {
        _uiState.update { it.copy(showHistorySheet = !it.showHistorySheet) }
    }

    fun clearHistory() {
        viewModelScope.launch {
            historyDao.clearHistory()
        }
    }

    fun loadHistoryItem(item: ActivityHistoryEntity) {
        // Try to parse history expression e.g. "10 km" or "5 kg"
        val parts = item.expression.split(" ")
        if (parts.isNotEmpty()) {
            val valStr = parts[0]
            onInputValueChange(valStr)
        }
        _uiState.update { it.copy(showHistorySheet = false) }
    }

    private fun recalculate() {
        val state = _uiState.value
        val conversionRes = engine.convert(
            inputValueStr = state.inputValue,
            fromUnit = state.sourceUnit,
            toUnit = state.targetUnit
        )

        when (conversionRes) {
            is ConversionResult.Success -> {
                _uiState.update {
                    it.copy(
                        rawResultValue = conversionRes.rawValue,
                        formattedResult = conversionRes.formattedResult,
                        formulaDescription = conversionRes.formulaDescription,
                        isError = false,
                        errorMessage = null
                    )
                }
            }
            is ConversionResult.Error -> {
                _uiState.update {
                    it.copy(
                        formattedResult = "Error",
                        isError = true,
                        errorMessage = conversionRes.message
                    )
                }
            }
        }
    }

    private fun sanitizeInput(input: String, allowNegative: Boolean): String {
        var dotSeen = false
        val sb = StringBuilder()
        for ((idx, char) in input.withIndex()) {
            if (char == '-' && idx == 0 && allowNegative) {
                sb.append(char)
            } else if (char.isDigit()) {
                sb.append(char)
            } else if (char == '.' && !dotSeen) {
                dotSeen = true
                sb.append(char)
            }
        }
        return sb.toString()
    }
}
