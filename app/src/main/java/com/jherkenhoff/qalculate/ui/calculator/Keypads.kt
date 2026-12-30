package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.filled.PointOfSale
import com.jherkenhoff.qalculate.model.CalculatorAction
import com.jherkenhoff.qalculate.model.KeySpec
import com.jherkenhoff.qalculate.model.KeypadSection
import com.jherkenhoff.qalculate.model.KeypadSpec
import com.jherkenhoff.qalculate.model.SelectionMenuType

private val casioFunctionRows = listOf(
    listOf(
        KeySpec(
            CalculatorAction.InsertText.PlainText("⌨"),
            KeySpec.Label.Text("⌨"),
            secondaryAction = CalculatorAction.OpenSelectionMenu(SelectionMenuType.KEY_LAYOUTS),
            secondaryLabel = KeySpec.Label.Text("LAYOUT"),
            color = KeySpec.KeyColor.TERTIARY
        ),
        KeySpec(
            CalculatorAction.InsertText.PlainText("="),
            KeySpec.Label.Text("="),
            secondaryAction = CalculatorAction.InsertText.InsertFunction("solve"),
            secondaryLabel = KeySpec.Label.Text("solve"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.InsertText.PlainText("Meter"),
            KeySpec.Label.Text("Meter"),
            secondaryAction = CalculatorAction.OpenSelectionMenu(SelectionMenuType.UNITS),
            secondaryLabel = KeySpec.Label.Text("UNIT"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertConstant("q_e"),
            KeySpec.Label.Text("q_e"),
            secondaryAction = CalculatorAction.OpenSelectionMenu(SelectionMenuType.CONSTANTS),
            secondaryLabel = KeySpec.Label.Text("CONST"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.InsertText.PlainText("€"),
            KeySpec.Label.Text("€"),
            secondaryAction = CalculatorAction.OpenSelectionMenu(SelectionMenuType.UNITS),
            secondaryLabel = KeySpec.Label.Text("UNIT"),
            color = KeySpec.KeyColor.SECONDARY
        ),
    ),
    listOf(
        KeySpec(
            CalculatorAction.InsertText.InsertFunction("∫"),
            KeySpec.Label.Text("∫"),
            secondaryAction = CalculatorAction.InsertText.PlainText("d/dx"),
            secondaryLabel = KeySpec.Label.Text("d/dx"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertFunction("Σ"),
            KeySpec.Label.Text("Σ"),
            secondaryAction = CalculatorAction.InsertText.InsertFunction("Π"),
            secondaryLabel = KeySpec.Label.Text("Π"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertFunction("nCr"),
            KeySpec.Label.Text("nCr"),
            secondaryAction = CalculatorAction.InsertText.InsertFunction("nPr"),
            secondaryLabel = KeySpec.Label.Text("nPr"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.InsertText.PlainText("2^"),
            KeySpec.Label.Text("2ˣ"),
            secondaryAction = CalculatorAction.InsertText.InsertOperator("mod"),
            secondaryLabel = KeySpec.Label.Text("mod"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.InsertText.PlainText("x!"),
            KeySpec.Label.Text("x!"),
            secondaryAction = CalculatorAction.InsertText.PlainText("Γ"),
            secondaryLabel = KeySpec.Label.Text("Γ"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertOperator("%"),
            KeySpec.Label.Text("%"),
            secondaryAction = CalculatorAction.InsertText.InsertOperator("‰"),
            secondaryLabel = KeySpec.Label.Text("‰"),
            color = KeySpec.KeyColor.SECONDARY
        ),
    ),
    listOf(
        KeySpec(
            CalculatorAction.InsertText.InsertConstant("i"),
            KeySpec.Label.Text("i"),
            secondaryAction = CalculatorAction.InsertText.PlainText("∠"),
            secondaryLabel = KeySpec.Label.Text("∠"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertFunction("Re"),
            KeySpec.Label.Text("Re"),
            secondaryAction = CalculatorAction.InsertText.InsertFunction("Im"),
            secondaryLabel = KeySpec.Label.Text("Im"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertConstant("π"),
            KeySpec.Label.Text("π"),
            secondaryAction = CalculatorAction.InsertText.InsertConstant("e"),
            secondaryLabel = KeySpec.Label.Text("e"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertFunction("sin"),
            KeySpec.Label.Text("sin"),
            secondaryAction = CalculatorAction.InsertText.InsertFunction("asin"),
            secondaryLabel = KeySpec.Label.Text("asin"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertFunction("cos"),
            KeySpec.Label.Text("cos"),
            secondaryAction = CalculatorAction.InsertText.InsertFunction("acos"),
            secondaryLabel = KeySpec.Label.Text("acos"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertFunction("tan"),
            KeySpec.Label.Text("tan"),
            secondaryAction = CalculatorAction.InsertText.InsertFunction("atan"),
            secondaryLabel = KeySpec.Label.Text("atan"),
            color = KeySpec.KeyColor.SECONDARY
        ),
    ),
    listOf(
        KeySpec(
            CalculatorAction.InsertText.InsertFunction("√", "sqrt"),
            KeySpec.Label.Text("√"),
            secondaryAction = CalculatorAction.InsertText.PlainText("ʸ√x"),
            secondaryLabel = KeySpec.Label.Text("ʸ√x"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.InsertText.PlainText("x^2"),
            KeySpec.Label.Text("x²"),
            secondaryAction = CalculatorAction.InsertText.PlainText("x^3"),
            secondaryLabel = KeySpec.Label.Text("x³"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.InsertText.PlainText("x^y"),
            KeySpec.Label.Text("xʸ"),
            secondaryAction = CalculatorAction.InsertText.InsertFunction("∛", "cbrt"),
            secondaryLabel = KeySpec.Label.Text("∛"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.InsertText.PlainText("1/x"),
            KeySpec.Label.Text("1/x"),
            secondaryAction = CalculatorAction.InsertText.InsertFunction("|x|", "abs"),
            secondaryLabel = KeySpec.Label.Text("|x|"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertFunction("ln"),
            KeySpec.Label.Text("ln"),
            secondaryAction = CalculatorAction.InsertText.PlainText("e^"),
            secondaryLabel = KeySpec.Label.Text("eˣ"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertFunction("log"),
            KeySpec.Label.Text("log"),
            secondaryAction = CalculatorAction.InsertText.PlainText("logₙ"),
            secondaryLabel = KeySpec.Label.Text("logₙ"),
            color = KeySpec.KeyColor.SECONDARY
        ),
    ),
    listOf(
        KeySpec(
            CalculatorAction.InsertText.InsertVariable("x"),
            KeySpec.Label.Text("x"),
            secondaryAction = CalculatorAction.OpenSelectionMenu(SelectionMenuType.VARIABLES),
            secondaryLabel = KeySpec.Label.Text("VAR"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.StoreAsVariable("x"),
            KeySpec.Label.Text("→ x"),
            secondaryAction = CalculatorAction.InsertText.PlainText("RCL"),
            secondaryLabel = KeySpec.Label.Text("RCL"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.InsertText.PlainText("("),
            KeySpec.Label.Text("("),
            secondaryAction = CalculatorAction.InsertText.PlainText("["),
            secondaryLabel = KeySpec.Label.Text("["),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.InsertText.PlainText(")"),
            KeySpec.Label.Text(")"),
            secondaryAction = CalculatorAction.InsertText.PlainText("]"),
            secondaryLabel = KeySpec.Label.Text("]"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.MoveCursor(-1),
            KeySpec.Label.Text("◀"),
            secondaryAction = CalculatorAction.MoveCursor(Int.MIN_VALUE),
            secondaryLabel = KeySpec.Label.Text("start"),
            color = KeySpec.KeyColor.SECONDARY
        ),
        KeySpec(
            CalculatorAction.MoveCursor(1),
            KeySpec.Label.Text("▶"),
            secondaryAction = CalculatorAction.MoveCursor(Int.MAX_VALUE),
            secondaryLabel = KeySpec.Label.Text("end"),
            color = KeySpec.KeyColor.SECONDARY
        ),
    ),
)

private val casioNumpadRows = listOf(
    listOf(
        KeySpec(
            CalculatorAction.InsertText.InsertNumber("7"),
            KeySpec.Label.Text("7"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertNumber("8"),
            KeySpec.Label.Text("8"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertNumber("9"),
            KeySpec.Label.Text("9"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.DeleteChars(-1),
            KeySpec.Label.Text("⌫"),
            secondaryAction = CalculatorAction.DeleteChars(1),
            secondaryLabel = KeySpec.Label.Text("DEL"),
            color = KeySpec.KeyColor.DANGER
        ),
        KeySpec(
            CalculatorAction.ClearAll,
            KeySpec.Label.Text("AC"),
            color = KeySpec.KeyColor.DANGER
        ),
    ),
    listOf(
        KeySpec(
            CalculatorAction.InsertText.InsertNumber("4"),
            KeySpec.Label.Text("4"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertNumber("5"),
            KeySpec.Label.Text("5"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertNumber("6"),
            KeySpec.Label.Text("6"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertOperator("*"),
            KeySpec.Label.Text("*"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertOperator("/"),
            KeySpec.Label.Text("/"),
            secondaryAction = CalculatorAction.InsertText.PlainText("1/"),
            secondaryLabel = KeySpec.Label.Text("□⁻¹"),
            color = KeySpec.KeyColor.PRIMARY
        ),
    ),
    listOf(
        KeySpec(
            CalculatorAction.InsertText.InsertNumber("1"),
            KeySpec.Label.Text("1"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertNumber("2"),
            KeySpec.Label.Text("2"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertNumber("3"),
            KeySpec.Label.Text("3"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertOperator("+"),
            KeySpec.Label.Text("+"),
            secondaryAction = CalculatorAction.InsertText.InsertOperator("±"),
            secondaryLabel = KeySpec.Label.Text("±"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertOperator("−"),
            KeySpec.Label.Text("−"),
            secondaryAction = CalculatorAction.InsertText.PlainText("-"),
            secondaryLabel = KeySpec.Label.Text("-□"),
            color = KeySpec.KeyColor.PRIMARY
        ),
    ),
    listOf(
        KeySpec(
            CalculatorAction.InsertText.InsertNumber("0"),
            KeySpec.Label.Text("0"),
            secondaryAction = CalculatorAction.InsertText.PlainText("Rnd"),
            secondaryLabel = KeySpec.Label.Text("Rnd"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.InsertDecimalSymbol,
            KeySpec.Label.Text("."),
            secondaryAction = CalculatorAction.InsertText.PlainText("Ran#"),
            secondaryLabel = KeySpec.Label.Text("Ran#"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertConstant("EXP"),
            KeySpec.Label.Text("EXP"),
            secondaryAction = CalculatorAction.InsertText.InsertConstant("e"),
            secondaryLabel = KeySpec.Label.Text("e"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.InsertText.PlainText("Ans"),
            KeySpec.Label.Text("Ans"),
            secondaryAction = CalculatorAction.InsertText.InsertOperator("%"),
            secondaryLabel = KeySpec.Label.Text("%"),
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.SubmitCalculation,
            KeySpec.Label.Icon(Icons.AutoMirrored.Filled.KeyboardReturn, "Submit"),
            secondaryAction = CalculatorAction.InsertText.PlainText("≈"),
            secondaryLabel = KeySpec.Label.Text("≈"),
            color = KeySpec.KeyColor.PRIMARY
        ),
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
    )
)
