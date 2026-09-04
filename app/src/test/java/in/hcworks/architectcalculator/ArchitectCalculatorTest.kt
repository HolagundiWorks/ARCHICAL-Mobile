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
}
