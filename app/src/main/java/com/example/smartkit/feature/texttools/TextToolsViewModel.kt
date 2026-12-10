package com.example.smartkit.feature.texttools

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class TextToolsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(TextToolsUiState())
    val uiState: StateFlow<TextToolsUiState> = _uiState.asStateFlow()

    fun updateInput(newInput: String) {
        val words = TextToolsEngine.countWords(newInput)
        val chars = TextToolsEngine.countCharacters(newInput)
        val charsNoSpaces = TextToolsEngine.countCharactersNoSpaces(newInput)
        val upper = TextToolsEngine.toUppercase(newInput)
        val lower = TextToolsEngine.toLowercase(newInput)
        val noSpaces = TextToolsEngine.removeExtraSpaces(newInput)

        _uiState.update {
            it.copy(
                input = newInput,
                wordCount = words,
                charCount = chars,
                charCountNoSpaces = charsNoSpaces,
                uppercaseResult = upper,
                lowercaseResult = lower,
                noExtraSpacesResult = noSpaces
            )
        }
    }

    fun clearText() {
        updateInput("")
        _uiState.update { it.copy(feedbackMessage = "Text cleared") }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}
