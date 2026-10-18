package `in`.hcworks.architectcalculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CalculatorEngineTest {
    @Test fun respectsParenthesesAndPrecedence() {
        assertEquals(14.0, CalculatorEngine.eval("2 + 3 * 4"), 0.000001)
        assertEquals(20.0, CalculatorEngine.eval("(2 + 3) * 4"), 0.000001)
    }

    @Test fun supportsUnaryAndRightAssociativePower() {
        assertEquals(-6.0, CalculatorEngine.eval("-(2 + 4)"), 0.000001)
        assertEquals(512.0, CalculatorEngine.eval("2^3^2"), 0.000001)
        assertEquals(-4.0, CalculatorEngine.eval("-2^2"), 0.000001)
        assertEquals(0.25, CalculatorEngine.eval("2^-2"), 0.000001)
    }

    @Test fun rejectsNonFiniteResults() {
        assertThrows(IllegalArgumentException::class.java) {
            CalculatorEngine.eval("1 / 0")
        }
        assertThrows(IllegalArgumentException::class.java) {
            CalculatorEngine.eval("0 / 0")
        }
    }
}
