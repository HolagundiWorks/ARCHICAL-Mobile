package `in`.hcworks.architectcalculator

import java.util.Locale
import kotlin.math.pow

object CalculatorEngine {
    fun eval(expr: String): Double {
        val normalized = expr
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .trim()
        if (normalized.isEmpty()) return 0.0
        return Parser(normalized).parse()
    }

    fun format(result: Double): String {
        if (!result.isFinite()) return "Error"
        return String.format(Locale.US, "%.2f", result)
    }

    private class Parser(private val source: String) {
        private var index = 0

        fun parse(): Double {
            val value = expression()
            skipSpaces()
            require(index == source.length) { "Unexpected input" }
            require(value.isFinite()) { "Result is not finite" }
            return value
        }

        private fun expression(): Double {
            var value = term()
            while (true) {
                skipSpaces()
                value = when {
                    take('+') -> value + term()
                    take('-') -> value - term()
                    else -> return value
                }
            }
        }

        private fun term(): Double {
            var value = unary()
            while (true) {
                skipSpaces()
                value = when {
                    take('*') -> value * unary()
                    take('/') -> value / unary()
                    else -> return value
                }
            }
        }

        private fun power(): Double {
            val base = primary()
            skipSpaces()
            return if (take('^')) base.pow(unary()) else base
        }

        private fun unary(): Double {
            skipSpaces()
            return when {
                take('+') -> unary()
                take('-') -> -unary()
                else -> power()
            }
        }

        private fun primary(): Double {
            skipSpaces()
            return when {
                take('(') -> expression().also {
                    skipSpaces()
                    require(take(')')) { "Missing parenthesis" }
                }
                else -> number()
            }
        }

        private fun number(): Double {
            skipSpaces()
            val start = index
            while (index < source.length && (source[index].isDigit() || source[index] == '.')) index++
            require(index > start) { "Number expected" }
            return source.substring(start, index).toDouble()
        }

        private fun take(char: Char): Boolean {
            if (index < source.length && source[index] == char) {
                index++
                return true
            }
            return false
        }

        private fun skipSpaces() {
            while (index < source.length && source[index].isWhitespace()) index++
        }
    }
}
