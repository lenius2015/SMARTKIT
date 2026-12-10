package com.example.smartkit.feature.calculator

import com.example.smartkit.core.database.ActivityHistoryEntity

data class CalculatorUiState(
    val mode: CalculatorMode = CalculatorMode.BASIC,
    val expression: String = "",
    val previewResult: String = "",
    val result: String = "",
    val isError: Boolean = false,
    val errorMessage: String? = null,
    val isDegreeMode: Boolean = true,
    val openParenthesesCount: Int = 0,
    val historyList: List<ActivityHistoryEntity> = emptyList(),
    val showHistorySheet: Boolean = false,
    val percentValueX: String = "50",
    val percentValueY: String = "200",
    val percentResult: String = "100"
)
