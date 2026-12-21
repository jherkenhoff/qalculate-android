package com.jherkenhoff.qalculate.model

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.em
import com.jherkenhoff.qalculate.model.CalculatorAction.InsertText

private fun superscriptSymbol(base: String, superscript: String) : AnnotatedString {
    return buildAnnotatedString {
        append(base)
        withStyle(SpanStyle(baselineShift = BaselineShift.Superscript, fontSize = 0.6.em)) {
            append(superscript)
        }
    }
}

object KeyLibrary {
    val NUMBER_0 = KeySpec(
        action = InsertText.InsertNumber("0"),
        shiftAction = InsertText.InsertNumber(superscriptSymbol("x", "0"), "⁰"),
    )
    val NUMBER_1 = KeySpec(
        action = InsertText.InsertNumber("1"),
        shiftAction = InsertText.InsertNumber(superscriptSymbol("x", "1"), "¹"),
    )
    val NUMBER_2 = KeySpec(
        action = InsertText.InsertNumber("2"),
        shiftAction = InsertText.InsertNumber(superscriptSymbol("x", "2"), "²"),
    )
    val NUMBER_3 = KeySpec(
        action = InsertText.InsertNumber("3"),
        shiftAction = InsertText.InsertNumber(superscriptSymbol("x", "3"), "³"),
    )
    val NUMBER_4 = KeySpec(
        action = InsertText.InsertNumber("4"),
        shiftAction = InsertText.InsertNumber(superscriptSymbol("x", "4"), "⁴"),
    )
    val NUMBER_5 = KeySpec(
        action = InsertText.InsertNumber("5"),
        shiftAction = InsertText.InsertNumber(superscriptSymbol("x", "5"), "⁵"),
    )
    val NUMBER_6 = KeySpec(
        action = InsertText.InsertNumber("6"),
        shiftAction = InsertText.InsertNumber(superscriptSymbol("x", "6"), "⁶"),
    )
    val NUMBER_7 = KeySpec(
        action = InsertText.InsertNumber("7"),
        shiftAction = InsertText.InsertNumber(superscriptSymbol("x", "7"), "⁷"),
    )
    val NUMBER_8 = KeySpec(
        action = InsertText.InsertNumber("8"),
        shiftAction = InsertText.InsertNumber(superscriptSymbol("x", "8"), "⁸"),
    )
    val NUMBER_9 = KeySpec(
        action = InsertText.InsertNumber("9"),
        shiftAction = InsertText.InsertNumber(superscriptSymbol("x", "9"), "⁹"),
    )

    val FUNCTION_LN = KeySpec(
        action = InsertText.InsertFunction("ln"),
        shiftAction = InsertText.InsertFunction("log"),
    )

    val BRACKET_OPEN = KeySpec(
        action = InsertText.PlainText("("),
        shiftAction = InsertText.PlainText("["),
    )
    val BRACKET_CLOSE = KeySpec(
        action = InsertText.PlainText(")"),
        shiftAction = InsertText.PlainText("]"),
    )
    val OPERATOR_PLUS = KeySpec(
        action = InsertText.InsertOperator("+"),
    )

    val OPERATOR_MINUS = KeySpec(
        action = InsertText.InsertOperator("−"),
    )

    val OPERATOR_MULTIPLY = KeySpec(
        action = CalculatorAction.InsertMultiplicationSymbol,
    )

    val OPERATOR_DIVISION = KeySpec(
        action = CalculatorAction.InsertDivisionSymbol,
    )

    val NUMBER_DECIMAL = KeySpec(
        action = CalculatorAction.InsertDecimalSymbol,
        shiftAction = InsertText.PlainText(AnnotatedString("␣"), " "),
    )

    val OPERATOR_POWER = KeySpec(
        action = InsertText.InsertOperator(superscriptSymbol("x", "y"), "^"),
    )
    val OPERATOR_SQRT = KeySpec(
        action = InsertText.InsertFunction("√", "sqrt"),
    )

    val OPERATOR_PLUS_MINUS = KeySpec(
        action = InsertText.InsertOperator("±"),
    )
    val calcKeyUnderscore = KeySpec(
        action = InsertText.PlainText("_"),
        shiftAction = InsertText.PlainText(";"),
    )
    val OPERATOR_EQUAL = KeySpec(
        action = InsertText.PlainText("="),
        shiftAction = InsertText.PlainText(","),
    )
    val NUMBER_PI = KeySpec(
        action = InsertText.InsertConstant("π"),
        shiftAction = InsertText.InsertConstant("e"),
    )
    val RETURN = KeySpec(
        action = CalculatorAction.SubmitCalculation,
        shiftAction = InsertText.PlainText("ans"),
    )
    val BACKSPACE = KeySpec(action = CalculatorAction.DeleteChars(-1))
    val CLEAR_ALL = KeySpec(action = CalculatorAction.ClearAll)

    val FUNCTION_INTEGRAL = KeySpec(action = InsertText.InsertFunction("∫", "integral"))
    val FUNCTION_DIFFERENTIAL = KeySpec(action = InsertText.InsertFunction("dx", "diff"))
    val FUNCTION_SUM = KeySpec(
        action = InsertText.InsertFunction("Σ", "sum"),
        shiftAction = InsertText.InsertFunction("Π", "product"),
    )
    val NUMBER_INFINITY = KeySpec(
        action = InsertText.InsertConstant("∞"),
        shiftAction = InsertText.PlainText("!"),
    )
    val NUMBER_IMAGINARY = KeySpec(
        action = InsertText.InsertConstant("i"),
        shiftAction = InsertText.PlainText("∠"),
    )
    val NUMBER_PERCENT = KeySpec(
        action = InsertText.InsertOperator("%"),
        shiftAction = InsertText.InsertOperator("±"),
    )
    val VARIABLE_X = KeySpec(
        action = InsertText.InsertVariable("x"),
        shiftAction = CalculatorAction.StoreAsVariable("x"),
    )
    val VARIABLE_Y = KeySpec(
        action = InsertText.InsertVariable("y"),
        shiftAction = CalculatorAction.StoreAsVariable("y"),
    )
    val VARIABLE_Z = KeySpec(
        action = InsertText.InsertVariable("z"),
        shiftAction = CalculatorAction.StoreAsVariable("z"),
    )
    val OPERATOR_E = KeySpec(
        action = InsertText.InsertOperator("E"),
    )

    val FUNCTION_SIN = KeySpec(
        action = InsertText.InsertFunction("sin"),
        shiftAction = InsertText.InsertFunction(superscriptSymbol("sin", "-1"), "asin"),
    )
    val FUNCTION_COS = KeySpec(
        action = InsertText.InsertFunction("cos"),
        shiftAction = InsertText.InsertFunction(superscriptSymbol("cos", "-1"), "acos"),
    )
    val FUNCTION_TAN = KeySpec(
        action = InsertText.InsertFunction("tan"),
        shiftAction = InsertText.InsertFunction(superscriptSymbol("tan", "-1"), "atan"),
    )

    val VARIABLE_SELECTOR = KeySpec(
        action = InsertText.InsertVariable("x"),
    )
}
