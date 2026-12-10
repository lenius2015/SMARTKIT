package com.example.smartkit.feature.currency

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

data class CurrencyConversionResult(
    val rawResult: Double,
    val formattedResult: String,
    val rateText: String,
    val inverseRateText: String
)

class CurrencyEngine {

    fun convert(
        amountStr: String,
        sourceCurrency: CurrencyItem,
        targetCurrency: CurrencyItem,
        ratesMap: Map<String, Double>
    ): CurrencyConversionResult {
        val cleanInput = amountStr.trim()
        val amount = cleanInput.toDoubleOrNull() ?: 0.0

        val sourceRate = ratesMap[sourceCurrency.code] ?: 1.0
        val targetRate = ratesMap[targetCurrency.code] ?: 1.0

        // Ratio from USD base
        val conversionFactor = if (sourceRate > 0) targetRate / sourceRate else 1.0
        val rawResult = amount * conversionFactor

        val directRate = conversionFactor
        val inverseRate = if (conversionFactor > 0) 1.0 / conversionFactor else 0.0

        val formattedResult = formatValue(rawResult, targetCurrency.code)
        val rateText = "1 ${sourceCurrency.code} = ${formatRateValue(directRate)} ${targetCurrency.code}"
        val inverseRateText = "1 ${targetCurrency.code} = ${formatRateValue(inverseRate)} ${sourceCurrency.code}"

        return CurrencyConversionResult(
            rawResult = rawResult,
            formattedResult = formattedResult,
            rateText = rateText,
            inverseRateText = inverseRateText
        )
    }

    fun sanitizeInput(input: String): String {
        var clean = input.filter { it.isDigit() || it == '.' }
        val parts = clean.split('.')
        if (parts.size > 2) {
            clean = parts[0] + "." + parts.subList(1, parts.size).joinToString("")
        }
        if (clean.startsWith('.')) {
            clean = "0$clean"
        }
        if (clean.length > 1 && clean.startsWith('0') && !clean.startsWith("0.")) {
            clean = clean.dropWhile { it == '0' }
            if (clean.isEmpty()) clean = "0"
            if (clean.startsWith('.')) clean = "0$clean"
        }
        return clean
    }

    private fun formatValue(value: Double, currencyCode: String): String {
        val symbols = DecimalFormatSymbols(Locale.US)
        val pattern = when {
            value >= 1000 -> "#,##0.00"
            value >= 1 -> "#,##0.00"
            value >= 0.0001 -> "#,##0.0000"
            value == 0.0 -> "0.00"
            else -> "#,##0.000000"
        }
        val df = DecimalFormat(pattern, symbols)
        return df.format(value)
    }

    private fun formatRateValue(rate: Double): String {
        val symbols = DecimalFormatSymbols(Locale.US)
        val pattern = when {
            rate >= 100 -> "#,##0.00"
            rate >= 1 -> "#,##0.0000"
            rate >= 0.0001 -> "0.000000"
            rate == 0.0 -> "0.00"
            else -> "0.00000000"
        }
        val df = DecimalFormat(pattern, symbols)
        return df.format(rate)
    }
}
