package com.example.smartkit.feature.currency

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CurrencyEngineTest {

    private val engine = CurrencyEngine()

    private val sampleRates = mapOf(
        "USD" to 1.0,
        "TZS" to 2686.03,
        "EUR" to 0.92,
        "GBP" to 0.78
    )

    @Test
    fun testConversion_UsdToTzs() {
        val usd = CurrencyData.USD
        val tzs = CurrencyData.TZS

        val result = engine.convert("100", usd, tzs, sampleRates)

        assertEquals(268603.0, result.rawResult, 1.0)
        assertTrue(result.formattedResult.contains("268,603"))
        assertTrue(result.rateText.contains("1 USD = 2,686.03 TZS"))
    }

    @Test
    fun testConversion_TzsToUsd_InverseRate() {
        val usd = CurrencyData.USD
        val tzs = CurrencyData.TZS

        val result = engine.convert("268603", tzs, usd, sampleRates)

        assertEquals(100.0, result.rawResult, 0.1)
        assertTrue(result.formattedResult.contains("100.00"))
        assertTrue(result.inverseRateText.contains("1 USD = 2,686.03 TZS"))
    }

    @Test
    fun testConversion_CrossRate_EurToGbp() {
        val eur = CurrencyData.EUR
        val gbp = CurrencyData.GBP

        // 100 EUR = 100 * (0.78 / 0.92) = 84.7826 GBP
        val result = engine.convert("100", eur, gbp, sampleRates)

        assertEquals(84.78, result.rawResult, 0.1)
        assertNotNull(result.formattedResult)
    }

    @Test
    fun testSanitizeInput_MultipleDecimalsAndLeadingZeroes() {
        assertEquals("12.34", engine.sanitizeInput("12.3.4"))
        assertEquals("0.5", engine.sanitizeInput(".5"))
        assertEquals("5", engine.sanitizeInput("05"))
        assertEquals("0.05", engine.sanitizeInput("0.05"))
        assertEquals("", engine.sanitizeInput(""))
    }
}
