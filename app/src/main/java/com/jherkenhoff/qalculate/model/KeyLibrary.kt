package com.jherkenhoff.qalculate.model

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.em
import com.jherkenhoff.qalculate.model.CalculatorAction.InsertText

internal fun superscriptSymbol(base: String, superscript: String) : AnnotatedString {
    return buildAnnotatedString {
        append(base)
        withStyle(SpanStyle(baselineShift = BaselineShift.Superscript, fontSize = 0.99.em)) {
            append(superscript)
        }
    }
}

object KeyLibrary {
    val NUMBER_0 = KeySpec(
        color = KeyColorSpec.PRIMARY,
        primaryAction = InsertText.InsertNumber("0"),
        secondaryAction = InsertText.InsertNumber(superscriptSymbol("x", "0"), "⁰"),
    )
    val NUMBER_1 = KeySpec(
        color = KeyColorSpec.PRIMARY,
        primaryAction = InsertText.InsertNumber("1"),
        secondaryAction = InsertText.InsertNumber(superscriptSymbol("x", "1"), "¹"),
    )
    val NUMBER_2 = KeySpec(
        color = KeyColorSpec.PRIMARY,
        primaryAction = InsertText.InsertNumber("2"),
        secondaryAction = InsertText.InsertNumber(superscriptSymbol("x", "2"), "²"),
    )
    val NUMBER_3 = KeySpec(
        color = KeyColorSpec.PRIMARY,
        primaryAction = InsertText.InsertNumber("3"),
        secondaryAction = InsertText.InsertNumber(superscriptSymbol("x", "3"), "³"),
    )
    val NUMBER_4 = KeySpec(
        color = KeyColorSpec.PRIMARY,
        primaryAction = InsertText.InsertNumber("4"),
        secondaryAction = InsertText.InsertNumber(superscriptSymbol("x", "4"), "⁴"),
    )
    val NUMBER_5 = KeySpec(
        color = KeyColorSpec.PRIMARY,
        primaryAction = InsertText.InsertNumber("5"),
        secondaryAction = InsertText.InsertNumber(superscriptSymbol("x", "5"), "⁵"),
    )
    val NUMBER_6 = KeySpec(
        color = KeyColorSpec.PRIMARY,
        primaryAction = InsertText.InsertNumber("6"),
        secondaryAction = InsertText.InsertNumber(superscriptSymbol("x", "6"), "⁶"),
    )
    val NUMBER_7 = KeySpec(
        color = KeyColorSpec.PRIMARY,
        primaryAction = InsertText.InsertNumber("7"),
        secondaryAction = InsertText.InsertNumber(superscriptSymbol("x", "7"), "⁷"),
    )
    val NUMBER_8 = KeySpec(
        color = KeyColorSpec.PRIMARY,
        primaryAction = InsertText.InsertNumber("8"),
        secondaryAction = InsertText.InsertNumber(superscriptSymbol("x", "8"), "⁸"),
    )
    val NUMBER_9 = KeySpec(
        color = KeyColorSpec.PRIMARY,
        primaryAction = InsertText.InsertNumber("9"),
        secondaryAction = InsertText.InsertNumber(superscriptSymbol("x", "9"), "⁹"),
    )

    val FUNCTION_LN = KeySpec(
        color = KeyColorSpec.TERTIARY,
        primaryAction = InsertText.InsertFunction("ln"),
        secondaryAction = InsertText.InsertFunction("log"),
    )

    val BRACKET_OPEN = KeySpec(
        color = KeyColorSpec.TERTIARY,
        primaryAction = InsertText.PlainText("("),
        secondaryAction = InsertText.PlainText("["),
    )
    val BRACKET_CLOSE = KeySpec(
        color = KeyColorSpec.TERTIARY,
        primaryAction = InsertText.PlainText(")"),
        secondaryAction = InsertText.PlainText("]"),
    )
    val OPERATOR_PLUS = KeySpec(
        color = KeyColorSpec.SECONDARY,
        primaryAction = InsertText.InsertOperator("+"),
    )

    val OPERATOR_MINUS = KeySpec(
        color = KeyColorSpec.SECONDARY,
        primaryAction = InsertText.InsertOperator("−"),
    )

    val OPERATOR_MULTIPLY = KeySpec(
        color = KeyColorSpec.SECONDARY,
        primaryAction = CalculatorAction.InsertMultiplicationSymbol,
    )

    val OPERATOR_DIVISION = KeySpec(
        color = KeyColorSpec.SECONDARY,
        primaryAction = CalculatorAction.InsertDivisionSymbol,
    )

    val NUMBER_DECIMAL = KeySpec(
        color = KeyColorSpec.PRIMARY,
        primaryAction = CalculatorAction.InsertDecimalSymbol,
        secondaryAction = InsertText.PlainText(AnnotatedString("␣"), " "),
    )

    val OPERATOR_POWER = KeySpec(
        color = KeyColorSpec.TERTIARY,
        primaryAction = InsertText.InsertOperator(superscriptSymbol("x", "y"), "^"),
    )
    val OPERATOR_SQRT = KeySpec(
        color = KeyColorSpec.TERTIARY,
        primaryAction = InsertText.InsertFunction("√", "sqrt"),
    )

    val OPERATOR_PLUS_MINUS = KeySpec(
        color = KeyColorSpec.PRIMARY,
        primaryAction = InsertText.InsertOperator("±"),
    )
    val calcKeyUnderscore = KeySpec(
        color = KeyColorSpec.PRIMARY,
        primaryAction = InsertText.PlainText("_"),
        secondaryAction = InsertText.PlainText(";"),
    )
    val OPERATOR_EQUAL = KeySpec(
        color = KeyColorSpec.SECONDARY,
        primaryAction = InsertText.PlainText("="),
        secondaryAction = InsertText.PlainText(","),
    )
    val NUMBER_PI = KeySpec(
        color = KeyColorSpec.PRIMARY,
        primaryAction = InsertText.InsertConstant("π"),
        secondaryAction = InsertText.InsertConstant("e"),
    )
    val RETURN = KeySpec(
        color = KeyColorSpec.SECONDARY,
        primaryAction = CalculatorAction.SubmitCalculation,
        secondaryAction = InsertText.PlainText("ans"),
    )
    val BACKSPACE = KeySpec(primaryAction = CalculatorAction.DeleteChars(-1), color = KeyColorSpec.DANGER)
    val CLEAR_ALL = KeySpec(primaryAction = CalculatorAction.ClearAll, color = KeyColorSpec.DANGER)

    val FUNCTION_INTEGRAL = KeySpec(primaryAction = InsertText.InsertFunction("∫", "integral"), color = KeyColorSpec.TERTIARY)
    val FUNCTION_DIFFERENTIAL = KeySpec(primaryAction = InsertText.InsertFunction("dx", "diff"), color = KeyColorSpec.TERTIARY)
    val FUNCTION_SUM = KeySpec(
        color = KeyColorSpec.TERTIARY,
        primaryAction = InsertText.InsertFunction("Σ", "sum"),
        secondaryAction = InsertText.InsertFunction("Π", "product"),
    )
    val NUMBER_INFINITY = KeySpec(
        color = KeyColorSpec.PRIMARY,
        primaryAction = InsertText.InsertConstant("∞"),
        secondaryAction = InsertText.PlainText("!"),
    )
    val NUMBER_IMAGINARY = KeySpec(
        color = KeyColorSpec.PRIMARY,
        primaryAction = InsertText.InsertConstant("i"),
        secondaryAction = InsertText.PlainText("∠"),
    )
    val NUMBER_PERCENT = KeySpec(
        color = KeyColorSpec.SECONDARY,
        primaryAction = InsertText.InsertOperator("%"),
        secondaryAction = InsertText.InsertOperator("±"),
    )
    val VARIABLE_X = KeySpec(
        color = KeyColorSpec.TERTIARY,
        primaryAction = InsertText.InsertVariable("x"),
        secondaryAction = CalculatorAction.StoreAsVariable("x"),
    )
    val VARIABLE_Y = KeySpec(
        color = KeyColorSpec.TERTIARY,
        primaryAction = InsertText.InsertVariable("y"),
        secondaryAction = CalculatorAction.StoreAsVariable("y"),
    )
    val VARIABLE_Z = KeySpec(
        color = KeyColorSpec.TERTIARY,
        primaryAction = InsertText.InsertVariable("z"),
        secondaryAction = CalculatorAction.StoreAsVariable("z"),
    )
    val OPERATOR_E = KeySpec(
        color = KeyColorSpec.PRIMARY,
        primaryAction = InsertText.InsertOperator("E"),
    )

    val FUNCTION_SIN = KeySpec(
        color = KeyColorSpec.TERTIARY,
        primaryAction = InsertText.InsertFunction("sin"),
        secondaryAction = InsertText.InsertFunction(superscriptSymbol("sin", "-1"), "asin"),
    )
    val FUNCTION_COS = KeySpec(
        color = KeyColorSpec.TERTIARY,
        primaryAction = InsertText.InsertFunction("cos"),
        secondaryAction = InsertText.InsertFunction(superscriptSymbol("cos", "-1"), "acos"),
    )
    val FUNCTION_TAN = KeySpec(
        color = KeyColorSpec.TERTIARY,
        primaryAction = InsertText.InsertFunction("tan"),
        secondaryAction = InsertText.InsertFunction(superscriptSymbol("tan", "-1"), "atan"),
    )

    val VARIABLE_SELECTOR = KeySpec(
        color = KeyColorSpec.TERTIARY,
        primaryAction = InsertText.InsertVariable("x"),
    )
}
