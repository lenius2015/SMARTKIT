package com.example.smartkit.ui.screens.favorites

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import com.example.smartkit.ui.theme.IconBgCalculator
import com.example.smartkit.ui.theme.IconBgCurrency
import com.example.smartkit.ui.theme.IconBgInternetTools
import com.example.smartkit.ui.theme.IconBgQrTools
import com.example.smartkit.ui.theme.IconBgTextTools
import com.example.smartkit.ui.theme.IconBgUnitConverter

data class FavoriteTool(
    val id: String,
    val title: String,
    val subtitle: String,
    val iconSymbol: String,
    val iconBgColor: Color,
    val route: String
)

object ToolCatalog {
    val allTools = listOf(
        FavoriteTool("calculator", "Calculator", "Basic, scientific & %", "±", IconBgCalculator, "calculator"),
        FavoriteTool("unit_converter", "Unit converter", "Length, weight & more", "⇄", IconBgUnitConverter, "unit_converter"),
        FavoriteTool("currency", "Currency", "Global exchange rates", "$", IconBgCurrency, "currency"),
        FavoriteTool("qr_tools", "QR tools", "Create, scan & share", "☵", IconBgQrTools, "qr_tools"),
        FavoriteTool("text_tools", "Text tools", "Count, clean & format", "Aa", IconBgTextTools, "text_tools"),
        FavoriteTool("internet_tools", "Internet tools", "Connection & speed", "↗", IconBgInternetTools, "internet_tools")
    )
}

class FavoritesViewModel : ViewModel() {
    // Shared singleton/static set or ViewModel state so favorites persist during session
    companion object {
        private val _favoriteIds = MutableStateFlow(setOf<String>("calculator", "currency")) // Default pre-starred or empty
        val favoriteIdsState: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

        fun toggleFavorite(toolId: String) {
            _favoriteIds.update { current ->
                if (current.contains(toolId)) current - toolId else current + toolId
            }
        }
    }

    val favoriteIds: StateFlow<Set<String>> = favoriteIdsState

    fun toggle(toolId: String) {
        toggleFavorite(toolId)
    }
}
