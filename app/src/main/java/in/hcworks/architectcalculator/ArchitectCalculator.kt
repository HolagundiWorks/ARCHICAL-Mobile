package `in`.hcworks.architectcalculator

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class ArchitectCalculator {
    var raw: String = ""
        private set
    var lastExpression: String = ""
        private set
    private var evaluatedKind: MeasureKind? = null
    private var evaluatedImperial = false

    enum class MeasureKind { LENGTH, AREA, VOLUME }

    data class Measure(
        val metres: Double,
        val squareMetres: Double,
        val cubicMetres: Double,
        val kind: MeasureKind,
        val imperial: Boolean
    )

    data class Results(
        val metres: String,
        val squareMetres: String,
        val cubicMetres: String,
        val feet: String,
        val squareFeet: String,
        val cubicFeet: String
    )

    fun display(): String {
        if (raw.isEmpty()) return "0"
        val kind = evaluatedKind
        if (kind != null && raw.toDoubleOrNull() != null) {
            return resultLabel(kind, raw.toDouble(), evaluatedImperial)
        }
        return pretty(raw)
    }

    fun kind(): MeasureKind = evaluatedKind
        ?: runCatching { measure(raw.ifBlank { "0" }).kind }.getOrDefault(MeasureKind.LENGTH)

    fun expressionSummary(): String {
        val source = lastExpression.ifBlank { raw }
        if (source.isBlank()) return ""
        val result = runCatching { measure(source) }.getOrNull() ?: return ""
        return "${formatExpression(source, result)}  →  ${resultLabel(result)}"
    }

    fun appendDigit(value: String) {
        resetEvaluation()
        raw = if (raw == "0") value else raw + value
    }

    fun appendDot() {
        resetEvaluation()
        if (lastNumberChunk().contains('.')) return
        raw += if (raw.isEmpty() || !raw.last().isDigit()) "0." else "."
    }

    fun appendOperator(value: String) {
        lastExpression = ""
        evaluatedKind = null
        evaluatedImperial = false
        val op = if (value == "×" || value == "*") "x" else if (value == "÷") "/" else value
        if (raw.isEmpty()) {
            if (op == "-") raw = "-"
            return
        }
        if (raw.last() in "+-x*/^") raw = raw.dropLast(1) + op else raw += op
    }

    fun appendParenthesis(value: String) {
        resetEvaluation()
        raw += value
    }

    fun appendFeet() {
        resetEvaluation()
        if (raw.lastOrNull()?.isDigit() == true) raw += "'"
    }

    fun appendInches() {
        resetEvaluation()
        if (raw.lastOrNull()?.isDigit() == true) raw += "\""
    }

    fun backspace() {
        resetEvaluation()
        if (raw.isNotEmpty()) raw = raw.dropLast(1)
    }

    fun clear() {
        raw = ""
        lastExpression = ""
        evaluatedKind = null
        evaluatedImperial = false
    }

    fun evaluate() {
        val expression = raw.trimEnd('x', '*', '+', '-', '/', ' ', '^')
        if (expression.isBlank()) return
        val result = runCatching { measure(expression) }.getOrNull() ?: return
        lastExpression = expression
        evaluatedKind = result.kind
        evaluatedImperial = result.imperial
        raw = when (result.kind) {
            MeasureKind.LENGTH -> plain(if (result.imperial) result.metres / METRES_PER_FOOT else result.metres)
            MeasureKind.AREA -> plain(if (result.imperial) result.squareMetres / SQUARE_METRES_PER_SQUARE_FOOT else result.squareMetres)
            MeasureKind.VOLUME -> plain(if (result.imperial) result.cubicMetres / CUBIC_METRES_PER_CUBIC_FOOT else result.cubicMetres)
        }
    }

    fun results(): Results {
        val source = lastExpression.ifBlank { raw.ifBlank { "0" } }
        val result = runCatching { measure(source) }.getOrElse {
            Measure(0.0, 0.0, 0.0, MeasureKind.LENGTH, false)
        }
        return Results(
            metres = number(result.metres),
            squareMetres = number(result.squareMetres),
            cubicMetres = number(result.cubicMetres),
            feet = number(result.metres / METRES_PER_FOOT),
            squareFeet = number(result.squareMetres / SQUARE_METRES_PER_SQUARE_FOOT),
            cubicFeet = number(result.cubicMetres / CUBIC_METRES_PER_CUBIC_FOOT)
        )
    }

    fun measure(expression: String): Measure {
        val imperial = expression.contains('\'') || expression.contains('"')
        val factors = splitFactors(expression)
        val metres = factors.map(::parseLengthToMetres)
        return when {
            metres.size >= 3 -> {
                val square = metres[0] * metres[1]
                Measure(metres[0], square, metres.reduce(Double::times), MeasureKind.VOLUME, imperial)
            }
            metres.size == 2 -> {
                val square = metres[0] * metres[1]
                Measure(metres[0], square, 0.0, MeasureKind.AREA, imperial)
            }
            else -> Measure(metres.firstOrNull() ?: 0.0, 0.0, 0.0, MeasureKind.LENGTH, imperial)
        }
    }

    fun restore(raw: String, lastExpression: String, evaluated: Boolean = lastExpression.isNotBlank()) {
        this.raw = raw
        this.lastExpression = lastExpression
        evaluatedKind = if (evaluated) runCatching { measure(lastExpression).kind }.getOrNull() else null
        evaluatedImperial = evaluated && (lastExpression.contains('\'') || lastExpression.contains('"'))
    }

    private fun parseLengthToMetres(token: String): Double {
        val metricExpression = imperialToMetres(token)
        val value = metricExpression.toDoubleOrNull() ?: CalculatorEngine.eval(metricExpression)
        require(value.isFinite()) { "Result is not finite" }
        return value
    }

    private fun imperialToMetres(token: String): String {
        var converted = token.replace("×", "*").replace("x", "*", ignoreCase = true)
        converted = FEET_AND_INCHES.replace(converted) { match ->
            val feet = match.groupValues[1].toDouble()
            val inches = match.groupValues[2].toDoubleOrNull() ?: 0.0
            (feet * METRES_PER_FOOT + inches * METRES_PER_INCH).toString()
        }
        converted = INCHES_ONLY.replace(converted) { match ->
            (match.groupValues[1].toDouble() * METRES_PER_INCH).toString()
        }
        return converted.ifBlank { "0" }
    }

    private fun splitFactors(expression: String): List<String> {
        val output = mutableListOf<String>()
        val current = StringBuilder()
        var depth = 0
        expression.forEach { char ->
            when {
                char == '(' -> { depth++; current.append(char) }
                char == ')' -> { depth--; current.append(char) }
                depth == 0 && char in "xX*×" -> {
                    current.toString().trim().takeIf(String::isNotEmpty)?.let(output::add)
                    current.clear()
                }
                else -> current.append(char)
            }
        }
        current.toString().trim().takeIf(String::isNotEmpty)?.let(output::add)
        return output.ifEmpty { listOf(expression.trim().ifBlank { "0" }) }
    }

    private fun formatExpression(expression: String, result: Measure): String {
        if (result.imperial) return pretty(expression)
        val factors = splitFactors(expression)
        return if (factors.size > 1) factors.joinToString(" × ") { "${pretty(it)} m" }
        else "${pretty(expression)} m"
    }

    private fun resultLabel(result: Measure): String {
        val value = when (result.kind) {
            MeasureKind.LENGTH -> if (result.imperial) result.metres / METRES_PER_FOOT else result.metres
            MeasureKind.AREA -> if (result.imperial) result.squareMetres / SQUARE_METRES_PER_SQUARE_FOOT else result.squareMetres
            MeasureKind.VOLUME -> if (result.imperial) result.cubicMetres / CUBIC_METRES_PER_CUBIC_FOOT else result.cubicMetres
        }
        return resultLabel(result.kind, value, result.imperial)
    }

    private fun resultLabel(kind: MeasureKind, value: Double, imperial: Boolean): String {
        val unit = when (kind) {
            MeasureKind.LENGTH -> if (imperial) "ft" else "m"
            MeasureKind.AREA -> if (imperial) "ft²" else "m²"
            MeasureKind.VOLUME -> if (imperial) "ft³" else "m³"
        }
        return "${number(value)} $unit"
    }

    private fun pretty(value: String): String = value
        .replace("x", " × ", ignoreCase = true)
        .replace("*", " × ")
        .replace("/", " ÷ ")
        .replace("+", " + ")
        .replace(Regex("(?<=\\d)-"), " − ")
        .replace(Regex("\\s+"), " ")
        .trim()

    private fun lastNumberChunk(): String {
        var index = raw.lastIndex
        while (index >= 0 && (raw[index].isDigit() || raw[index] == '.')) index--
        return raw.substring(index + 1)
    }

    private fun resetEvaluation() {
        if (evaluatedKind != null) {
            raw = ""
            lastExpression = ""
        }
        evaluatedKind = null
        evaluatedImperial = false
    }

    private fun number(value: Double): String = DecimalFormat(
        "#,##0.00",
        DecimalFormatSymbols(Locale.US)
    ).format(value)

    private fun plain(value: Double): String = CalculatorEngine.format(value)

    companion object {
        private const val METRES_PER_FOOT = 0.3048
        private const val METRES_PER_INCH = 0.0254
        private const val SQUARE_METRES_PER_SQUARE_FOOT = 0.09290304
        private const val CUBIC_METRES_PER_CUBIC_FOOT = 0.028316846592
        private val FEET_AND_INCHES = Regex("""(\d+(?:\.\d+)?)'\s*(?:-?\s*(\d+(?:\.\d+)?)")?""")
        private val INCHES_ONLY = Regex("""(\d+(?:\.\d+)?)"""")
    }
}
