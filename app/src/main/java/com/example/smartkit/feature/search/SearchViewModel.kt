package com.example.smartkit.feature.search

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SearchResult(
    val title: String,
    val description: String,
    val symbol: String,
    val route: String
)

class SearchViewModel : ViewModel() {
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val allTools = listOf(
        SearchResult("Calculator", "Basic, scientific & percentage calculations", "±", "calculator"),
        SearchResult("Scientific calculator", "Trigonometric, logarithmic & advanced math", "sin", "calculator"),
        SearchResult("Percentage calculator", "Find percentages and proportions easily", "%", "calculator"),
        SearchResult("Unit converter", "Length, weight, temperature, area & volume", "⇄", "unit_converter"),
        SearchResult("Currency converter", "Convert amounts between global currencies", "$", "currency"),
        SearchResult("QR tools", "Create, scan & share QR and Wi-Fi codes", "☵", "qr_tools"),
        SearchResult("Internet tools", "Check connectivity, network info & speed test", "↗", "internet_tools"),
        SearchResult("Text tools", "Count words, clean text, uppercase & lowercase", "Aa", "text_tools"),
        SearchResult("Favorites", "Your starred and most used utilities", "★", "favorites"),
        SearchResult("History", "Recent calculations and activities log", "↻", "history"),
        SearchResult("Settings", "App theme, preferences and offline settings", "⚙", "settings")
    )

    private val _results = MutableStateFlow(allTools)
    val results: StateFlow<List<SearchResult>> = _results.asStateFlow()

    fun updateQuery(newQuery: String) {
        _query.value = newQuery
        _results.value = if (newQuery.isBlank()) {
            allTools
        } else {
            allTools.filter {
                it.title.contains(newQuery, ignoreCase = true) ||
                        it.description.contains(newQuery, ignoreCase = true)
            }
        }
    }

    fun clearQuery() {
        updateQuery("")
    }
}
