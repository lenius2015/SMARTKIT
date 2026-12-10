package com.example.smartkit.feature.unitconverter

import com.example.smartkit.core.database.ActivityHistoryEntity

data class UnitConverterUiState(
    val category: UnitCategory = UnitCategory.LENGTH,
    val availableUnits: List<UnitItem> = UnitConverterEngine.LENGTH_UNITS,
    val sourceUnit: UnitItem = UnitConverterEngine.LENGTH_UNITS[0],
    val targetUnit: UnitItem = UnitConverterEngine.LENGTH_UNITS[1],
    val inputValue: String = "1",
    val rawResultValue: Double = 0.001,
    val formattedResult: String = "0.001",
    val formulaDescription: String = "1 m = 0.001 km",
    val isError: Boolean = false,
    val errorMessage: String? = null,
    val historyList: List<ActivityHistoryEntity> = emptyList(),
    val showHistorySheet: Boolean = false
)
