package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Science
import com.jherkenhoff.qalculate.model.CalcKey
import com.jherkenhoff.qalculate.model.KeyLibrary
import com.jherkenhoff.qalculate.model.KeypadDefinition
import com.jherkenhoff.qalculate.model.KeypadKeySpec

private fun key(key: CalcKey, columnSpan: Int = 1) = KeypadKeySpec(key, columnSpan)

private val basicKeypadExtendedRows = listOf(
    listOf(
        key(KeyLibrary.FUNCTION_SIN),
        key(KeyLibrary.FUNCTION_COS),
        key(KeyLibrary.FUNCTION_TAN),
        key(KeyLibrary.FUNCTION_LN),
        key(KeyLibrary.NUMBER_PI),
        key(KeyLibrary.NUMBER_PERCENT),
    ),
    listOf(
        key(KeyLibrary.VARIABLE_SELECTOR),
        key(KeyLibrary.OPERATOR_EQUAL),
        key(KeyLibrary.BRACKET_OPEN),
        key(KeyLibrary.BRACKET_CLOSE),
        key(KeyLibrary.OPERATOR_POWER),
        key(KeyLibrary.OPERATOR_SQRT),
    ),
)

private val basicKeypadNumpadRows = listOf(
    listOf(
        key(KeyLibrary.NUMBER_7),
        key(KeyLibrary.NUMBER_8),
        key(KeyLibrary.NUMBER_9),
        key(KeyLibrary.BACKSPACE),
        key(KeyLibrary.CLEAR_ALL),
    ),
    listOf(
        key(KeyLibrary.NUMBER_4),
        key(KeyLibrary.NUMBER_5),
        key(KeyLibrary.NUMBER_6),
        key(KeyLibrary.OPERATOR_MULTIPLY),
        key(KeyLibrary.OPERATOR_DIVISION),
    ),
    listOf(
        key(KeyLibrary.NUMBER_1),
        key(KeyLibrary.NUMBER_2),
        key(KeyLibrary.NUMBER_3),
        key(KeyLibrary.OPERATOR_PLUS),
        key(KeyLibrary.OPERATOR_MINUS),
    ),
    listOf(
        key(KeyLibrary.NUMBER_0),
        key(KeyLibrary.NUMBER_DECIMAL),
        key(KeyLibrary.OPERATOR_E),
        key(KeyLibrary.RETURN, columnSpan = 2),
    ),
)

private val primaryKeypadRows = listOf(
    listOf(
        key(KeyLibrary.NUMBER_PERCENT),
        key(KeyLibrary.NUMBER_PI),
        key(KeyLibrary.NUMBER_7),
        key(KeyLibrary.NUMBER_8),
        key(KeyLibrary.NUMBER_9),
        key(KeyLibrary.BACKSPACE),
        key(KeyLibrary.CLEAR_ALL),
    ),
    listOf(
        key(KeyLibrary.OPERATOR_SQRT),
        key(KeyLibrary.OPERATOR_POWER),
        key(KeyLibrary.NUMBER_4),
        key(KeyLibrary.NUMBER_5),
        key(KeyLibrary.NUMBER_6),
        key(KeyLibrary.OPERATOR_MULTIPLY),
        key(KeyLibrary.OPERATOR_DIVISION),
    ),
    listOf(
        key(KeyLibrary.BRACKET_OPEN),
        key(KeyLibrary.BRACKET_CLOSE),
        key(KeyLibrary.NUMBER_1),
        key(KeyLibrary.NUMBER_2),
        key(KeyLibrary.NUMBER_3),
        key(KeyLibrary.OPERATOR_PLUS),
        key(KeyLibrary.OPERATOR_MINUS),
    ),
    listOf(
        key(KeyLibrary.calcKeyUnderscore),
        key(KeyLibrary.OPERATOR_EQUAL),
        key(KeyLibrary.NUMBER_0),
        key(KeyLibrary.NUMBER_DECIMAL),
        key(KeyLibrary.OPERATOR_E),
        key(KeyLibrary.RETURN, columnSpan = 2),
    ),
)

private val secondaryKeypadRows = listOf(
    listOf(
        key(KeyLibrary.VARIABLE_X),
        key(KeyLibrary.VARIABLE_Y),
        key(KeyLibrary.VARIABLE_Z),
        key(KeyLibrary.SI_PREFIX),
        key(KeyLibrary.SI_UNITS),
    ),
    listOf(
        key(KeyLibrary.FUNCTION_INTEGRAL),
        key(KeyLibrary.FUNCTION_DIFFERENTIAL),
        key(KeyLibrary.FUNCTION_SUM),
        key(KeyLibrary.NUMBER_IMAGINARY),
        key(KeyLibrary.OPERATOR_COMPLEX),
    ),
    listOf(
        key(KeyLibrary.FUNCTION_SIN),
        key(KeyLibrary.FUNCTION_COS),
        key(KeyLibrary.FUNCTION_TAN),
        key(KeyLibrary.FUNCTION_LN),
        key(KeyLibrary.NUMBER_INFINITY),
    ),
)

val keypads = listOf(
    KeypadDefinition(
        name = "Basic",
        icon = Icons.Default.Calculate,
        rows = basicKeypadExtendedRows + basicKeypadNumpadRows,
        imeEnabled = false
    ),
    KeypadDefinition(
        name = "Advanced",
        icon = Icons.Default.Science,
        rows = secondaryKeypadRows + primaryKeypadRows,
        imeEnabled = false
    ),
    KeypadDefinition(
        name = "Keyboard",
        icon = Icons.Default.Keyboard,
        rows = primaryKeypadRows,
        imeEnabled = true
    ),
)
