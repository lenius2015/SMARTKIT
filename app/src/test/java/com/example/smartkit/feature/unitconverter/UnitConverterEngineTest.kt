package com.example.smartkit.feature.unitconverter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UnitConverterEngineTest {

    private val engine = UnitConverterEngine()

    @Test
    fun testLengthConversion_KmToMeters() {
        val km = UnitConverterEngine.LENGTH_UNITS.first { it.id == "km" }
        val m = UnitConverterEngine.LENGTH_UNITS.first { it.id == "m" }

        val result = engine.convert("5", km, m)
        assertTrue(result is ConversionResult.Success)
        val success = result as ConversionResult.Success
        assertEquals(5000.0, success.rawValue, 0.0001)
        assertEquals("5000", success.formattedResult)
        assertEquals("1 km = 1000 m", success.formulaDescription)
    }

    @Test
    fun testLengthConversion_FeetToInches() {
        val ft = UnitConverterEngine.LENGTH_UNITS.first { it.id == "ft" }
        val inch = UnitConverterEngine.LENGTH_UNITS.first { it.id == "in" }

        val result = engine.convert("2", ft, inch)
        assertTrue(result is ConversionResult.Success)
        val success = result as ConversionResult.Success
        assertEquals(24.0, success.rawValue, 0.0001)
        assertEquals("24", success.formattedResult)
    }

    @Test
    fun testWeightConversion_KgToGrams() {
        val kg = UnitConverterEngine.WEIGHT_UNITS.first { it.id == "kg" }
        val g = UnitConverterEngine.WEIGHT_UNITS.first { it.id == "g" }

        val result = engine.convert("2.5", kg, g)
        assertTrue(result is ConversionResult.Success)
        val success = result as ConversionResult.Success
        assertEquals(2500.0, success.rawValue, 0.0001)
        assertEquals("2500", success.formattedResult)
    }

    @Test
    fun testWeightConversion_PoundsToKg() {
        val lb = UnitConverterEngine.WEIGHT_UNITS.first { it.id == "lb" }
        val kg = UnitConverterEngine.WEIGHT_UNITS.first { it.id == "kg" }

        val result = engine.convert("10", lb, kg)
        assertTrue(result is ConversionResult.Success)
        val success = result as ConversionResult.Success
        assertEquals(4.5359237, success.rawValue, 0.0001)
    }

    @Test
    fun testTemperatureConversion_CelsiusToFahrenheit() {
        val c = UnitConverterEngine.TEMPERATURE_UNITS.first { it.id == "c" }
        val f = UnitConverterEngine.TEMPERATURE_UNITS.first { it.id == "f" }

        val result = engine.convert("100", c, f)
        assertTrue(result is ConversionResult.Success)
        val success = result as ConversionResult.Success
        assertEquals(212.0, success.rawValue, 0.0001)
        assertEquals("212", success.formattedResult)
        assertEquals("°F = (°C × 9/5) + 32", success.formulaDescription)
    }

    @Test
    fun testTemperatureConversion_CelsiusToKelvin() {
        val c = UnitConverterEngine.TEMPERATURE_UNITS.first { it.id == "c" }
        val k = UnitConverterEngine.TEMPERATURE_UNITS.first { it.id == "k" }

        val result = engine.convert("0", c, k)
        assertTrue(result is ConversionResult.Success)
        val success = result as ConversionResult.Success
        assertEquals(273.15, success.rawValue, 0.0001)
        assertEquals("273.15", success.formattedResult)
    }

    @Test
    fun testTemperatureConversion_FahrenheitToCelsius() {
        val f = UnitConverterEngine.TEMPERATURE_UNITS.first { it.id == "f" }
        val c = UnitConverterEngine.TEMPERATURE_UNITS.first { it.id == "c" }

        val result = engine.convert("32", f, c)
        assertTrue(result is ConversionResult.Success)
        val success = result as ConversionResult.Success
        assertEquals(0.0, success.rawValue, 0.0001)
        assertEquals("0", success.formattedResult)
    }

    @Test
    fun testAreaConversion_HectareToSqMeters() {
        val ha = UnitConverterEngine.AREA_UNITS.first { it.id == "ha" }
        val sqM = UnitConverterEngine.AREA_UNITS.first { it.id == "sq_m" }

        val result = engine.convert("1", ha, sqM)
        assertTrue(result is ConversionResult.Success)
        val success = result as ConversionResult.Success
        assertEquals(10000.0, success.rawValue, 0.0001)
        assertEquals("10000", success.formattedResult)
    }

    @Test
    fun testVolumeConversion_LitersToMilliliters() {
        val l = UnitConverterEngine.VOLUME_UNITS.first { it.id == "l" }
        val ml = UnitConverterEngine.VOLUME_UNITS.first { it.id == "ml" }

        val result = engine.convert("1.5", l, ml)
        assertTrue(result is ConversionResult.Success)
        val success = result as ConversionResult.Success
        assertEquals(1500.0, success.rawValue, 0.0001)
        assertEquals("1500", success.formattedResult)
    }

    @Test
    fun testNegativeInputValidation_Length() {
        val m = UnitConverterEngine.LENGTH_UNITS.first { it.id == "m" }
        val km = UnitConverterEngine.LENGTH_UNITS.first { it.id == "km" }

        val result = engine.convert("-10", m, km)
        assertTrue(result is ConversionResult.Error)
        val error = result as ConversionResult.Error
        assertEquals("Length cannot be negative", error.message)
    }

    @Test
    fun testAbsoluteZeroValidation_Kelvin() {
        val k = UnitConverterEngine.TEMPERATURE_UNITS.first { it.id == "k" }
        val c = UnitConverterEngine.TEMPERATURE_UNITS.first { it.id == "c" }

        val result = engine.convert("-5", k, c)
        assertTrue(result is ConversionResult.Error)
        val error = result as ConversionResult.Error
        assertEquals("Temperature cannot be below 0 K (absolute zero)", error.message)
    }

    @Test
    fun testInvalidNumericInput() {
        val m = UnitConverterEngine.LENGTH_UNITS.first { it.id == "m" }
        val km = UnitConverterEngine.LENGTH_UNITS.first { it.id == "km" }

        val result = engine.convert("abc", m, km)
        assertTrue(result is ConversionResult.Error)
        val error = result as ConversionResult.Error
        assertEquals("Invalid input number", error.message)
    }

    @Test
    fun testEmptyInput() {
        val m = UnitConverterEngine.LENGTH_UNITS.first { it.id == "m" }
        val km = UnitConverterEngine.LENGTH_UNITS.first { it.id == "km" }

        val result = engine.convert("", m, km)
        assertTrue(result is ConversionResult.Success)
        val success = result as ConversionResult.Success
        assertEquals("0", success.formattedResult)
    }
}
