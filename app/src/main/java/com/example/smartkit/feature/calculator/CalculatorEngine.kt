package com.example.smartkit.feature.calculator

import java.text.DecimalFormat
import kotlin.math.E
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

sealed class CalculationResult {
    data class Success(val value: Double, val formattedResult: String) : CalculationResult()
    data class Error(val message: String) : CalculationResult()
}

sealed class Token {
    data class Number(val value: Double) : Token()
    object Plus : Token()
    object Minus : Token()
    object Multiply : Token()
    object Divide : Token()
    object Power : Token()
    object Percent : Token()
    object Of : Token()
    object Factorial : Token()
    object LParen : Token()
    object RParen : Token()
    data class Function(val name: String) : Token()
}

class CalculatorEngine(
    var isDegreeMode: Boolean = true
) {
    fun evaluate(expression: String): CalculationResult {
        val trimmed = expression.trim()
        if (trimmed.isEmpty()) {
            return CalculationResult.Success(0.0, "0")
        }

        return try {
            val tokens = tokenize(trimmed)
            if (tokens.isEmpty()) {
                return CalculationResult.Success(0.0, "0")
            }

            val parser = Parser(tokens, isDegreeMode)
            val value = parser.parse()

            if (value.isNaN()) {
                CalculationResult.Error("Invalid expression")
            } else if (value.isInfinite()) {
                CalculationResult.Error("Cannot divide by zero")
            } else {
                CalculationResult.Success(value, formatValue(value))
            }
        } catch (e: ArithmeticException) {
            CalculationResult.Error(e.message ?: "Cannot divide by zero")
        } catch (e: Exception) {
            CalculationResult.Error(e.message ?: "Invalid expression")
        }
    }

    private fun tokenize(expr: String): List<Token> {
        val rawTokens = mutableListOf<Token>()
        var i = 0
        val len = expr.length

        while (i < len) {
            val c = expr[i]
            when {
                c.isWhitespace() -> {
                    i++
                }
                c.isDigit() || c == '.' -> {
                    val start = i
                    var dotCount = 0
                    while (i < len && (expr[i].isDigit() || expr[i] == '.')) {
                        if (expr[i] == '.') dotCount++
                        if (dotCount > 1) break
                        i++
                    }
                    val numStr = expr.substring(start, i)
                    val numVal = numStr.toDoubleOrNull() ?: throw Exception("Invalid number: $numStr")
                    rawTokens.add(Token.Number(numVal))
                }
                c == '+' -> { rawTokens.add(Token.Plus); i++ }
                c == '-' -> { rawTokens.add(Token.Minus); i++ }
                c == '×' || c == '*' -> { rawTokens.add(Token.Multiply); i++ }
                c == '÷' || c == '/' -> { rawTokens.add(Token.Divide); i++ }
                c == '^' -> { rawTokens.add(Token.Power); i++ }
                c == '%' -> { rawTokens.add(Token.Percent); i++ }
                c == '!' -> { rawTokens.add(Token.Factorial); i++ }
                c == '(' -> { rawTokens.add(Token.LParen); i++ }
                c == ')' -> { rawTokens.add(Token.RParen); i++ }
                c == '√' -> { rawTokens.add(Token.Function("sqrt")); i++ }
                c == 'π' -> { rawTokens.add(Token.Number(PI)); i++ }
                c.isLetter() -> {
                    val start = i
                    while (i < len && expr[i].isLetter()) {
                        i++
                    }
                    val word = expr.substring(start, i).lowercase()
                    when (word) {
                        "sin" -> rawTokens.add(Token.Function("sin"))
                        "cos" -> rawTokens.add(Token.Function("cos"))
                        "tan" -> rawTokens.add(Token.Function("tan"))
                        "log" -> rawTokens.add(Token.Function("log"))
                        "ln" -> rawTokens.add(Token.Function("ln"))
                        "sqrt" -> rawTokens.add(Token.Function("sqrt"))
                        "of" -> rawTokens.add(Token.Of)
                        "pi" -> rawTokens.add(Token.Number(PI))
                        "e" -> rawTokens.add(Token.Number(E))
                        else -> throw Exception("Unknown function: $word")
                    }
                }
                else -> {
                    i++
                }
            }
        }

        val tokens = mutableListOf<Token>()
        for (idx in rawTokens.indices) {
            val curr = rawTokens[idx]
            tokens.add(curr)
            if (idx < rawTokens.size - 1) {
                val next = rawTokens[idx + 1]
                if (canImplicitMultiplyLeft(curr) && canImplicitMultiplyRight(next)) {
                    tokens.add(Token.Multiply)
                }
            }
        }

        return tokens
    }

    private fun canImplicitMultiplyLeft(token: Token): Boolean {
        return token is Token.Number || token is Token.RParen || token is Token.Percent || token is Token.Factorial
    }

    private fun canImplicitMultiplyRight(token: Token): Boolean {
        return token is Token.LParen || token is Token.Function
    }

    private fun formatValue(value: Double): String {
        if (value.isNaN()) return "Error"
        if (value.isInfinite()) return "Cannot divide by zero"

        if (abs(value - round(value)) < 1e-10) {
            val longVal = round(value).toLong()
            return longVal.toString()
        }

        val df = DecimalFormat("#.##########")
        df.maximumFractionDigits = 10
        return df.format(value)
    }

    private class Parser(
        private val tokens: List<Token>,
        private val isDegreeMode: Boolean
    ) {
        private var pos = 0

        fun parse(): Double {
            if (tokens.isEmpty()) return 0.0
            val result = parseExpression()
            if (pos < tokens.size) {
                throw Exception("Unexpected trailing expression")
            }
            return result
        }

        private fun peek(): Token? = if (pos < tokens.size) tokens[pos] else null
        private fun consume(): Token = tokens[pos++]

        private fun parseExpression(): Double {
            var lhs = parseTerm()
            while (true) {
                when (peek()) {
                    is Token.Plus -> {
                        consume()
                        lhs += parseTerm()
                    }
                    is Token.Minus -> {
                        consume()
                        lhs -= parseTerm()
                    }
                    else -> break
                }
            }
            return lhs
        }

        private fun parseTerm(): Double {
            var lhs = parsePower()
            while (true) {
                when (peek()) {
                    is Token.Multiply -> {
                        consume()
                        lhs *= parsePower()
                    }
                    is Token.Of -> {
                        consume()
                        lhs *= parsePower()
                    }
                    is Token.Divide -> {
                        consume()
                        val rhs = parsePower()
                        if (abs(rhs) < 1e-15) {
                            throw ArithmeticException("Cannot divide by zero")
                        }
                        lhs /= rhs
                    }
                    else -> break
                }
            }
            return lhs
        }

        private fun parsePower(): Double {
            var lhs = parsePostfix()
            if (peek() is Token.Power) {
                consume()
                val rhs = parsePower()
                lhs = lhs.pow(rhs)
            }
            return lhs
        }

        private fun parsePostfix(): Double {
            var value = parseUnary()
            while (true) {
                when (peek()) {
                    is Token.Percent -> {
                        consume()
                        value /= 100.0
                    }
                    is Token.Factorial -> {
                        consume()
                        value = calcFactorial(value)
                    }
                    else -> break
                }
            }
            return value
        }

        private fun parseUnary(): Double {
            if (peek() is Token.Minus) {
                consume()
                return -parseUnary()
            }
            if (peek() is Token.Plus) {
                consume()
                return parseUnary()
            }
            return parsePrimary()
        }

        private fun parsePrimary(): Double {
            val t = peek() ?: throw Exception("Unexpected end of expression")
            return when (t) {
                is Token.Number -> {
                    consume()
                    t.value
                }
                is Token.LParen -> {
                    consume()
                    val result = parseExpression()
                    if (peek() is Token.RParen) {
                        consume()
                    } else {
                        throw Exception("Missing closing parenthesis")
                    }
                    result
                }
                is Token.Function -> {
                    val funcToken = consume() as Token.Function
                    val arg = if (peek() is Token.LParen) {
                        consume()
                        val res = parseExpression()
                        if (peek() is Token.RParen) {
                            consume()
                        } else {
                            throw Exception("Missing closing parenthesis")
                        }
                        res
                    } else {
                        parseUnary()
                    }
                    evalFunction(funcToken.name, arg)
                }
                else -> throw Exception("Unexpected token")
            }
        }

        private fun evalFunction(name: String, arg: Double): Double {
            return when (name) {
                "sin" -> {
                    val rad = if (isDegreeMode) Math.toRadians(arg) else arg
                    sin(rad)
                }
                "cos" -> {
                    val rad = if (isDegreeMode) Math.toRadians(arg) else arg
                    cos(rad)
                }
                "tan" -> {
                    val rad = if (isDegreeMode) Math.toRadians(arg) else arg
                    tan(rad)
                }
                "log" -> {
                    if (arg <= 0) throw Exception("Invalid log argument")
                    log10(arg)
                }
                "ln" -> {
                    if (arg <= 0) throw Exception("Invalid ln argument")
                    ln(arg)
                }
                "sqrt" -> {
                    if (arg < 0) throw Exception("Invalid sqrt argument")
                    sqrt(arg)
                }
                else -> throw Exception("Unknown function: $name")
            }
        }

        private fun calcFactorial(valIn: Double): Double {
            if (valIn < 0 || valIn % 1.0 != 0.0 || valIn > 170) {
                throw Exception("Invalid factorial input")
            }
            val n = valIn.toInt()
            var res = 1.0
            for (i in 2..n) {
                res *= i
            }
            return res
        }
    }
}
