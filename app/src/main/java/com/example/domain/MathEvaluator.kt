package com.example.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

sealed interface EvalResult {
    data class Success(val value: BigDecimal, val formatted: String) : EvalResult
    data class Error(val type: ErrorType) : EvalResult

    enum class ErrorType {
        DIVIDE_BY_ZERO,
        INVALID_EXPRESSION,
        OVERFLOW
    }
}

object MathEvaluator {
    private val mathContext = MathContext(16, RoundingMode.HALF_UP)
    private val hundred = BigDecimal(100)
    private val maxAbsValue = BigDecimal("1e15")

    fun evaluate(rawExpression: String): EvalResult {
        val cleaned = rawExpression
            .trim()
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace(",", "")
            .replace(" ", "")

        if (cleaned.isEmpty()) {
            return EvalResult.Success(BigDecimal.ZERO, "0")
        }

        // Trim trailing binary operators for live preview safety
        val trimmed = cleaned.trimEnd { it == '+' || it == '-' || it == '*' || it == '/' || it == '(' }
        if (trimmed.isEmpty()) {
            return EvalResult.Success(BigDecimal.ZERO, "0")
        }

        return try {
            val parser = Parser(trimmed)
            val result = parser.parse()
            if (result.abs() > maxAbsValue) {
                EvalResult.Error(EvalResult.ErrorType.OVERFLOW)
            } else {
                val normalized = normalize(result)
                EvalResult.Success(normalized, formatNumber(normalized))
            }
        } catch (_: ArithmeticException) {
            EvalResult.Error(EvalResult.ErrorType.DIVIDE_BY_ZERO)
        } catch (_: IllegalArgumentException) {
            EvalResult.Error(EvalResult.ErrorType.INVALID_EXPRESSION)
        }
    }

    fun normalize(value: BigDecimal): BigDecimal {
        val stripped = value.stripTrailingZeros()
        return if (stripped.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else if (stripped.scale() < 0) {
            stripped.setScale(0, RoundingMode.HALF_UP)
        } else {
            stripped
        }
    }

    fun formatNumber(value: BigDecimal): String {
        val norm = normalize(value)
        if (norm.compareTo(BigDecimal.ZERO) == 0) return "0"

        val plain = norm.toPlainString()
        val parts = plain.split(".")
        val intPart = parts[0]
        val isNegative = intPart.startsWith("-")
        val digits = if (isNegative) intPart.substring(1) else intPart

        val grouped = buildString {
            digits.forEachIndexed { index, ch ->
                append(ch)
                val remaining = digits.length - index - 1
                if (remaining > 0 && remaining % 3 == 0) {
                    append(',')
                }
            }
        }

        val prefix = if (isNegative) "-" else ""
        return if (parts.size == 2) {
            val frac = parts[1].take(8).trimEnd('0')
            if (frac.isEmpty()) "$prefix$grouped" else "$prefix$grouped.$frac"
        } else {
            "$prefix$grouped"
        }
    }

    fun formatCurrency(value: BigDecimal): String {
        val rounded = value.setScale(2, RoundingMode.HALF_UP)
        if (rounded.compareTo(BigDecimal.ZERO) == 0) return "0"

        val plain = rounded.toPlainString()
        val dotIndex = plain.indexOf('.')
        val intPart = if (dotIndex >= 0) plain.substring(0, dotIndex) else plain
        val isNegative = intPart.startsWith("-")
        val digits = if (isNegative) intPart.substring(1) else intPart

        val grouped = StringBuilder(digits.length + digits.length / 3 + 4)
        if (isNegative) grouped.append('-')
        val len = digits.length
        for (i in 0 until len) {
            grouped.append(digits[i])
            val remaining = len - i - 1
            if (remaining > 0 && remaining % 3 == 0) {
                grouped.append(',')
            }
        }

        if (dotIndex >= 0) {
            var end = plain.length
            while (end > dotIndex + 1 && plain[end - 1] == '0') {
                end--
            }
            if (end > dotIndex + 1) {
                grouped.append('.').append(plain, dotIndex + 1, end)
            }
        }
        return grouped.toString()
    }

    fun formatPlainForCopy(value: BigDecimal): String {
        val norm = normalize(value)
        return if (norm.compareTo(BigDecimal.ZERO) == 0) "0" else norm.toPlainString()
    }

    private class Parser(private val input: String) {
        private var pos = 0

        fun parse(): BigDecimal {
            val value = parseExpression()
            if (pos < input.length) {
                throw IllegalArgumentException("Unexpected character at $pos")
            }
            return value
        }

        // Handles + and -, including smart percentage (e.g., 100 + 10% = 110)
        private fun parseExpression(): BigDecimal {
            var left = parseTerm()
            while (pos < input.length) {
                val op = input[pos]
                if (op != '+' && op != '-') break
                pos++
                val (right, isPercent) = parseTermWithPercentFlag()
                left = when {
                    op == '+' && isPercent -> left.add(left.multiply(right, mathContext), mathContext)
                    op == '-' && isPercent -> left.subtract(left.multiply(right, mathContext), mathContext)
                    op == '+' -> left.add(right, mathContext)
                    else -> left.subtract(right, mathContext)
                }
            }
            return left
        }

        private fun parseTerm(): BigDecimal = parseTermWithPercentFlag().first

        private fun parseTermWithPercentFlag(): Pair<BigDecimal, Boolean> {
            val (firstVal, firstPct) = parseFactorWithPercentFlag()
            var acc = if (firstPct) firstVal.divide(hundred, mathContext) else firstVal
            var isStandalonePct = firstPct

            while (pos < input.length) {
                val op = input[pos]
                if (op != '*' && op != '/') break
                pos++
                val (rightRaw, rightPct) = parseFactorWithPercentFlag()
                val right = if (rightPct) rightRaw.divide(hundred, mathContext) else rightRaw
                acc = if (op == '*') {
                    acc.multiply(right, mathContext)
                } else {
                    if (right.compareTo(BigDecimal.ZERO) == 0) {
                        throw ArithmeticException("Division by zero")
                    }
                    acc.divide(right, mathContext)
                }
                isStandalonePct = false
            }

            return acc to isStandalonePct
        }

        private fun parseFactorWithPercentFlag(): Pair<BigDecimal, Boolean> {
            if (pos >= input.length) {
                throw IllegalArgumentException("Unexpected end of expression")
            }

            val ch = input[pos]
            var sign = BigDecimal.ONE
            if (ch == '+') {
                pos++
                return parseFactorWithPercentFlag()
            } else if (ch == '-') {
                pos++
                sign = BigDecimal.ONE.negate()
            }

            val base = if (pos < input.length && input[pos] == '(') {
                pos++ // consume '('
                val inner = parseExpression()
                if (pos < input.length && input[pos] == ')') {
                    pos++ // consume ')'
                }
                inner
            } else {
                parseNumber()
            }

            var hasPercent = false
            while (pos < input.length && input[pos] == '%') {
                pos++
                hasPercent = true
            }

            return base.multiply(sign, mathContext) to hasPercent
        }

        private fun parseNumber(): BigDecimal {
            val start = pos
            var seenDot = false
            while (pos < input.length) {
                val c = input[pos]
                if (c in '0'..'9') {
                    pos++
                } else if (c == '.' && !seenDot) {
                    seenDot = true
                    pos++
                } else {
                    break
                }
            }
            if (pos == start) {
                throw IllegalArgumentException("Expected number at $pos")
            }
            val token = input.substring(start, pos)
            if (token == ".") return BigDecimal.ZERO
            return BigDecimal(token)
        }
    }
}
