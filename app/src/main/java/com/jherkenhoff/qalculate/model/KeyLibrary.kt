package com.jherkenhoff.qalculate.model

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.em
import com.jherkenhoff.qalculate.R

private fun superscriptSymbol(base: String, superscript: String) : AnnotatedString {
    return buildAnnotatedString {
        append(base)
        withStyle(SpanStyle(baselineShift = BaselineShift.Superscript, fontSize = 0.6.em)) {
            append(superscript)
        }
    }
}

object KeyLibrary {
    val NUMBER_0 = CalcKey.Default(
        clickAction = CalculatorAction.InsertText("0"),
        longClickAction = CalculatorAction.InsertText(superscriptSymbol("x", "0"), "⁰"),
        role = KeyRole.NUMBER
    )
    val NUMBER_1 = CalcKey.Default(
        clickAction = CalculatorAction.InsertText("1"),
        longClickAction = CalculatorAction.InsertText(superscriptSymbol("x", "1"), "¹"),
        role = KeyRole.NUMBER
    )
    val NUMBER_2 = CalcKey.Default(
        clickAction = CalculatorAction.InsertText("2"),
        longClickAction = CalculatorAction.InsertText(superscriptSymbol("x", "2"), "²"),
        role = KeyRole.NUMBER
    )
    val NUMBER_3 = CalcKey.Default(
        clickAction = CalculatorAction.InsertText("3"),
        longClickAction = CalculatorAction.InsertText(superscriptSymbol("x", "3"), "³"),
        role = KeyRole.NUMBER
    )
    val NUMBER_4 = CalcKey.Default(
        clickAction = CalculatorAction.InsertText("4"),
        longClickAction = CalculatorAction.InsertText(superscriptSymbol("x", "4"), "⁴"),
        role = KeyRole.NUMBER
    )
    val NUMBER_5 = CalcKey.Default(
        clickAction = CalculatorAction.InsertText("5"),
        longClickAction = CalculatorAction.InsertText(superscriptSymbol("x", "5"), "⁵"),
        role = KeyRole.NUMBER
    )
    val NUMBER_6 = CalcKey.Default(
        clickAction = CalculatorAction.InsertText("6"),
        longClickAction = CalculatorAction.InsertText(superscriptSymbol("x", "6"), "⁶"),
        role = KeyRole.NUMBER
    )
    val NUMBER_7 = CalcKey.Default(
        clickAction = CalculatorAction.InsertText("7"),
        longClickAction = CalculatorAction.InsertText(superscriptSymbol("x", "7"), "⁷"),
        role = KeyRole.NUMBER
    )
    val NUMBER_8 = CalcKey.Default(
        clickAction = CalculatorAction.InsertText("8"),
        longClickAction = CalculatorAction.InsertText(superscriptSymbol("x", "8"), "⁸"),
        role = KeyRole.NUMBER
    )
    val NUMBER_9 = CalcKey.Default(
        clickAction = CalculatorAction.InsertText("9"),
        longClickAction = CalculatorAction.InsertText(superscriptSymbol("x", "9"), "⁹"),
        role = KeyRole.NUMBER
    )

    val FUNCTION_LN = CalcKey.Default(
        clickAction = CalculatorAction.InsertText.function("ln"),
        longClickAction = CalculatorAction.InsertText.function("log"),
        role = KeyRole.OPERATOR
    )

    val BRACKET_OPEN = CalcKey.Default(
        clickAction = CalculatorAction.InsertText("("),
        longClickAction = CalculatorAction.InsertText("["),
        role = KeyRole.OPERATOR
    )
    val BRACKET_CLOSE = CalcKey.Default(
        clickAction = CalculatorAction.InsertText(")"),
        longClickAction = CalculatorAction.InsertText("]"),
        role = KeyRole.OPERATOR
    )
    val OPERATOR_PLUS = CalcKey.Default(
        clickAction = CalculatorAction.InsertText.operator("+"),
        role = KeyRole.OPERATOR
    )

    val OPERATOR_MINUS = CalcKey.Default(
        clickAction = CalculatorAction.InsertText.operator("−"),
        role = KeyRole.OPERATOR
    )

    val OPERATOR_MULTIPLY = CalcKey.Default(
        clickAction = CalculatorAction.InsertMultiplicationSymbol,
        role = KeyRole.OPERATOR
    )

    val OPERATOR_DIVISION = CalcKey.Default(
        clickAction = CalculatorAction.InsertDivisionSymbol,
        role = KeyRole.OPERATOR
    )

    val NUMBER_DECIMAL = CalcKey.Default(
        clickAction = CalculatorAction.InsertDecimalSymbol,
        longClickAction = CalculatorAction.InsertText(label = "␣", " "),
    )

    val OPERATOR_POWER = CalcKey.Default(
        clickAction = CalculatorAction.InsertText.operator(superscriptSymbol("x", "y"), "^"),
        role = KeyRole.OPERATOR
    )
    val OPERATOR_SQRT = CalcKey.Default(
        clickAction = CalculatorAction.InsertText.function("√", "sqrt"),
        role = KeyRole.OPERATOR
    )

    val OPERATOR_PLUS_MINUS = CalcKey.Default(
        clickAction = CalculatorAction.InsertText.operator("±"),
        role = KeyRole.OPERATOR
    )
    val calcKeyUnderscore = CalcKey.Default(
        clickAction = CalculatorAction.InsertText("_"),
        longClickAction = CalculatorAction.InsertText(";"),
        role = KeyRole.OPERATOR
    )
    val OPERATOR_EQUAL = CalcKey.Default(
        clickAction = CalculatorAction.InsertText("="),
        longClickAction = CalculatorAction.InsertText(","),
        role = KeyRole.OPERATOR
    )
    val NUMBER_PI = CalcKey.Default(
        clickAction = CalculatorAction.InsertText("π"),
        longClickAction = CalculatorAction.InsertText("e"),
        role = KeyRole.OPERATOR
    )
    val RETURN = CalcKey.Default(
        clickAction = CalculatorAction.SubmitCalculation,
        longClickAction = CalculatorAction.InsertText("ans", "ans", labelResId = R.string.key_ans),
        role = KeyRole.SYSTEM
    )
    val BACKSPACE = CalcKey.Default(clickAction = CalculatorAction.DeleteChars(-1), role = KeyRole.SYSTEM)
    val CLEAR_ALL = CalcKey.Default(clickAction = CalculatorAction.ClearAll, role = KeyRole.SYSTEM)

    val FUNCTION_INTEGRAL = CalcKey.Default(clickAction = CalculatorAction.InsertText.function("∫", "integral"), role = KeyRole.OPERATOR)
    val FUNCTION_DIFFERENTIAL = CalcKey.Default(clickAction = CalculatorAction.InsertText.function("dx", "diff"), role = KeyRole.OPERATOR)
    val FUNCTION_SUM = CalcKey.Default(
        clickAction = CalculatorAction.InsertText.function("Σ", "sum"),
        longClickAction = CalculatorAction.InsertText.function("Π", "product"),
        role = KeyRole.OPERATOR
    )
    val NUMBER_INFINITY = CalcKey.Default(
        clickAction = CalculatorAction.InsertText("∞"),
        longClickAction = CalculatorAction.InsertText("!"),
        role = KeyRole.OPERATOR
    )
    val NUMBER_IMAGINARY = CalcKey.Default(
        clickAction = CalculatorAction.InsertText("i"),
        longClickAction = CalculatorAction.InsertText("∠"),
        role = KeyRole.OPERATOR
    )
    val OPERATOR_COMPLEX = CalcKey.Selector(
        listOf(
            CalculatorAction.InsertText.function(R.string.key_abs, "abs"),
            CalculatorAction.InsertText.function(R.string.key_arg, "arg"),
            CalculatorAction.InsertText.function(R.string.key_real, "re"),
            CalculatorAction.InsertText.function(R.string.key_imag, "im"),
            CalculatorAction.InsertText.function(R.string.key_conj, "conj")
        ),
        2,
        role = KeyRole.OPERATOR
    )
    val NUMBER_PERCENT = CalcKey.Default(
        clickAction = CalculatorAction.InsertText.operator("%"),
        longClickAction = CalculatorAction.InsertText.operator("±"),
        role = KeyRole.OPERATOR
    )
    val VARIABLE_X = CalcKey.Default(
        clickAction = CalculatorAction.InsertText(label="X", preCursorText="x"),
        longClickAction = CalculatorAction.StoreAsVariable("x"),
        role= KeyRole.OPERATOR
    )
    val VARIABLE_Y = CalcKey.Default(
        clickAction = CalculatorAction.InsertText(label="Y", preCursorText="y"),
        longClickAction = CalculatorAction.StoreAsVariable("y"),
        role = KeyRole.OPERATOR
    )
    val VARIABLE_Z = CalcKey.Default(
        clickAction = CalculatorAction.InsertText(label="Z", preCursorText="z"),
        longClickAction = CalculatorAction.StoreAsVariable("z"),
        role = KeyRole.OPERATOR
    )
    val OPERATOR_E = CalcKey.Default(
        clickAction = CalculatorAction.InsertText.operator("E"),
        role = KeyRole.OPERATOR
    )

    val FUNCTION_SIN = CalcKey.Default(
        clickAction = CalculatorAction.InsertText.function("sin"),
        longClickAction = CalculatorAction.InsertText.function(superscriptSymbol("sin", "-1"), "asin"),
        role = KeyRole.OPERATOR
    )
    val FUNCTION_COS = CalcKey.Default(
        clickAction = CalculatorAction.InsertText.function("cos"),
        longClickAction = CalculatorAction.InsertText.function(superscriptSymbol("cos", "-1"), "acos"),
        role = KeyRole.OPERATOR
    )
    val FUNCTION_TAN = CalcKey.Default(
        clickAction = CalculatorAction.InsertText.function("tan"),
        longClickAction = CalculatorAction.InsertText.function(superscriptSymbol("tan", "-1"), "atan"),
        role = KeyRole.OPERATOR
    )

    val calcKeySiLength = CalcKey.Selector(
        listOf(
            CalculatorAction.InsertText.operator("nm"),
            CalculatorAction.InsertText.operator("um"),
            CalculatorAction.InsertText.operator("mm"),
            CalculatorAction.InsertText.operator("cm"),
            CalculatorAction.InsertText.operator("m"),
            CalculatorAction.InsertText.operator("km"),
        ),
        4,
        role= KeyRole.OPERATOR
    )

    val calcKeyImperialLength = CalcKey.Selector(
        listOf(
            CalculatorAction.InsertText.operator(R.string.unit_thou, "thou"),
            CalculatorAction.InsertText.operator(R.string.unit_inch, "in"),
            CalculatorAction.InsertText.operator(R.string.unit_foot, "ft"),
            CalculatorAction.InsertText.operator(R.string.unit_yard, "yd"),
            CalculatorAction.InsertText.operator(R.string.unit_mile, "mile"),
        ),
        1,
        role= KeyRole.OPERATOR
    )

    val calcKeyImperialWeight = CalcKey.Selector(
        listOf(
            CalculatorAction.InsertText.operator(R.string.unit_grain, "gr"),
            CalculatorAction.InsertText.operator(R.string.unit_ounce, "oz"),
            CalculatorAction.InsertText.operator(R.string.unit_pound, "lb"),
            CalculatorAction.InsertText.operator(R.string.unit_stone, "stone"),
        ),
        2,
        role= KeyRole.OPERATOR
    )

    val SI_PREFIX = CalcKey.Selector(
        listOf(
            CalculatorAction.InsertText.operator(R.string.unit_giga, "G"),
            CalculatorAction.InsertText.operator(R.string.unit_mega, "M"),
            CalculatorAction.InsertText.operator(R.string.unit_kilo, "k"),
            CalculatorAction.InsertText.operator(R.string.unit_milli, "m"),
            CalculatorAction.InsertText.operator(R.string.unit_micro, "µ"),
            CalculatorAction.InsertText.operator(R.string.unit_nano, "n"),
            CalculatorAction.InsertText.operator(R.string.unit_pico, "p"),
        ),
        2,
        role= KeyRole.OPERATOR
    )

    val VARIABLE_SELECTOR = CalcKey.Selector(
        listOf(
            CalculatorAction.InsertText(label="X", preCursorText = "x"),
            CalculatorAction.InsertText(label="Y", preCursorText = "y"),
            CalculatorAction.InsertText(label="Z", preCursorText = "z"),
        ),
        0,
        role= KeyRole.OPERATOR
    )

    val SI_UNITS = CalcKey.Selector(
        listOf(
            CalculatorAction.InsertText.operator(R.string.unit_ampere, "A"),
            CalculatorAction.InsertText.operator(R.string.unit_gram, "g"),
            CalculatorAction.InsertText.operator(R.string.unit_joule, "J"),
            CalculatorAction.InsertText.operator(R.string.unit_kelvin, "K"),
            CalculatorAction.InsertText.operator(R.string.unit_liter, "l"),
            CalculatorAction.InsertText.operator(R.string.unit_meter, "m"),
            CalculatorAction.InsertText.operator(R.string.unit_newton, "N"),
            CalculatorAction.InsertText.operator(R.string.unit_ohm, "Ω"),
            CalculatorAction.InsertText.operator(R.string.unit_pascal, "Pa"),
            CalculatorAction.InsertText.operator(R.string.unit_second, "s"),
            CalculatorAction.InsertText.operator(R.string.unit_volt, "V"),
            CalculatorAction.InsertText.operator(R.string.unit_watt, "W"),
        ),
        5,
        role= KeyRole.OPERATOR
    )
}
