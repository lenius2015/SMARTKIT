package com.example.smartkit.feature.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {

    private val engine = CalculatorEngine(isDegreeMode = true)

    @Test
    fun testMultiplication() {
        val res = engine.evaluate("25 × 4")
        assertTrue(res is CalculationResult.Success)
        assertEquals("100", (res as CalculationResult.Success).formattedResult)
    }

    @Test
    fun testDivision() {
        val res = engine.evaluate("100 ÷ 4")
        assertTrue(res is CalculationResult.Success)
        assertEquals("25", (res as CalculationResult.Success).formattedResult)
    }

    @Test
    fun testPercentageOf() {
        val res = engine.evaluate("50% of 200")
        assertTrue(res is CalculationResult.Success)
        assertEquals("100", (res as CalculationResult.Success).formattedResult)
    }

    @Test
    fun testPercentageMultiply() {
        val res = engine.evaluate("50% × 200")
        assertTrue(res is CalculationResult.Success)
        assertEquals("100", (res as CalculationResult.Success).formattedResult)
    }

    @Test
    fun testDivisionByZero() {
        val res = engine.evaluate("100 ÷ 0")
        assertTrue(res is CalculationResult.Error)
        assertEquals("Cannot divide by zero", (res as CalculationResult.Error).message)
    }

    @Test
    fun testInvalidExpression() {
        val res1 = engine.evaluate("5 + ×")
        assertTrue(res1 is CalculationResult.Error)

        val res2 = engine.evaluate("((5")
        assertTrue(res2 is CalculationResult.Error)
    }

    @Test
    fun testScientificFunctions() {
        val sinRes = engine.evaluate("sin(90)")
        assertTrue(sinRes is CalculationResult.Success)
        assertEquals("1", (sinRes as CalculationResult.Success).formattedResult)

        val logRes = engine.evaluate("log(100)")
        assertTrue(logRes is CalculationResult.Success)
        assertEquals("2", (logRes as CalculationResult.Success).formattedResult)

        val powRes = engine.evaluate("2^3")
        assertTrue(powRes is CalculationResult.Success)
        assertEquals("8", (powRes as CalculationResult.Success).formattedResult)
    }
}
