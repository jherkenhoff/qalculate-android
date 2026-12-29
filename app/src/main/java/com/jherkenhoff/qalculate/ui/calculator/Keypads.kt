package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.filled.PointOfSale
import com.jherkenhoff.qalculate.model.CalculatorAction
import com.jherkenhoff.qalculate.model.KeySpec
import com.jherkenhoff.qalculate.model.KeypadSection
import com.jherkenhoff.qalculate.model.KeypadSpec

private val casioFunctionRows = listOf(
    emptyList<KeySpec>()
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
            CalculatorAction.DeleteChars(1),
            KeySpec.Label.Text("⌫"),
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
            color = KeySpec.KeyColor.PRIMARY
        ),
        KeySpec(
            CalculatorAction.InsertText.InsertOperator("−"),
            KeySpec.Label.Text("−"),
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
