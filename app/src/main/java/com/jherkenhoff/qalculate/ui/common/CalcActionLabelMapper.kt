package com.jherkenhoff.qalculate.ui.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import com.jherkenhoff.qalculate.R
import com.jherkenhoff.qalculate.model.CalculatorAction
import com.jherkenhoff.qalculate.ui.calculator.CalculatorKeyButtonActionLabel
import com.jherkenhoff.qalculate.model.UserPreferences
import com.jherkenhoff.qalculate.ui.calculator.CalculatorKeyButtonActionLabel.*

class CalcActionLabelMapper (
    private val userPreferences: UserPreferences
) {
    operator fun invoke(action: CalculatorAction) : CalculatorKeyButtonActionLabel {
        return when (action) {
            is CalculatorAction.ClearAll -> Resource(R.string.key_clear_all)
            is CalculatorAction.DeleteChars -> {
                if (action.nChars < 0) Icon(
                    Icons.AutoMirrored.Filled.Backspace,
                    descriptionRes = R.string.key_backspace
                )
                else Resource(R.string.key_del)
            }
            is CalculatorAction.InsertText -> action.labelResId?.let { Resource(it) } ?: Text(action.label)
            is CalculatorAction.MoveCursor -> {
                if (action.nChars < 0)
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, descriptionRes = R.string.cd_move_cursor_left)
                else
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, descriptionRes = R.string.cd_move_cursor_right)
            }
            is CalculatorAction.SubmitCalculation -> Icon(
                Icons.AutoMirrored.Filled.KeyboardReturn,
                descriptionRes = R.string.key_return
            )
            is CalculatorAction.TraverseHistory -> {
                if (action.nEntries < 0)
                    Icon(Icons.AutoMirrored.Filled.Undo, descriptionRes = R.string.cd_undo)
                else
                    Icon(Icons.AutoMirrored.Filled.Redo, descriptionRes = R.string.cd_redo)
            }
            is CalculatorAction.InsertDivisionSymbol -> Text(userPreferences.getDivisionSignString())
            is CalculatorAction.InsertMultiplicationSymbol -> Text(userPreferences.getMultiplicationSignString())
            is CalculatorAction.InsertDecimalSymbol -> Text(userPreferences.getDecimalSeparatorString())
            is CalculatorAction.StoreAsVariable -> Text("→ ${action.name}")
            is CalculatorAction.AddCalculation -> Resource(
                if (action.direction == CalculatorAction.AddCalculation.Direction.ABOVE) R.string.action_add_above
                else R.string.action_add_below
            )
            is CalculatorAction.DeleteCalculation -> Resource(R.string.action_delete)
        }
    }
}