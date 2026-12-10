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
        SearchResult("Unit converter", "Length, weight, temperature, area & volume", "⇄", "unit_converter"),
        SearchResult("Currency converter", "Convert amounts between currencies", "$", "currency"),
        SearchResult("QR tools", "Create, scan & share QR and Wi-Fi codes", "☵", "qr_tools"),
        SearchResult("Internet tools", "Check connectivity, network info & speed test", "↗", "internet_tools"),
        SearchResult("Uppercase", "Convert text to capital letters", "Aa", "text_tools"),
        SearchResult("Lowercase", "Convert text to lowercase", "aa", "text_tools"),
        SearchResult("Percentage", "Find a percentage of any number", "%", "calculator")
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
