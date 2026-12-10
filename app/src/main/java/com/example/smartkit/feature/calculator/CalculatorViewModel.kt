package com.example.smartkit.feature.calculator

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

enum class CalculatorMode { BASIC, SCIENTIFIC, PERCENTAGE }

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val historyDao: ActivityHistoryDao = AppDatabase.getDatabase(application).activityHistoryDao()
    private val engine = CalculatorEngine(isDegreeMode = true)

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            historyDao.getAllHistory().collect { allHistory ->
                val calcHistory = allHistory.filter { it.toolName.startsWith("Calculator") }
                _uiState.update { it.copy(historyList = calcHistory) }
            }
        }
    }

    fun setMode(newMode: CalculatorMode) {
        _uiState.update { it.copy(mode = newMode) }
    }

    fun toggleDegreeMode() {
        val newDeg = !_uiState.value.isDegreeMode
        engine.isDegreeMode = newDeg
        _uiState.update { it.copy(isDegreeMode = newDeg) }
        updatePreview(_uiState.value.expression)
    }

    fun onCharacterInput(char: String) {
        val currentExpr = _uiState.value.expression

        // Validate double decimals in same segment
        if (char == ".") {
            val lastNumSegment = getLastNumberSegment(currentExpr)
            if (lastNumSegment.contains(".")) return
            if (currentExpr.isEmpty() || isOperatorOrParen(currentExpr.last())) {
                val newExpr = currentExpr + "0."
                updateExpression(newExpr)
                return
            }
        }

        // Validate consecutive basic operators (replace previous operator)
        if (isBasicOperator(char) && currentExpr.isNotEmpty()) {
            val lastChar = currentExpr.trim().last().toString()
            if (isBasicOperator(lastChar) && char != "-") {
                val newExpr = currentExpr.trim().dropLast(1) + char
                updateExpression(newExpr)
                return
            }
        }

        val newExpr = currentExpr + char
        updateExpression(newExpr)
    }

    fun onDelete() {
        val currentExpr = _uiState.value.expression
        if (currentExpr.isEmpty()) return

        val functions = listOf("sin(", "cos(", "tan(", "log(", "ln(", "sqrt(")
        for (fn in functions) {
            if (currentExpr.endsWith(fn)) {
                val newExpr = currentExpr.dropLast(fn.length)
                updateExpression(newExpr)
                return
            }
        }

        val newExpr = currentExpr.dropLast(1)
        updateExpression(newExpr)
    }

    fun onClear() {
        _uiState.update {
            it.copy(
                expression = "",
                previewResult = "",
                result = "",
                isError = false,
                errorMessage = null
            )
        }
    }

    fun onAllClear() {
        onClear()
    }

    fun onEvaluate() {
        val expr = _uiState.value.expression.ifEmpty { return }
        val calcRes = engine.evaluate(expr)
        when (calcRes) {
            is CalculationResult.Success -> {
                _uiState.update {
                    it.copy(
                        result = calcRes.formattedResult,
                        previewResult = "",
                        isError = false,
                        errorMessage = null
                    )
                }
                saveToHistory(expr, calcRes.formattedResult)
            }
            is CalculationResult.Error -> {
                _uiState.update {
                    it.copy(
                        result = calcRes.message,
                        isError = true,
                        errorMessage = calcRes.message
                    )
                }
            }
        }
    }

    fun calculatePercentage(xStr: String, yStr: String) {
        val calcRes = engine.evaluate("$xStr% of $yStr")
        val resultText = when (calcRes) {
            is CalculationResult.Success -> calcRes.formattedResult
            is CalculationResult.Error -> calcRes.message
        }

        _uiState.update {
            it.copy(
                percentValueX = xStr,
                percentValueY = yStr,
                percentResult = resultText,
                isError = calcRes is CalculationResult.Error
            )
        }
        if (calcRes is CalculationResult.Success) {
            saveToHistory("$xStr% of $yStr", resultText)
        }
    }

    fun loadHistoryItem(item: ActivityHistoryEntity) {
        _uiState.update {
            it.copy(
                expression = item.expression,
                result = item.result,
                previewResult = "",
                showHistorySheet = false
            )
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

    private fun updateExpression(newExpr: String) {
        val openCount = newExpr.count { it == '(' } - newExpr.count { it == ')' }
        _uiState.update {
            it.copy(
                expression = newExpr,
                openParenthesesCount = openCount.coerceAtLeast(0),
                isError = false
            )
        }
        updatePreview(newExpr)
    }

    private fun updatePreview(expr: String) {
        if (expr.isBlank()) {
            _uiState.update { it.copy(previewResult = "") }
            return
        }
        val calcRes = engine.evaluate(expr)
        if (calcRes is CalculationResult.Success) {
            _uiState.update { it.copy(previewResult = "= ${calcRes.formattedResult}") }
        } else {
            _uiState.update { it.copy(previewResult = "") }
        }
    }

    private fun saveToHistory(expression: String, result: String) {
        viewModelScope.launch {
            val entity = ActivityHistoryEntity(
                toolName = "Calculator",
                expression = expression,
                result = result,
                timestamp = System.currentTimeMillis()
            )
            historyDao.insertHistory(entity)
        }
    }

    private fun getLastNumberSegment(expr: String): String {
        val idx = expr.indexOfLast { isOperatorOrParen(it) }
        return if (idx < 0) expr else expr.substring(idx + 1)
    }

    private fun isOperatorOrParen(c: Char): Boolean {
        return c == '+' || c == '-' || c == '×' || c == '÷' || c == '*' || c == '/' || c == '^' || c == '(' || c == ')' || c == '%'
    }

    private fun isBasicOperator(str: String): Boolean {
        return str == "+" || str == "-" || str == "×" || str == "÷" || str == "*" || str == "/" || str == "^"
    }
}
