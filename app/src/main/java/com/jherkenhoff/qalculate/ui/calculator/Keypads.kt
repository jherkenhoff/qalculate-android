package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Science
import androidx.compose.ui.text.AnnotatedString
import com.jherkenhoff.qalculate.model.CalculatorAction
import com.jherkenhoff.qalculate.model.KeyLibrary
import com.jherkenhoff.qalculate.model.KeySpec
import com.jherkenhoff.qalculate.model.KeypadSpec
import com.jherkenhoff.qalculate.model.KeypadSection

private val basicKeypadExtendedRows = listOf(
    listOf(
        KeySpec(
            primaryAction = CalculatorAction.SwitchKeypad(0),
        ),
        KeySpec(
            primaryAction = CalculatorAction.SwitchKeypad(1),
        ),
        KeySpec(
            primaryAction = CalculatorAction.SwitchKeypad(2),
        ),
        KeyLibrary.FUNCTION_TAN,
        KeyLibrary.FUNCTION_LN,
        KeyLibrary.NUMBER_PI,
        KeyLibrary.NUMBER_PERCENT,
    ),
    listOf(
        KeyLibrary.FUNCTION_SIN,
        KeyLibrary.FUNCTION_COS,
        KeyLibrary.FUNCTION_TAN,
        KeyLibrary.FUNCTION_LN,
        KeyLibrary.NUMBER_PI,
        KeyLibrary.NUMBER_PERCENT,
    ),
    listOf(
        KeyLibrary.VARIABLE_SELECTOR,
        KeyLibrary.OPERATOR_EQUAL,
        KeyLibrary.BRACKET_OPEN,
        KeyLibrary.BRACKET_CLOSE,
        KeyLibrary.OPERATOR_POWER,
        KeyLibrary.OPERATOR_SQRT,
    ),
)

private val basicKeypadNumpadRows = listOf(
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

private val primaryKeypadRows = listOf(
    listOf(
        KeySpec(
            primaryAction = CalculatorAction.SwitchKeypad(0),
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

private val secondaryKeypadRows = listOf(
    listOf(
        KeySpec(
            primaryAction = CalculatorAction.SwitchKeypad(0),
        ),
        KeyLibrary.VARIABLE_X,
        KeyLibrary.VARIABLE_Y,
        KeyLibrary.VARIABLE_Z,
    ),
    listOf(
        KeyLibrary.FUNCTION_INTEGRAL,
        KeyLibrary.FUNCTION_DIFFERENTIAL,
        KeyLibrary.FUNCTION_SUM,
        KeyLibrary.NUMBER_IMAGINARY,
    ),
    listOf(
        KeyLibrary.FUNCTION_SIN,
        KeyLibrary.FUNCTION_COS,
        KeyLibrary.FUNCTION_TAN,
        KeyLibrary.FUNCTION_LN,
        KeyLibrary.NUMBER_INFINITY,
    ),
)

/**
 * Placeholder for a key that has no dedicated [CalculatorAction] yet:
 * inserts its printed label as plain text.
 */
private fun placeholderAction(label: String): CalculatorAction =
    CalculatorAction.InsertText.PlainText(label)

// Casio fx-991EX ClassWiz layout, see casio-fx-991ex-keys.md. Rows are
// top-to-bottom, keys left-to-right; the printed key is primary and the
// SHIFT function is secondary. Keys without a matching action are
// placeholders via [placeholderAction]. All keys are defined locally so the
// layout is independent of [KeyLibrary].
private val casioFunctionRows = listOf(
    listOf( // Row 1
        KeySpec(placeholderAction("SHIFT")),
        KeySpec(placeholderAction("ALPHA")),
        KeySpec(placeholderAction("MENU"), placeholderAction("SETUP")),
        KeySpec(placeholderAction("ON")),
    ),
    listOf( // Row 2
        KeySpec(placeholderAction("OPTN"), placeholderAction("QR")),
        KeySpec(CalculatorAction.InsertText.PlainText("="), placeholderAction("SOLVE")),
        KeySpec(
            CalculatorAction.InsertText.InsertFunction("∫", "integral"),
            CalculatorAction.InsertText.InsertFunction("dx", "diff"),
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertVariable("x"),
            CalculatorAction.InsertText.InsertFunction("Σ", "sum"),
        ),
    ),
    listOf( // Row 3
        KeySpec(placeholderAction("a b/c"), placeholderAction("ab/c")),
        KeySpec(CalculatorAction.InsertText.InsertFunction("√", "sqrt"), placeholderAction("∛")),
        KeySpec(placeholderAction("x²"), placeholderAction("x³")),
        KeySpec(
            CalculatorAction.InsertText.InsertOperator(AnnotatedString("x^□"), "^"),
            placeholderAction("□√x"),
        ),
        KeySpec(CalculatorAction.InsertText.InsertFunction("log"), placeholderAction("10^□")),
        KeySpec(CalculatorAction.InsertText.InsertFunction("ln"), placeholderAction("e^□")),
    ),
    listOf( // Row 4
        KeySpec(
            CalculatorAction.InsertText.InsertOperator("−"),
            CalculatorAction.InsertText.InsertFunction("log"),
        ),
        KeySpec(placeholderAction("°′″"), placeholderAction("x!")),
        KeySpec(placeholderAction("x⁻¹"), placeholderAction("x!")),
        KeySpec(
            CalculatorAction.InsertText.InsertFunction("sin"),
            CalculatorAction.InsertText.InsertFunction("sin⁻¹", "asin"),
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertFunction("cos"),
            CalculatorAction.InsertText.InsertFunction("cos⁻¹", "acos"),
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertFunction("tan"),
            CalculatorAction.InsertText.InsertFunction("tan⁻¹", "atan"),
        ),
    ),
    listOf( // Row 5
        KeySpec(placeholderAction("STO"), placeholderAction("RECALL")),
        KeySpec(CalculatorAction.InsertText.InsertOperator("E"), CalculatorAction.MoveCursor(-1)),
        KeySpec(CalculatorAction.InsertText.PlainText("("), placeholderAction("Abs")),
        KeySpec(CalculatorAction.InsertText.PlainText(")"), CalculatorAction.InsertText.PlainText(",")),
        KeySpec(placeholderAction("S⇔D"), placeholderAction("ab/c")),
        KeySpec(placeholderAction("M+"), placeholderAction("M−")),
    ),
)

private val casioNumpadRows = listOf(
    listOf( // Row 6
        KeySpec(CalculatorAction.InsertText.InsertNumber("7"), placeholderAction("CONST")),
        KeySpec(CalculatorAction.InsertText.InsertNumber("8"), placeholderAction("CONV")),
        KeySpec(CalculatorAction.InsertText.InsertNumber("9"), placeholderAction("RESET")),
        KeySpec(CalculatorAction.DeleteChars(-1), placeholderAction("INS")),
        KeySpec(CalculatorAction.ClearAll, placeholderAction("OFF")),
    ),
    listOf( // Row 7
        KeySpec(CalculatorAction.InsertText.InsertNumber("4")),
        KeySpec(CalculatorAction.InsertText.InsertNumber("5")),
        KeySpec(CalculatorAction.InsertText.InsertNumber("6")),
        KeySpec(CalculatorAction.InsertMultiplicationSymbol, placeholderAction("nPr")),
        KeySpec(CalculatorAction.InsertDivisionSymbol, placeholderAction("nCr")),
    ),
    listOf( // Row 8
        KeySpec(CalculatorAction.InsertText.InsertNumber("1")),
        KeySpec(CalculatorAction.InsertText.InsertNumber("2")),
        KeySpec(CalculatorAction.InsertText.InsertNumber("3")),
        KeySpec(CalculatorAction.InsertText.InsertOperator("+"), placeholderAction("Pol")),
        KeySpec(CalculatorAction.InsertText.InsertOperator("−"), placeholderAction("Rec")),
    ),
    listOf( // Row 9
        KeySpec(CalculatorAction.InsertText.InsertNumber("0"), placeholderAction("Rnd")),
        KeySpec(CalculatorAction.InsertDecimalSymbol, placeholderAction("Ran#")),
        // The ×10ˣ function is available via the ENG key; this slot hosts π / e.
        KeySpec(CalculatorAction.InsertText.InsertConstant("π"), CalculatorAction.InsertText.InsertConstant("e")),
        KeySpec(CalculatorAction.InsertText.PlainText("Ans"), CalculatorAction.InsertText.InsertOperator("%")),
        KeySpec(CalculatorAction.InsertText.PlainText("="), placeholderAction("≈")),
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
            KeypadSection(rows = basicKeypadExtendedRows, weight = functionSectionWeight),
            KeypadSection(rows = basicKeypadNumpadRows),
        ),
        imeEnabled = false
    ),
    KeypadSpec(
        name = "Advanced",
        icon = Icons.Default.Science,
        sections = listOf(
            KeypadSection(rows = secondaryKeypadRows, weight = functionSectionWeight),
            KeypadSection(rows = primaryKeypadRows),
        ),
        imeEnabled = false
    ),
    KeypadSpec(
        name = "Keyboard",
        icon = Icons.Default.Keyboard,
        sections = listOf(
            KeypadSection(rows = primaryKeypadRows),
        ),
        imeEnabled = true
    )
)
