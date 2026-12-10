package com.example.smartkit.feature.texttools

object TextToolsEngine {
    fun countWords(text: String): Int {
        if (text.isBlank()) return 0
        return text.trim().split(Regex("\\s+")).size
    }

    fun countCharacters(text: String): Int {
        return text.length
    }

    fun countCharactersNoSpaces(text: String): Int {
        return text.filter { !it.isWhitespace() }.length
    }

    fun toUppercase(text: String): String {
        return text.uppercase()
    }

    fun toLowercase(text: String): String {
        return text.lowercase()
    }

    fun removeExtraSpaces(text: String): String {
        if (text.isBlank()) return ""
        return text.trim().replace(Regex("\\s+"), " ")
    }
}
