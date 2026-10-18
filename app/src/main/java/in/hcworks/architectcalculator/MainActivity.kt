package `in`.hcworks.architectcalculator

import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private val calculator = ArchitectCalculator()
    private var justEvaluated = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        if (savedInstanceState != null) {
            justEvaluated = savedInstanceState.getBoolean(STATE_EVALUATED)
            calculator.restore(
                savedInstanceState.getString(STATE_RAW).orEmpty(),
                savedInstanceState.getString(STATE_EXPRESSION).orEmpty(),
                justEvaluated
            )
        }
        bindKeys()
        render()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(STATE_RAW, calculator.raw)
        outState.putString(STATE_EXPRESSION, calculator.lastExpression)
        outState.putBoolean(STATE_EVALUATED, justEvaluated)
        super.onSaveInstanceState(outState)
    }

    private fun bindKeys() {
        val actions = mapOf(
            R.id.key0 to "0", R.id.key1 to "1", R.id.key2 to "2", R.id.key3 to "3",
            R.id.key4 to "4", R.id.key5 to "5", R.id.key6 to "6", R.id.key7 to "7",
            R.id.key8 to "8", R.id.key9 to "9", R.id.keyDot to ".", R.id.keyAdd to "+",
            R.id.keySubtract to "-", R.id.keyMultiply to "×", R.id.keyDivide to "÷",
            R.id.keyLeftParen to "(", R.id.keyRightParen to ")", R.id.keyFeet to "ft",
            R.id.keyInch to "in", R.id.keyClear to "C", R.id.keyDelete to "DEL",
            R.id.keyEqual to "="
        )
        actions.forEach { (id, action) ->
            findViewById<View>(id).setOnClickListener { view ->
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                press(action)
            }
        }
        findViewById<View>(R.id.keyDelete).setOnLongClickListener { view ->
            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            calculator.clear()
            justEvaluated = false
            render()
            true
        }
    }

    private fun press(action: String) {
        when (action) {
            "C" -> { calculator.clear(); justEvaluated = false }
            "DEL" -> { calculator.backspace(); justEvaluated = false }
            "ft" -> calculator.appendFeet()
            "in" -> calculator.appendInches()
            "+", "-", "×", "÷" -> { calculator.appendOperator(action); justEvaluated = false }
            "=" -> { calculator.evaluate(); justEvaluated = true }
            "." -> { if (justEvaluated) calculator.clear(); calculator.appendDot(); justEvaluated = false }
            "(", ")" -> { if (justEvaluated) calculator.clear(); calculator.appendParenthesis(action); justEvaluated = false }
            else -> {
                if (justEvaluated) calculator.clear()
                calculator.appendDigit(action)
                justEvaluated = false
            }
        }
        render()
    }

    private fun render() {
        findViewById<TextView>(R.id.display).text = calculator.display()
        findViewById<TextView>(R.id.expression).text = calculator.expressionSummary()
        findViewById<TextView>(R.id.resultKind).text = when (calculator.kind()) {
            ArchitectCalculator.MeasureKind.LENGTH -> getString(R.string.running_length)
            ArchitectCalculator.MeasureKind.AREA -> getString(R.string.area)
            ArchitectCalculator.MeasureKind.VOLUME -> getString(R.string.volume)
        }
        calculator.results().also { result ->
            findViewById<TextView>(R.id.unitM).text = result.metres
            findViewById<TextView>(R.id.unitM2).text = result.squareMetres
            findViewById<TextView>(R.id.unitM3).text = result.cubicMetres
            findViewById<TextView>(R.id.unitF).text = result.feet
            findViewById<TextView>(R.id.unitF2).text = result.squareFeet
            findViewById<TextView>(R.id.unitF3).text = result.cubicFeet
        }
    }

    companion object {
        private const val STATE_RAW = "raw"
        private const val STATE_EXPRESSION = "expression"
        private const val STATE_EVALUATED = "evaluated"
    }
}
