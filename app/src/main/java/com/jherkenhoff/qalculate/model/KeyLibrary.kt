package com.jherkenhoff.qalculate.model

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.em

private fun superscriptSymbol(base: String, superscript: String) : AnnotatedString {
    return buildAnnotatedString {
        append(base)
        withStyle(SpanStyle(baselineShift = BaselineShift.Superscript, fontSize = 0.6.em)) {
            append(superscript)
        }
    }
}

object KeyLibrary {
    val NUMBER_0 = Key(
        action = CalculatorAction.InsertText("0"),
        shiftAction = CalculatorAction.InsertText(superscriptSymbol("x", "0"), "⁰"),
        role = KeyRole.NUMBER
    )
    val NUMBER_1 = Key(
        action = CalculatorAction.InsertText("1"),
        shiftAction = CalculatorAction.InsertText(superscriptSymbol("x", "1"), "¹"),
        role = KeyRole.NUMBER
    )
    val NUMBER_2 = Key(
        action = CalculatorAction.InsertText("2"),
        shiftAction = CalculatorAction.InsertText(superscriptSymbol("x", "2"), "²"),
        role = KeyRole.NUMBER
    )
    val NUMBER_3 = Key(
        action = CalculatorAction.InsertText("3"),
        shiftAction = CalculatorAction.InsertText(superscriptSymbol("x", "3"), "³"),
        role = KeyRole.NUMBER
    )
    val NUMBER_4 = Key(
        action = CalculatorAction.InsertText("4"),
        shiftAction = CalculatorAction.InsertText(superscriptSymbol("x", "4"), "⁴"),
        role = KeyRole.NUMBER
    )
    val NUMBER_5 = Key(
        action = CalculatorAction.InsertText("5"),
        shiftAction = CalculatorAction.InsertText(superscriptSymbol("x", "5"), "⁵"),
        role = KeyRole.NUMBER
    )
    val NUMBER_6 = Key(
        action = CalculatorAction.InsertText("6"),
        shiftAction = CalculatorAction.InsertText(superscriptSymbol("x", "6"), "⁶"),
        role = KeyRole.NUMBER
    )
    val NUMBER_7 = Key(
        action = CalculatorAction.InsertText("7"),
        shiftAction = CalculatorAction.InsertText(superscriptSymbol("x", "7"), "⁷"),
        role = KeyRole.NUMBER
    )
    val NUMBER_8 = Key(
        action = CalculatorAction.InsertText("8"),
        shiftAction = CalculatorAction.InsertText(superscriptSymbol("x", "8"), "⁸"),
        role = KeyRole.NUMBER
    )
    val NUMBER_9 = Key(
        action = CalculatorAction.InsertText("9"),
        shiftAction = CalculatorAction.InsertText(superscriptSymbol("x", "9"), "⁹"),
        role = KeyRole.NUMBER
    )

    val FUNCTION_LN = Key(
        action = CalculatorAction.InsertText.function("ln"),
        shiftAction = CalculatorAction.InsertText.function("log"),
        role = KeyRole.FUNCTION
    )

    val BRACKET_OPEN = Key(
        action = CalculatorAction.InsertText("("),
        shiftAction = CalculatorAction.InsertText("["),
        role = KeyRole.OPERATOR
    )
    val BRACKET_CLOSE = Key(
        action = CalculatorAction.InsertText(")"),
        shiftAction = CalculatorAction.InsertText("]"),
        role = KeyRole.OPERATOR
    )
    val OPERATOR_PLUS = Key(
        action = CalculatorAction.InsertText.operator("+"),
        role = KeyRole.OPERATOR
    )

    val OPERATOR_MINUS = Key(
        action = CalculatorAction.InsertText.operator("−"),
        role = KeyRole.OPERATOR
    )

    val OPERATOR_MULTIPLY = Key(
        action = CalculatorAction.InsertMultiplicationSymbol,
        role = KeyRole.OPERATOR
    )

    val OPERATOR_DIVISION = Key(
        action = CalculatorAction.InsertDivisionSymbol,
        role = KeyRole.OPERATOR
    )

    val NUMBER_DECIMAL = Key(
        action = CalculatorAction.InsertDecimalSymbol,
        shiftAction = CalculatorAction.InsertText(label = "␣", " "),
    )

    val OPERATOR_POWER = Key(
        action = CalculatorAction.InsertText.operator(superscriptSymbol("x", "y"), "^"),
        role = KeyRole.OPERATOR
    )
    val OPERATOR_SQRT = Key(
        action = CalculatorAction.InsertText.function("√", "sqrt"),
        role = KeyRole.FUNCTION
    )

    val OPERATOR_PLUS_MINUS = Key(
        action = CalculatorAction.InsertText.operator("±"),
        role = KeyRole.OPERATOR
    )
    val calcKeyUnderscore = Key(
        action = CalculatorAction.InsertText("_"),
        shiftAction = CalculatorAction.InsertText(";"),
        role = KeyRole.OPERATOR
    )
    val OPERATOR_EQUAL = Key(
        action = CalculatorAction.InsertText("="),
        shiftAction = CalculatorAction.InsertText(","),
        role = KeyRole.OPERATOR
    )
    val NUMBER_PI = Key(
        action = CalculatorAction.InsertText("π"),
        shiftAction = CalculatorAction.InsertText("e"),
        role = KeyRole.OPERATOR
    )
    val RETURN = Key(
        action = CalculatorAction.SubmitCalculation,
        shiftAction = CalculatorAction.InsertText("ans"),
        role = KeyRole.PRIMARY
    )
    val BACKSPACE = Key(action = CalculatorAction.DeleteChars(-1), role = KeyRole.DESTRUCTIVE)
    val CLEAR_ALL = Key(action = CalculatorAction.ClearAll, role = KeyRole.DESTRUCTIVE)

    val FUNCTION_INTEGRAL = Key(action = CalculatorAction.InsertText.function("∫", "integral"), role = KeyRole.FUNCTION)
    val FUNCTION_DIFFERENTIAL = Key(action = CalculatorAction.InsertText.function("dx", "diff"), role = KeyRole.FUNCTION)
    val FUNCTION_SUM = Key(
        action = CalculatorAction.InsertText.function("Σ", "sum"),
        shiftAction = CalculatorAction.InsertText.function("Π", "product"),
        role = KeyRole.FUNCTION
    )
    val NUMBER_INFINITY = Key(
        action = CalculatorAction.InsertText("∞"),
        shiftAction = CalculatorAction.InsertText("!"),
        role = KeyRole.OPERATOR
    )
    val NUMBER_IMAGINARY = Key(
        action = CalculatorAction.InsertText("i"),
        shiftAction = CalculatorAction.InsertText("∠"),
        role = KeyRole.OPERATOR
    )
    val NUMBER_PERCENT = Key(
        action = CalculatorAction.InsertText.operator("%"),
        shiftAction = CalculatorAction.InsertText.operator("±"),
        role = KeyRole.OPERATOR
    )
    val VARIABLE_X = Key(
        action = CalculatorAction.InsertText(label="X", preCursorText="x"),
        shiftAction = CalculatorAction.StoreAsVariable("x"),
        role= KeyRole.OPERATOR
    )
    val VARIABLE_Y = Key(
        action = CalculatorAction.InsertText(label="Y", preCursorText="y"),
        shiftAction = CalculatorAction.StoreAsVariable("y"),
        role = KeyRole.OPERATOR
    )
    val VARIABLE_Z = Key(
        action = CalculatorAction.InsertText(label="Z", preCursorText="z"),
        shiftAction = CalculatorAction.StoreAsVariable("z"),
        role = KeyRole.OPERATOR
    )
    val OPERATOR_E = Key(
        action = CalculatorAction.InsertText.operator("E"),
        role = KeyRole.OPERATOR
    )

    val FUNCTION_SIN = Key(
        action = CalculatorAction.InsertText.function("sin"),
        shiftAction = CalculatorAction.InsertText.function(superscriptSymbol("sin", "-1"), "asin"),
        role = KeyRole.FUNCTION
    )
    val FUNCTION_COS = Key(
        action = CalculatorAction.InsertText.function("cos"),
        shiftAction = CalculatorAction.InsertText.function(superscriptSymbol("cos", "-1"), "acos"),
        role = KeyRole.FUNCTION
    )
    val FUNCTION_TAN = Key(
        action = CalculatorAction.InsertText.function("tan"),
        shiftAction = CalculatorAction.InsertText.function(superscriptSymbol("tan", "-1"), "atan"),
        role = KeyRole.FUNCTION
    )

    val VARIABLE_SELECTOR = Key(
        action = CalculatorAction.InsertText(label="X", preCursorText = "x"),
        role = KeyRole.OPERATOR
    )
}
