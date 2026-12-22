package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Science
import com.jherkenhoff.qalculate.model.CalculatorAction
import com.jherkenhoff.qalculate.model.KeyLibrary
import com.jherkenhoff.qalculate.model.KeySpec
import com.jherkenhoff.qalculate.model.KeypadSpec
import com.jherkenhoff.qalculate.model.KeypadSection


private val basicKeypadExtendedRows = listOf(
    listOf(
        KeySpec(
            primaryAction = CalculatorAction.SwitchKeypadLayout(0),
        ),
        KeySpec(
            primaryAction = CalculatorAction.SwitchKeypadLayout(1),
        ),
        KeySpec(
            primaryAction = CalculatorAction.SwitchKeypadLayout(2),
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
            primaryAction = CalculatorAction.SwitchKeypadLayout(0),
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
            primaryAction = CalculatorAction.SwitchKeypadLayout(0),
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

// Function keys get a slightly smaller height than the number keys.
private val functionSectionWeight = 0.7f

val keypads = listOf(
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
    ),
)
