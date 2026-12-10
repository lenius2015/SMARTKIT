package com.example.smartkit.feature.home

import androidx.compose.ui.graphics.Color
import com.example.smartkit.ui.theme.CalculatorBadgeBg
import com.example.smartkit.ui.theme.CurrencyBadgeBg
import com.example.smartkit.ui.theme.InternetToolsBadgeBg
import com.example.smartkit.ui.theme.QrToolsBadgeBg
import com.example.smartkit.ui.theme.TextToolsBadgeBg
import com.example.smartkit.ui.theme.UnitConverterBadgeBg

data class ToolCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val symbol: String,
    val badgeBgColor: Color,
    val route: String
)

data class HomeUiState(
    val categories: List<ToolCategory> = listOf(
        ToolCategory("calculator", "Calculator", "Basic, scientific & %", "±", CalculatorBadgeBg, "calculator"),
        ToolCategory("unit_converter", "Unit converter", "Length, weight & more", "⇄", UnitConverterBadgeBg, "unit_converter"),
        ToolCategory("currency", "Currency", "Global exchange rates", "$", CurrencyBadgeBg, "currency"),
        ToolCategory("qr_tools", "QR tools", "Create, scan & share", "Qr", QrToolsBadgeBg, "qr_tools"),
        ToolCategory("text_tools", "Text tools", "Count, clean & format", "Aa", TextToolsBadgeBg, "text_tools"),
        ToolCategory("internet_tools", "Internet tools", "Connection & speed", "↗", InternetToolsBadgeBg, "internet_tools")
    ),
    val isOfflineAvailable: Boolean = true
)
