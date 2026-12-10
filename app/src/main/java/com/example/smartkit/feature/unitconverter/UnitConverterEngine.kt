package com.example.smartkit.feature.unitconverter

import java.text.DecimalFormat
import kotlin.math.abs
import kotlin.math.round

enum class UnitCategory(val displayName: String, val iconSymbol: String) {
    LENGTH("Length", "📏"),
    WEIGHT("Weight", "⚖️"),
    TEMPERATURE("Temperature", "🌡️"),
    AREA("Area", "📐"),
    VOLUME("Volume", "🧪")
}

data class UnitItem(
    val id: String,
    val name: String,
    val symbol: String,
    val category: UnitCategory,
    val ratioToBase: Double = 1.0
)

sealed class ConversionResult {
    data class Success(
        val rawValue: Double,
        val formattedResult: String,
        val formulaDescription: String
    ) : ConversionResult()

    data class Error(val message: String) : ConversionResult()
}

class UnitConverterEngine {

    companion object {
        val LENGTH_UNITS = listOf(
            UnitItem("m", "Meter", "m", UnitCategory.LENGTH, 1.0),
            UnitItem("km", "Kilometer", "km", UnitCategory.LENGTH, 1000.0),
            UnitItem("cm", "Centimeter", "cm", UnitCategory.LENGTH, 0.01),
            UnitItem("mm", "Millimeter", "mm", UnitCategory.LENGTH, 0.001),
            UnitItem("um", "Micrometer", "µm", UnitCategory.LENGTH, 1e-6),
            UnitItem("nm", "Nanometer", "nm", UnitCategory.LENGTH, 1e-9),
            UnitItem("mi", "Mile", "mi", UnitCategory.LENGTH, 1609.344),
            UnitItem("yd", "Yard", "yd", UnitCategory.LENGTH, 0.9144),
            UnitItem("ft", "Foot", "ft", UnitCategory.LENGTH, 0.3048),
            UnitItem("in", "Inch", "in", UnitCategory.LENGTH, 0.0254),
            UnitItem("nmi", "Nautical Mile", "nmi", UnitCategory.LENGTH, 1852.0)
        )

        val WEIGHT_UNITS = listOf(
            UnitItem("kg", "Kilogram", "kg", UnitCategory.WEIGHT, 1.0),
            UnitItem("g", "Gram", "g", UnitCategory.WEIGHT, 0.001),
            UnitItem("mg", "Milligram", "mg", UnitCategory.WEIGHT, 1e-6),
            UnitItem("t", "Metric Ton", "t", UnitCategory.WEIGHT, 1000.0),
            UnitItem("lb", "Pound", "lb", UnitCategory.WEIGHT, 0.45359237),
            UnitItem("oz", "Ounce", "oz", UnitCategory.WEIGHT, 0.028349523125),
            UnitItem("st", "Stone", "st", UnitCategory.WEIGHT, 6.35029318)
        )

        val TEMPERATURE_UNITS = listOf(
            UnitItem("c", "Celsius", "°C", UnitCategory.TEMPERATURE),
            UnitItem("f", "Fahrenheit", "°F", UnitCategory.TEMPERATURE),
            UnitItem("k", "Kelvin", "K", UnitCategory.TEMPERATURE)
        )

        val AREA_UNITS = listOf(
            UnitItem("sq_m", "Square Meter", "m²", UnitCategory.AREA, 1.0),
            UnitItem("sq_km", "Square Kilometer", "km²", UnitCategory.AREA, 1000000.0),
            UnitItem("sq_cm", "Square Centimeter", "cm²", UnitCategory.AREA, 0.0001),
            UnitItem("sq_mm", "Square Millimeter", "mm²", UnitCategory.AREA, 0.000001),
            UnitItem("ha", "Hectare", "ha", UnitCategory.AREA, 10000.0),
            UnitItem("ac", "Acre", "ac", UnitCategory.AREA, 4046.8564224),
            UnitItem("sq_mi", "Square Mile", "sq mi", UnitCategory.AREA, 2589988.110336),
            UnitItem("sq_yd", "Square Yard", "sq yd", UnitCategory.AREA, 0.83612736),
            UnitItem("sq_ft", "Square Foot", "sq ft", UnitCategory.AREA, 0.09290304),
            UnitItem("sq_in", "Square Inch", "sq in", UnitCategory.AREA, 0.00064516)
        )

        val VOLUME_UNITS = listOf(
            UnitItem("l", "Liter", "L", UnitCategory.VOLUME, 1.0),
            UnitItem("ml", "Milliliter", "mL", UnitCategory.VOLUME, 0.001),
            UnitItem("cu_m", "Cubic Meter", "m³", UnitCategory.VOLUME, 1000.0),
            UnitItem("cu_cm", "Cubic Centimeter", "cm³", UnitCategory.VOLUME, 0.001),
            UnitItem("gal", "US Gallon", "gal", UnitCategory.VOLUME, 3.785411784),
            UnitItem("qt", "US Quart", "qt", UnitCategory.VOLUME, 0.946352946),
            UnitItem("pt", "US Pint", "pt", UnitCategory.VOLUME, 0.473176473),
            UnitItem("cup", "US Cup", "cup", UnitCategory.VOLUME, 0.2365882365),
            UnitItem("fl_oz", "US Fluid Ounce", "fl oz", UnitCategory.VOLUME, 0.0295735295625),
            UnitItem("imp_gal", "Imperial Gallon", "imp gal", UnitCategory.VOLUME, 4.54609)
        )

        fun getUnitsForCategory(category: UnitCategory): List<UnitItem> {
            return when (category) {
                UnitCategory.LENGTH -> LENGTH_UNITS
                UnitCategory.WEIGHT -> WEIGHT_UNITS
                UnitCategory.TEMPERATURE -> TEMPERATURE_UNITS
                UnitCategory.AREA -> AREA_UNITS
                UnitCategory.VOLUME -> VOLUME_UNITS
            }
        }
    }

    fun convert(
        inputValueStr: String,
        fromUnit: UnitItem,
        toUnit: UnitItem
    ): ConversionResult {
        val trimmed = inputValueStr.trim()
        if (trimmed.isEmpty()) {
            return ConversionResult.Success(0.0, "0", getFormulaDescription(1.0, fromUnit, toUnit))
        }

        val inputValue = trimmed.toDoubleOrNull()
            ?: return ConversionResult.Error("Invalid input number")

        // Input Validation: non-negative check for physical quantities
        if (fromUnit.category != UnitCategory.TEMPERATURE && inputValue < 0) {
            return ConversionResult.Error("${fromUnit.category.displayName} cannot be negative")
        }

        // Temperature Absolute Zero Validation
        if (fromUnit.category == UnitCategory.TEMPERATURE) {
            when (fromUnit.id) {
                "k" -> if (inputValue < 0) return ConversionResult.Error("Temperature cannot be below 0 K (absolute zero)")
                "c" -> if (inputValue < -273.15) return ConversionResult.Error("Temperature cannot be below -273.15 °C")
                "f" -> if (inputValue < -459.67) return ConversionResult.Error("Temperature cannot be below -459.67 °F")
            }
        }

        val resultValue = if (fromUnit.category == UnitCategory.TEMPERATURE) {
            convertTemperature(inputValue, fromUnit.id, toUnit.id)
        } else {
            val valueInBase = inputValue * fromUnit.ratioToBase
            valueInBase / toUnit.ratioToBase
        }

        val formattedResult = formatValue(resultValue)
        val formula = getFormulaDescription(inputValue, fromUnit, toUnit)

        return ConversionResult.Success(resultValue, formattedResult, formula)
    }

    private fun convertTemperature(value: Double, fromId: String, toId: String): Double {
        if (fromId == toId) return value

        val celsius = when (fromId) {
            "c" -> value
            "f" -> (value - 32.0) * (5.0 / 9.0)
            "k" -> value - 273.15
            else -> value
        }

        return when (toId) {
            "c" -> celsius
            "f" -> (celsius * (9.0 / 5.0)) + 32.0
            "k" -> celsius + 273.15
            else -> celsius
        }
    }

    private fun getFormulaDescription(inputValue: Double, fromUnit: UnitItem, toUnit: UnitItem): String {
        if (fromUnit.id == toUnit.id) {
            return "1 ${fromUnit.symbol} = 1 ${toUnit.symbol}"
        }

        if (fromUnit.category == UnitCategory.TEMPERATURE) {
            return when ("${fromUnit.id}->${toIdForTemp(toUnit)}") {
                "c->f" -> "°F = (°C × 9/5) + 32"
                "f->c" -> "°C = (°F - 32) × 5/9"
                "c->k" -> "K = °C + 273.15"
                "k->c" -> "°C = K - 273.15"
                "f->k" -> "K = (°F - 32) × 5/9 + 273.15"
                "k->f" -> "°F = (K - 273.15) × 9/5 + 32"
                else -> "Temperature Conversion"
            }
        }

        val ratio = fromUnit.ratioToBase / toUnit.ratioToBase
        val formattedRatio = formatValue(ratio)
        return "1 ${fromUnit.symbol} = $formattedRatio ${toUnit.symbol}"
    }

    private fun toIdForTemp(unit: UnitItem): String = unit.id

    fun formatValue(value: Double): String {
        if (value.isNaN()) return "Error"
        if (value.isInfinite()) return "Overflow"

        if (abs(value - round(value)) < 1e-10) {
            return round(value).toLong().toString()
        }

        val df = DecimalFormat("#.########")
        df.maximumFractionDigits = 8
        return df.format(value)
    }
}
