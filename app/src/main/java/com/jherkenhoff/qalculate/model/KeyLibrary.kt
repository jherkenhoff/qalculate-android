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
        primaryAction = InsertText.InsertNumber("0"),
        secondaryAction = InsertText.InsertNumber(superscriptSymbol("x", "0"), "⁰"),
    )
    val NUMBER_1 = KeySpec(
        primaryAction = InsertText.InsertNumber("1"),
        secondaryAction = InsertText.InsertNumber(superscriptSymbol("x", "1"), "¹"),
    )
    val NUMBER_2 = KeySpec(
        primaryAction = InsertText.InsertNumber("2"),
        secondaryAction = InsertText.InsertNumber(superscriptSymbol("x", "2"), "²"),
    )
    val NUMBER_3 = KeySpec(
        primaryAction = InsertText.InsertNumber("3"),
        secondaryAction = InsertText.InsertNumber(superscriptSymbol("x", "3"), "³"),
    )
    val NUMBER_4 = KeySpec(
        primaryAction = InsertText.InsertNumber("4"),
        secondaryAction = InsertText.InsertNumber(superscriptSymbol("x", "4"), "⁴"),
    )
    val NUMBER_5 = KeySpec(
        primaryAction = InsertText.InsertNumber("5"),
        secondaryAction = InsertText.InsertNumber(superscriptSymbol("x", "5"), "⁵"),
    )
    val NUMBER_6 = KeySpec(
        primaryAction = InsertText.InsertNumber("6"),
        secondaryAction = InsertText.InsertNumber(superscriptSymbol("x", "6"), "⁶"),
    )
    val NUMBER_7 = KeySpec(
        primaryAction = InsertText.InsertNumber("7"),
        secondaryAction = InsertText.InsertNumber(superscriptSymbol("x", "7"), "⁷"),
    )
    val NUMBER_8 = KeySpec(
        primaryAction = InsertText.InsertNumber("8"),
        secondaryAction = InsertText.InsertNumber(superscriptSymbol("x", "8"), "⁸"),
    )
    val NUMBER_9 = KeySpec(
        primaryAction = InsertText.InsertNumber("9"),
        secondaryAction = InsertText.InsertNumber(superscriptSymbol("x", "9"), "⁹"),
    )

    val FUNCTION_LN = KeySpec(
        primaryAction = InsertText.InsertFunction("ln"),
        secondaryAction = InsertText.InsertFunction("log"),
    )

    val BRACKET_OPEN = KeySpec(
        primaryAction = InsertText.PlainText("("),
        secondaryAction = InsertText.PlainText("["),
    )
    val BRACKET_CLOSE = KeySpec(
        primaryAction = InsertText.PlainText(")"),
        secondaryAction = InsertText.PlainText("]"),
    )
    val OPERATOR_PLUS = KeySpec(
        primaryAction = InsertText.InsertOperator("+"),
    )

    val OPERATOR_MINUS = KeySpec(
        primaryAction = InsertText.InsertOperator("−"),
    )

    val OPERATOR_MULTIPLY = KeySpec(
        primaryAction = CalculatorAction.InsertMultiplicationSymbol,
    )

    val OPERATOR_DIVISION = KeySpec(
        primaryAction = CalculatorAction.InsertDivisionSymbol,
    )

    val NUMBER_DECIMAL = KeySpec(
        primaryAction = CalculatorAction.InsertDecimalSymbol,
        secondaryAction = InsertText.PlainText(AnnotatedString("␣"), " "),
    )

    val OPERATOR_POWER = KeySpec(
        primaryAction = InsertText.InsertOperator(superscriptSymbol("x", "y"), "^"),
    )
    val OPERATOR_SQRT = KeySpec(
        primaryAction = InsertText.InsertFunction("√", "sqrt"),
    )

    val OPERATOR_PLUS_MINUS = KeySpec(
        primaryAction = InsertText.InsertOperator("±"),
    )
    val calcKeyUnderscore = KeySpec(
        primaryAction = InsertText.PlainText("_"),
        secondaryAction = InsertText.PlainText(";"),
    )
    val OPERATOR_EQUAL = KeySpec(
        primaryAction = InsertText.PlainText("="),
        secondaryAction = InsertText.PlainText(","),
    )
    val NUMBER_PI = KeySpec(
        primaryAction = InsertText.InsertConstant("π"),
        secondaryAction = InsertText.InsertConstant("e"),
    )
    val RETURN = KeySpec(
        primaryAction = CalculatorAction.SubmitCalculation,
        secondaryAction = InsertText.PlainText("ans"),
    )
    val BACKSPACE = KeySpec(primaryAction = CalculatorAction.DeleteChars(-1))
    val CLEAR_ALL = KeySpec(primaryAction = CalculatorAction.ClearAll)

    val FUNCTION_INTEGRAL = KeySpec(primaryAction = InsertText.InsertFunction("∫", "integral"))
    val FUNCTION_DIFFERENTIAL = KeySpec(primaryAction = InsertText.InsertFunction("dx", "diff"))
    val FUNCTION_SUM = KeySpec(
        primaryAction = InsertText.InsertFunction("Σ", "sum"),
        secondaryAction = InsertText.InsertFunction("Π", "product"),
    )
    val NUMBER_INFINITY = KeySpec(
        primaryAction = InsertText.InsertConstant("∞"),
        secondaryAction = InsertText.PlainText("!"),
    )
    val NUMBER_IMAGINARY = KeySpec(
        primaryAction = InsertText.InsertConstant("i"),
        secondaryAction = InsertText.PlainText("∠"),
    )
    val NUMBER_PERCENT = KeySpec(
        primaryAction = InsertText.InsertOperator("%"),
        secondaryAction = InsertText.InsertOperator("±"),
    )
    val VARIABLE_X = KeySpec(
        primaryAction = InsertText.InsertVariable("x"),
        secondaryAction = CalculatorAction.StoreAsVariable("x"),
    )
    val VARIABLE_Y = KeySpec(
        primaryAction = InsertText.InsertVariable("y"),
        secondaryAction = CalculatorAction.StoreAsVariable("y"),
    )
    val VARIABLE_Z = KeySpec(
        primaryAction = InsertText.InsertVariable("z"),
        secondaryAction = CalculatorAction.StoreAsVariable("z"),
    )
    val OPERATOR_E = KeySpec(
        primaryAction = InsertText.InsertOperator("E"),
    )

    val FUNCTION_SIN = KeySpec(
        primaryAction = InsertText.InsertFunction("sin"),
        secondaryAction = InsertText.InsertFunction(superscriptSymbol("sin", "-1"), "asin"),
    )
    val FUNCTION_COS = KeySpec(
        primaryAction = InsertText.InsertFunction("cos"),
        secondaryAction = InsertText.InsertFunction(superscriptSymbol("cos", "-1"), "acos"),
    )
    val FUNCTION_TAN = KeySpec(
        primaryAction = InsertText.InsertFunction("tan"),
        secondaryAction = InsertText.InsertFunction(superscriptSymbol("tan", "-1"), "atan"),
    )

    val VARIABLE_SELECTOR = KeySpec(
        primaryAction = InsertText.InsertVariable("x"),
    )
}
