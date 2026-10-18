package `in`.hcworks.architectcalculator

import org.junit.Assert.assertEquals
import org.junit.Test

class ArchitectCalculatorTest {
    @Test fun detectsMetricArea() {
        val result = ArchitectCalculator().measure("10x20")
        assertEquals(ArchitectCalculator.MeasureKind.AREA, result.kind)
        assertEquals(200.0, result.squareMetres, 0.000001)
    }

    @Test fun convertsFeetAndInchesArea() {
        val calculator = ArchitectCalculator()
        val result = calculator.measure("10'6\"x20'")
        assertEquals(ArchitectCalculator.MeasureKind.AREA, result.kind)
        assertEquals(19.5096384, result.squareMetres, 0.000001)
        assertEquals("210.00", calculator.run {
            restore("", "10'6\"x20'")
            results().squareFeet
        })
    }

    @Test fun detectsVolumeFromThreeFactors() {
        val result = ArchitectCalculator().measure("3x4x5")
        assertEquals(ArchitectCalculator.MeasureKind.VOLUME, result.kind)
        assertEquals(60.0, result.cubicMetres, 0.000001)
    }

    @Test fun includesEveryFactorInVolume() {
        val result = ArchitectCalculator().measure("2x3x4x5")
        assertEquals(ArchitectCalculator.MeasureKind.VOLUME, result.kind)
        assertEquals(120.0, result.cubicMetres, 0.000001)
    }

    @Test fun evaluateKeepsArchitecturalUnit() {
        val calculator = ArchitectCalculator()
        "12'6\"".forEach { character ->
            when (character) {
                '\'' -> calculator.appendFeet()
                '"' -> calculator.appendInches()
                else -> calculator.appendDigit(character.toString())
            }
        }
        calculator.evaluate()
        assertEquals("12.50 ft", calculator.display())
    }

    @Test fun incompleteArchitecturalInputNeverBreaksLivePreview() {
        val calculator = ArchitectCalculator()
        val actions = listOf<() -> Unit>(
            { calculator.appendDigit("1") },
            { calculator.appendDigit("0") },
            { calculator.appendFeet() },
            { calculator.appendDigit("6") },
            { calculator.appendInches() },
            { calculator.appendOperator("×") },
            { calculator.appendDigit("2") },
            { calculator.appendDigit("0") },
            { calculator.appendFeet() }
        )

        actions.forEach { action ->
            action()
            calculator.display()
            calculator.expressionSummary()
            calculator.kind()
            calculator.results()
        }

        calculator.evaluate()
        assertEquals("210.00 ft²", calculator.display())
    }

    @Test fun incompleteOperatorsNeverBreakLivePreview() {
        val calculator = ArchitectCalculator()
        listOf("-", "(", "1", "+").forEach { input ->
            when (input) {
                "-", "+" -> calculator.appendOperator(input)
                "(" -> calculator.appendParenthesis(input)
                else -> calculator.appendDigit(input)
            }
            calculator.expressionSummary()
            calculator.kind()
            calculator.results()
        }
    }

    @Test fun chainedCalculationUsesCurrentExpression() {
        val calculator = ArchitectCalculator()
        calculator.appendDigit("2")
        calculator.evaluate()
        calculator.appendOperator("+")
        calculator.appendDigit("3")

        assertEquals("2.00+3", calculator.raw)
        assertEquals("2.00 + 3 m  →  5.00 m", calculator.expressionSummary())
        assertEquals("5.00", calculator.results().metres)
    }

    @Test fun restoringAnInProgressCalculationDoesNotClearTheNextDigit() {
        val calculator = ArchitectCalculator()
        calculator.restore("2.00+", "2", evaluated = false)
        calculator.appendDigit("3")

        assertEquals("2.00+3", calculator.raw)
    }

    @Test fun divisionByZeroDoesNotExposeNonFiniteResults() {
        val calculator = ArchitectCalculator()
        calculator.restore("1/0", "")
        calculator.evaluate()

        assertEquals("", calculator.expressionSummary())
        assertEquals("0.00", calculator.results().metres)
    }
}
