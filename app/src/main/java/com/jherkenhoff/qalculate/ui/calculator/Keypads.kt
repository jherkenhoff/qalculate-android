package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Science
import com.jherkenhoff.qalculate.model.CalculatorAction
import com.jherkenhoff.qalculate.model.KeyColorSpec
import com.jherkenhoff.qalculate.model.KeyLibrary
import com.jherkenhoff.qalculate.model.KeySpec
import com.jherkenhoff.qalculate.model.KeypadSpec
import com.jherkenhoff.qalculate.model.superscriptSymbol
import com.jherkenhoff.qalculate.model.KeypadSection
import com.jherkenhoff.qalculate.model.SelectionMenuType

private val basicNumpadRows = listOf(
    listOf(
        KeySpec(
            primaryAction = CalculatorAction.SwitchKeypad(0),
            color = KeyColorSpec.SECONDARY,
        ),
        KeySpec(
            primaryAction = CalculatorAction.SwitchKeypad(1),
            color = KeyColorSpec.SECONDARY,
        ),
        KeySpec(
            primaryAction = CalculatorAction.SwitchKeypad(2),
            color = KeyColorSpec.SECONDARY,
        ),
        KeyLibrary.FUNCTION_TAN.copy(color = KeyColorSpec.SECONDARY),
        KeyLibrary.FUNCTION_LN.copy(color = KeyColorSpec.SECONDARY),
        KeyLibrary.NUMBER_PI.copy(color = KeyColorSpec.SECONDARY),
        KeyLibrary.NUMBER_PERCENT.copy(color = KeyColorSpec.SECONDARY),
    ),
    listOf(
        KeyLibrary.FUNCTION_SIN.copy(color = KeyColorSpec.SECONDARY),
        KeyLibrary.FUNCTION_COS.copy(color = KeyColorSpec.SECONDARY),
        KeyLibrary.FUNCTION_TAN.copy(color = KeyColorSpec.SECONDARY),
        KeyLibrary.FUNCTION_LN.copy(color = KeyColorSpec.SECONDARY),
        KeyLibrary.NUMBER_PI.copy(color = KeyColorSpec.SECONDARY),
        KeyLibrary.NUMBER_PERCENT.copy(color = KeyColorSpec.SECONDARY),
    ),
    listOf(
        KeyLibrary.VARIABLE_SELECTOR.copy(color = KeyColorSpec.SECONDARY),
        KeyLibrary.OPERATOR_EQUAL.copy(color = KeyColorSpec.SECONDARY),
        KeyLibrary.BRACKET_OPEN.copy(color = KeyColorSpec.SECONDARY),
        KeyLibrary.BRACKET_CLOSE.copy(color = KeyColorSpec.SECONDARY),
        KeyLibrary.OPERATOR_POWER.copy(color = KeyColorSpec.SECONDARY),
        KeyLibrary.OPERATOR_SQRT.copy(color = KeyColorSpec.SECONDARY),
    ),
)

private val basicFunctionRows = listOf(
    listOf(
        KeyLibrary.NUMBER_7,
        KeyLibrary.NUMBER_8,
        KeyLibrary.NUMBER_9,
        KeyLibrary.BACKSPACE,
        KeyLibrary.CLEAR_ALL,
    ),
    listOf(
        KeyLibrary.NUMBER_4,
        KeyLibrary.NUMBER_5,
        KeyLibrary.NUMBER_6,
        KeyLibrary.OPERATOR_MULTIPLY,
        KeyLibrary.OPERATOR_DIVISION,
    ),
    listOf(
        KeyLibrary.NUMBER_1,
        KeyLibrary.NUMBER_2,
        KeyLibrary.NUMBER_3,
        KeyLibrary.OPERATOR_PLUS,
        KeyLibrary.OPERATOR_MINUS,
    ),
    listOf(
        KeyLibrary.NUMBER_0,
        KeyLibrary.NUMBER_DECIMAL,
        KeyLibrary.OPERATOR_E,
        KeyLibrary.OPERATOR_PLUS_MINUS,
        KeyLibrary.RETURN,
    ),
)

private val advancedFunctionRows = listOf(
    listOf(
        KeySpec(
            primaryAction = CalculatorAction.SwitchKeypad(0),
            color = KeyColorSpec.TERTIARY,
        ),
        KeyLibrary.NUMBER_PERCENT,
        KeyLibrary.NUMBER_PI,
        KeyLibrary.NUMBER_7,
        KeyLibrary.NUMBER_8,
        KeyLibrary.NUMBER_9,
        KeyLibrary.BACKSPACE,
        KeyLibrary.CLEAR_ALL,
    ),
    listOf(
        KeyLibrary.OPERATOR_SQRT,
        KeyLibrary.OPERATOR_POWER,
        KeyLibrary.NUMBER_4,
        KeyLibrary.NUMBER_5,
        KeyLibrary.NUMBER_6,
        KeyLibrary.OPERATOR_MULTIPLY,
        KeyLibrary.OPERATOR_DIVISION,
    ),
    listOf(
        KeyLibrary.BRACKET_OPEN,
        KeyLibrary.BRACKET_CLOSE,
        KeyLibrary.NUMBER_1,
        KeyLibrary.NUMBER_2,
        KeyLibrary.NUMBER_3,
        KeyLibrary.OPERATOR_PLUS,
        KeyLibrary.OPERATOR_MINUS,
    ),
    listOf(
        KeyLibrary.calcKeyUnderscore,
        KeyLibrary.OPERATOR_EQUAL,
        KeyLibrary.NUMBER_0,
        KeyLibrary.NUMBER_DECIMAL,
        KeyLibrary.OPERATOR_E,
        KeyLibrary.OPERATOR_PLUS_MINUS,
        KeyLibrary.RETURN,
    ),
)

private val advancedNumpadRows = listOf(
    listOf(
        KeySpec(
            primaryAction = CalculatorAction.SwitchKeypad(0),
            color = KeyColorSpec.SECONDARY,
        ),
        KeyLibrary.VARIABLE_X.copy(color = KeyColorSpec.SECONDARY),
        KeyLibrary.VARIABLE_Y.copy(color = KeyColorSpec.SECONDARY),
        KeyLibrary.VARIABLE_Z.copy(color = KeyColorSpec.SECONDARY),
    ),
    listOf(
        KeyLibrary.FUNCTION_INTEGRAL.copy(color = KeyColorSpec.SECONDARY),
        KeyLibrary.FUNCTION_DIFFERENTIAL.copy(color = KeyColorSpec.SECONDARY),
        KeyLibrary.FUNCTION_SUM.copy(color = KeyColorSpec.SECONDARY),
        KeyLibrary.NUMBER_IMAGINARY.copy(color = KeyColorSpec.SECONDARY),
    ),
    listOf(
        KeyLibrary.FUNCTION_SIN.copy(color = KeyColorSpec.SECONDARY),
        KeyLibrary.FUNCTION_COS.copy(color = KeyColorSpec.SECONDARY),
        KeyLibrary.FUNCTION_TAN.copy(color = KeyColorSpec.SECONDARY),
        KeyLibrary.FUNCTION_LN.copy(color = KeyColorSpec.SECONDARY),
        KeyLibrary.NUMBER_INFINITY.copy(color = KeyColorSpec.SECONDARY),
    ),
)

/**
 * Placeholder for a key that has no dedicated [CalculatorAction] yet:
 * inserts its printed label as plain text.
 */
private fun placeholderAction(label: String, superscript: String? = null): CalculatorAction {
    val text = label + (superscript?.let { "^" + it } ?: "")
    return if (superscript != null) {
        CalculatorAction.InsertText.PlainText(superscriptSymbol(label, superscript), text)
    } else {
        CalculatorAction.InsertText.PlainText(label)
    }
}

// Casio fx-991EX ClassWiz layout, see casio-fx-991ex-keys.md. Rows are
// top-to-bottom, keys left-to-right; the printed key is primary and the
// SHIFT function is secondary. Keys without a matching action are
// placeholders via [placeholderAction]. All keys are defined locally so the
// layout is independent of [KeyLibrary].
private val casioFunctionRows = listOf(
    listOf(
        KeySpec(CalculatorAction.SwitchKeypad(3), CalculatorAction.OpenSelectionMenu(
            SelectionMenuType.KEY_LAYOUTS), color = KeyColorSpec.TERTIARY),
        KeySpec(placeholderAction("ALPHA"), null, color = KeyColorSpec.SECONDARY),
        KeySpec(placeholderAction("MENU"), placeholderAction("SETUP"), color = KeyColorSpec.SECONDARY),
        KeySpec(placeholderAction("ON"), null, color = KeyColorSpec.SECONDARY),
        KeySpec(placeholderAction("ON"), null, color = KeyColorSpec.SECONDARY),
        KeySpec(placeholderAction("ON"), null, color = KeyColorSpec.SECONDARY),
    ),
    listOf(
        KeySpec(placeholderAction("OPTN"), placeholderAction("QR"), color = KeyColorSpec.SECONDARY),
        KeySpec(CalculatorAction.InsertText.PlainText("="), placeholderAction("SOLVE"), color = KeyColorSpec.SECONDARY),
        KeySpec(
            CalculatorAction.InsertText.InsertFunction("∫", "integral"),
            CalculatorAction.InsertText.InsertFunction("dx", "diff"),
            color = KeyColorSpec.SECONDARY,
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertVariable("x"),
            CalculatorAction.InsertText.InsertFunction("Σ", "sum"),
            color = KeyColorSpec.SECONDARY,
        ),
    ),
    listOf(
        KeySpec(placeholderAction("a b/c"), placeholderAction("ab/c"), color = KeyColorSpec.SECONDARY),
        KeySpec(CalculatorAction.InsertText.InsertFunction("√", "sqrt"), placeholderAction("∛"), color = KeyColorSpec.SECONDARY),
        KeySpec(placeholderAction("x²"), placeholderAction("x³"), color = KeyColorSpec.SECONDARY),
        KeySpec(
            CalculatorAction.InsertText.InsertOperator(superscriptSymbol("x", "■"), "^"),
            placeholderAction("■√x"),
            color = KeyColorSpec.SECONDARY,
        ),
        KeySpec(CalculatorAction.InsertText.InsertFunction("log"), placeholderAction("10", "■"), color = KeyColorSpec.SECONDARY),
        KeySpec(CalculatorAction.InsertText.InsertFunction("meter"), placeholderAction("e", "■"), color = KeyColorSpec.SECONDARY),
    ),
    listOf(
        KeySpec(
            CalculatorAction.InsertText.InsertOperator("−"),
            CalculatorAction.InsertText.InsertFunction("log"),
            color = KeyColorSpec.SECONDARY,
        ),
        KeySpec(placeholderAction("°′″"), placeholderAction("x!"), color = KeyColorSpec.SECONDARY),
        KeySpec(placeholderAction("x⁻¹"), placeholderAction("x!"), color = KeyColorSpec.SECONDARY),
        KeySpec(
            CalculatorAction.InsertText.InsertFunction("sin"),
            CalculatorAction.InsertText.InsertFunction("sin⁻¹", "asin"),
            color = KeyColorSpec.SECONDARY,
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertFunction("cos"),
            CalculatorAction.InsertText.InsertFunction("cos⁻¹", "acos"),
            color = KeyColorSpec.SECONDARY,
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertFunction("tan"),
            CalculatorAction.InsertText.InsertFunction("tan⁻¹", "atan"),
            color = KeyColorSpec.SECONDARY,
        ),
    ),
    listOf(
        KeySpec(
            CalculatorAction.InsertText.InsertFunction("√", "sqrt"),
            placeholderAction("∛"),
            color = KeyColorSpec.SECONDARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertOperator(superscriptSymbol("■", "2"), "^2"),
            placeholderAction("■³"),
            color = KeyColorSpec.SECONDARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertOperator(superscriptSymbol("■", "□"), "^"),
            placeholderAction("■√⬚"),
            color = KeyColorSpec.SECONDARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertOperator("1/■"),
            placeholderAction("|■|"),
            color = KeyColorSpec.SECONDARY
        ),
        KeySpec(CalculatorAction.InsertText.PlainText("("), placeholderAction("["), color = KeyColorSpec.SECONDARY),
        KeySpec(CalculatorAction.InsertText.PlainText(")"), CalculatorAction.InsertText.PlainText("]"), color = KeyColorSpec.SECONDARY),
    ),
)

private val casioNumpadRows = listOf(
    listOf(
        KeySpec(CalculatorAction.InsertText.InsertNumber("7"), CalculatorAction.OpenSelectionMenu(
            SelectionMenuType.CONSTANTS), color = KeyColorSpec.PRIMARY),
        KeySpec(CalculatorAction.InsertText.InsertNumber("8"), CalculatorAction.OpenSelectionMenu(
            SelectionMenuType.VARIABLES), color = KeyColorSpec.PRIMARY),
        KeySpec(CalculatorAction.InsertText.InsertNumber("9"), CalculatorAction.OpenSelectionMenu(
            SelectionMenuType.UNITS), color = KeyColorSpec.PRIMARY),
        KeySpec(CalculatorAction.DeleteChars(-1), placeholderAction("INS"), color = KeyColorSpec.DANGER),
        KeySpec(CalculatorAction.ClearAll, placeholderAction("OFF"), color = KeyColorSpec.DANGER),
    ),
    listOf(
        KeySpec(CalculatorAction.InsertText.InsertNumber("4"), null, color = KeyColorSpec.PRIMARY),
        KeySpec(CalculatorAction.InsertText.InsertNumber("5"), null, color = KeyColorSpec.PRIMARY),
        KeySpec(CalculatorAction.InsertText.InsertNumber("6"), null, color = KeyColorSpec.PRIMARY),
        KeySpec(CalculatorAction.InsertMultiplicationSymbol, placeholderAction("nPr"), color = KeyColorSpec.PRIMARY),
        KeySpec(CalculatorAction.InsertDivisionSymbol, placeholderAction("nCr"), color = KeyColorSpec.PRIMARY),
    ),
    listOf(
        KeySpec(CalculatorAction.InsertText.InsertNumber("1"), null, color = KeyColorSpec.PRIMARY),
        KeySpec(CalculatorAction.InsertText.InsertNumber("2"), null, color = KeyColorSpec.PRIMARY),
        KeySpec(CalculatorAction.InsertText.InsertNumber("3"), null, color = KeyColorSpec.PRIMARY),
        KeySpec(CalculatorAction.InsertText.InsertOperator("+"), placeholderAction(""), color = KeyColorSpec.PRIMARY),
        KeySpec(CalculatorAction.InsertText.InsertOperator("−"), placeholderAction("(-)"), color = KeyColorSpec.PRIMARY),
    ),
    listOf(
        KeySpec(CalculatorAction.InsertText.InsertNumber("0"), placeholderAction("Rnd"), color = KeyColorSpec.PRIMARY),
        KeySpec(CalculatorAction.InsertDecimalSymbol, placeholderAction("Ran#"), color = KeyColorSpec.PRIMARY),
        KeySpec(CalculatorAction.InsertText.InsertConstant("EXP"), CalculatorAction.InsertText.InsertConstant("e"), color = KeyColorSpec.PRIMARY),
        KeySpec(CalculatorAction.InsertText.PlainText("Ans"), CalculatorAction.InsertText.InsertOperator("%"), color = KeyColorSpec.PRIMARY),
        KeySpec(CalculatorAction.InsertText.PlainText("="), placeholderAction("≈"), color = KeyColorSpec.PRIMARY),
    ),
)

// Function keys get a slightly smaller height than the number keys.
private val functionSectionWeight = 0.7f

val keypads = listOf(
    KeypadSpec(
        name = "Casio",
        icon = Icons.Default.PointOfSale,
        sections = listOf(
            KeypadSection(rows = casioFunctionRows, weight = functionSectionWeight),
            KeypadSection(rows = casioNumpadRows),
        ),
        imeEnabled = false
    ),
    KeypadSpec(
        name = "Basic",
        icon = Icons.Default.Calculate,
        sections = listOf(
            KeypadSection(rows = basicNumpadRows, weight = functionSectionWeight),
            KeypadSection(rows = basicFunctionRows),
        ),
        imeEnabled = false
    ),
    KeypadSpec(
        name = "Advanced",
        icon = Icons.Default.Science,
        sections = listOf(
            KeypadSection(rows = advancedNumpadRows, weight = functionSectionWeight),
            KeypadSection(rows = advancedFunctionRows),
        ),
        imeEnabled = false
    ),
    KeypadSpec(
        name = "Keyboard",
        icon = Icons.Default.Keyboard,
        sections = listOf(
            KeypadSection(rows = advancedFunctionRows),
        ),
        imeEnabled = true
    )
)
