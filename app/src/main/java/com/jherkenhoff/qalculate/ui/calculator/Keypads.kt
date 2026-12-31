package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Search
import com.jherkenhoff.qalculate.model.CalculatorAction
import com.jherkenhoff.qalculate.model.KeySpec
import com.jherkenhoff.qalculate.model.KeypadSection
import com.jherkenhoff.qalculate.model.KeypadSpec
import com.jherkenhoff.qalculate.model.SelectionMenuType
import com.jherkenhoff.qalculate.model.Settings

private val casioFunctionRows = listOf(
    listOf(
        KeySpec(
            CalculatorAction.Input.InsertText.plain("⌨"),
            KeySpec.Label.Text("⌨"),
            secondaryAction = CalculatorAction.OpenSelectionMenu(SelectionMenuType.KEY_LAYOUTS),
            secondaryLabel = KeySpec.Label.Text("LAYOUT"),
            color = KeySpec.KeyColor.TERTIARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.plain("="),
            KeySpec.Label.Text("="),
            secondaryAction = CalculatorAction.Input.InsertText.function("solve"),
            secondaryLabel = KeySpec.Label.Text("solve"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.plain("Meter"),
            KeySpec.Label.Text("Meter"),
            secondaryAction = CalculatorAction.OpenSelectionMenu(SelectionMenuType.UNITS),
            secondaryLabel = KeySpec.Label.Text("UNIT"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.constant("q_e"),
            KeySpec.Label.Text("q_e"),
            secondaryAction = CalculatorAction.OpenSelectionMenu(SelectionMenuType.CONSTANTS),
            secondaryLabel = KeySpec.Label.Text("CONST"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.plain("€"),
            KeySpec.Label.Text("€"),
            secondaryAction = CalculatorAction.OpenSelectionMenu(SelectionMenuType.UNITS),
            secondaryLabel = KeySpec.Label.Text("UNIT"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.OpenCatalog,
            KeySpec.Label.Icon(Icons.Filled.Search, "Open catalog"),
            color = KeySpec.KeyColor.TERTIARY
        ),
    ),
    listOf(
        KeySpec(
            CalculatorAction.Input.InsertText.function("∫"),
            KeySpec.Label.Text("∫"),
            secondaryAction = CalculatorAction.Input.InsertText.plain("d/dx"),
            secondaryLabel = KeySpec.Label.Text("d/dx"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.function("Σ"),
            KeySpec.Label.Text("Σ"),
            secondaryAction = CalculatorAction.Input.InsertText.function("Π"),
            secondaryLabel = KeySpec.Label.Text("Π"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.function("nCr"),
            KeySpec.Label.Text("nCr"),
            secondaryAction = CalculatorAction.Input.InsertText.function("nPr"),
            secondaryLabel = KeySpec.Label.Text("nPr"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.plain("2^"),
            KeySpec.Label.Text("2ˣ"),
            secondaryAction = CalculatorAction.Input.InsertText.operator("mod"),
            secondaryLabel = KeySpec.Label.Text("mod"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.plain("x!"),
            KeySpec.Label.Text("x!"),
            secondaryAction = CalculatorAction.Input.InsertText.plain("Γ"),
            secondaryLabel = KeySpec.Label.Text("Γ"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.operator("%"),
            KeySpec.Label.Text("%"),
            secondaryAction = CalculatorAction.Input.InsertText.operator("‰"),
            secondaryLabel = KeySpec.Label.Text("‰"),
            color = KeySpec.KeyColor.SECONDARY
        ),
    ),
    listOf(
        KeySpec(
            CalculatorAction.Input.InsertText.constant("i"),
            KeySpec.Label.Text("i"),
            secondaryAction = CalculatorAction.Input.InsertText.plain("∠"),
            secondaryLabel = KeySpec.Label.Text("∠"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.function("Re"),
            KeySpec.Label.Text("Re"),
            secondaryAction = CalculatorAction.Input.InsertText.function("Im"),
            secondaryLabel = KeySpec.Label.Text("Im"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.constant("π"),
            KeySpec.Label.Text("π"),
            secondaryAction = CalculatorAction.Input.InsertText.constant("e"),
            secondaryLabel = KeySpec.Label.Text("e"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.function("sin"),
            KeySpec.Label.Text("sin"),
            secondaryAction = CalculatorAction.Input.InsertText.function("asin"),
            secondaryLabel = KeySpec.Label.Text("asin"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.function("cos"),
            KeySpec.Label.Text("cos"),
            secondaryAction = CalculatorAction.Input.InsertText.function("acos"),
            secondaryLabel = KeySpec.Label.Text("acos"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.function("tan"),
            KeySpec.Label.Text("tan"),
            secondaryAction = CalculatorAction.Input.InsertText.function("atan"),
            secondaryLabel = KeySpec.Label.Text("atan"),
            color = KeySpec.KeyColor.SECONDARY
        ),
    ),
    listOf(
        KeySpec(
            CalculatorAction.Input.InsertText.function("sqrt"),
            KeySpec.Label.Text("√"),
            secondaryAction = CalculatorAction.Input.InsertText.plain("ʸ√x"),
            secondaryLabel = KeySpec.Label.Text("ʸ√x"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.plain("x^2"),
            KeySpec.Label.Text("x²"),
            secondaryAction = CalculatorAction.Input.InsertText.plain("x^3"),
            secondaryLabel = KeySpec.Label.Text("x³"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.plain("x^y"),
            KeySpec.Label.Text("xʸ"),
            secondaryAction = CalculatorAction.Input.InsertText.function("cbrt"),
            secondaryLabel = KeySpec.Label.Text("∛"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.Input.SurroundExpression("(1/", ")"),
            KeySpec.Label.Text("1/x"),
            secondaryAction = CalculatorAction.Input.InsertText.function("abs"),
            secondaryLabel = KeySpec.Label.Text("|x|"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.function("ln"),
            KeySpec.Label.Text("ln"),
            secondaryAction = CalculatorAction.Input.InsertText.plain("e^"),
            secondaryLabel = KeySpec.Label.Text("eˣ"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.function("log"),
            KeySpec.Label.Text("log"),
            secondaryAction = CalculatorAction.Input.InsertText.plain("logₙ"),
            secondaryLabel = KeySpec.Label.Text("logₙ"),
            color = KeySpec.KeyColor.SECONDARY
        ),
    ),
    listOf(
        KeySpec(
            CalculatorAction.Input.InsertText.variable("x"),
            KeySpec.Label.Text("x"),
            secondaryAction = CalculatorAction.OpenSelectionMenu(SelectionMenuType.VARIABLES),
            secondaryLabel = KeySpec.Label.Text("VAR"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.StoreAsVariable("x"),
            KeySpec.Label.Text("→ x"),
            secondaryAction = CalculatorAction.Input.InsertText.plain("RCL"),
            secondaryLabel = KeySpec.Label.Text("RCL"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.plain("("),
            KeySpec.Label.Text("("),
            secondaryAction = CalculatorAction.Input.InsertText.plain("["),
            secondaryLabel = KeySpec.Label.Text("["),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.plain(")"),
            KeySpec.Label.Text(")"),
            secondaryAction = CalculatorAction.Input.InsertText.plain("]"),
            secondaryLabel = KeySpec.Label.Text("]"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.Input.MoveCursor(-1),
            KeySpec.Label.Text("◀"),
            secondaryAction = CalculatorAction.Input.MoveCursor(Int.MIN_VALUE),
            secondaryLabel = KeySpec.Label.Text("start"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.Input.MoveCursor(1),
            KeySpec.Label.Text("▶"),
            secondaryAction = CalculatorAction.Input.MoveCursor(Int.MAX_VALUE),
            secondaryLabel = KeySpec.Label.Text("end"),
            color = KeySpec.KeyColor.SECONDARY
        ),
    ),
)

private fun casioNumpadRows(settings: Settings) = listOf(
    listOf(
        KeySpec(
            CalculatorAction.Input.InsertText.number("7"),
            KeySpec.Label.Text("7"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.number("8"),
            KeySpec.Label.Text("8"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.number("9"),
            KeySpec.Label.Text("9"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.Input.DeleteChars(-1),
            KeySpec.Label.Text("⌫"),
            secondaryAction = CalculatorAction.Input.DeleteChars(1),
            secondaryLabel = KeySpec.Label.Text("DEL"),
            color = KeySpec.KeyColor.DANGER
        ),
        KeySpec(
            CalculatorAction.Input.ClearAll,
            KeySpec.Label.Text("AC"),
            color = KeySpec.KeyColor.DANGER
        ),
    ),
    listOf(
        KeySpec(
            CalculatorAction.Input.InsertText.number("4"),
            KeySpec.Label.Text("4"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.number("5"),
            KeySpec.Label.Text("5"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.number("6"),
            KeySpec.Label.Text("6"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.operator(settings.getMultiplicationSignString()),
            KeySpec.Label.Text(settings.getMultiplicationSignString()),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.operator(settings.getDivisionSignString()),
            KeySpec.Label.Text(settings.getDivisionSignString()),
            secondaryAction = CalculatorAction.Input.SurroundExpression("1/(", ")"),
            secondaryLabel = KeySpec.Label.Text("□⁻¹"),
            color = KeySpec.KeyColor.PRIMARY
        ),
    ),
    listOf(
        KeySpec(
            CalculatorAction.Input.InsertText.number("1"),
            KeySpec.Label.Text("1"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.number("2"),
            KeySpec.Label.Text("2"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.number("3"),
            KeySpec.Label.Text("3"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.operator("+"),
            KeySpec.Label.Text("+"),
            secondaryAction = CalculatorAction.Input.InsertText.operator("±"),
            secondaryLabel = KeySpec.Label.Text("±"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.operator("−"),
            KeySpec.Label.Text("−"),
            secondaryAction = CalculatorAction.Input.SurroundExpression("-(", ")"),
            secondaryLabel = KeySpec.Label.Text("-□"),
            color = KeySpec.KeyColor.PRIMARY
        ),
    ),
    listOf(
        KeySpec(
            CalculatorAction.Input.InsertText.number("0"),
            KeySpec.Label.Text("0"),
            secondaryAction = CalculatorAction.Input.InsertText.plain("Rnd"),
            secondaryLabel = KeySpec.Label.Text("Rnd"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.plain(settings.getDecimalSeparatorString()),
            KeySpec.Label.Text(settings.getDecimalSeparatorString()),
            secondaryAction = CalculatorAction.Input.InsertText.plain("Ran#"),
            secondaryLabel = KeySpec.Label.Text("Ran#"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.constant("EXP"),
            KeySpec.Label.Text("EXP"),
            secondaryAction = CalculatorAction.Input.InsertText.constant("e"),
            secondaryLabel = KeySpec.Label.Text("e"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.Input.InsertText.plain("Ans"),
            KeySpec.Label.Text("Ans"),
            secondaryAction = CalculatorAction.Input.InsertText.operator("%"),
            secondaryLabel = KeySpec.Label.Text("%"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.SubmitCalculation,
            KeySpec.Label.Icon(Icons.AutoMirrored.Filled.KeyboardReturn, "Submit"),
            secondaryAction = CalculatorAction.Input.InsertText.plain("≈"),
            secondaryLabel = KeySpec.Label.Text("≈"),
            color = KeySpec.KeyColor.PRIMARY
        ),
    ),
)

// Function keys get a slightly smaller height than the number keys.
private val functionSectionWeight = 0.7f

fun keypads(settings: Settings): List<KeypadSpec> = listOf(
    KeypadSpec(
        name = "Casio",
        icon = Icons.Default.PointOfSale,
        sections = listOf(
            KeypadSection(rows = casioFunctionRows, weight = functionSectionWeight),
            KeypadSection(rows = casioNumpadRows(settings)),
        ),
        imeEnabled = false
    )
)
