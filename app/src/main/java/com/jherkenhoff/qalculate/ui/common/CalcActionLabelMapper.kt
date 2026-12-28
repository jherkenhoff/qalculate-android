package com.jherkenhoff.qalculate.ui.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import com.jherkenhoff.qalculate.model.CalculatorAction
import com.jherkenhoff.qalculate.model.KeypadSpec
import com.jherkenhoff.qalculate.model.SelectionMenuType
import com.jherkenhoff.qalculate.ui.calculator.CalculatorKeyButtonActionLabel
import com.jherkenhoff.qalculate.model.Settings
import com.jherkenhoff.qalculate.ui.calculator.CalculatorKeyButtonActionLabel.*

class CalcActionLabelMapper (
    private val settings: Settings,
    private val keypads: List<KeypadSpec>
) {
    operator fun invoke(action: CalculatorAction) : CalculatorKeyButtonActionLabel {
        return when (action) {
            is CalculatorAction.ClearAll -> Text("AC")
            is CalculatorAction.DeleteChars -> {
                if (action.nChars < 0) Icon(
                    Icons.AutoMirrored.Filled.Backspace,
                    null
                )
                else Text("DEL")
            }
            is CalculatorAction.InsertText -> Text(action.label)
            is CalculatorAction.MoveCursor -> {
                if (action.nChars < 0)
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null)
                else
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null)
            }
            is CalculatorAction.SubmitCalculation -> Icon(
                Icons.AutoMirrored.Filled.KeyboardReturn,
                null
            )
            is CalculatorAction.TraverseHistory -> {
                if (action.nEntries < 0)
                    Icon(Icons.AutoMirrored.Filled.Undo, "Undo")
                else
                    Icon(Icons.AutoMirrored.Filled.Redo, "Redo")
            }
            is CalculatorAction.InsertDivisionSymbol -> Text(settings.getDivisionSignString())
            is CalculatorAction.InsertMultiplicationSymbol -> Text(settings.getMultiplicationSignString())
            is CalculatorAction.InsertDecimalSymbol -> Text(settings.getDecimalSeparatorString())
            is CalculatorAction.StoreAsVariable -> Text("→ ${action.name}")
            is CalculatorAction.DeleteCalculation -> Text("Delete")
            is CalculatorAction.SwitchKeypad -> Icon(keypads[action.id].icon, keypads[action.id].name)
            is CalculatorAction.OpenSelectionMenu -> when (action.type) {
                SelectionMenuType.CONSTANTS -> Text("CONST")
                SelectionMenuType.VARIABLES -> Text("VAR")
                SelectionMenuType.KEY_LAYOUTS -> Text("LAYOUT")
                SelectionMenuType.UNITS -> Text("UNIT")
                SelectionMenuType.FUNCTIONS -> Text("FUNC")
            }
        }
    }
}