package com.example.smartkit.feature.texttools

data class TextToolsUiState(
    val input: String = "",
    val wordCount: Int = 0,
    val charCount: Int = 0,
    val charCountNoSpaces: Int = 0,
    val uppercaseResult: String = "",
    val lowercaseResult: String = "",
    val noExtraSpacesResult: String = "",
    val feedbackMessage: String? = null
)
