package com.jherkenhoff.qalculate.model

enum class SelectionMenuType { CONSTANTS, VARIABLES, UNITS, FUNCTIONS, KEY_LAYOUTS }

sealed interface CalculatorAction {

    /**
     * Actions that directly modify the calculation input: cursor movement,
     * text insertion, deletion and clearing.
     */
    sealed interface Input : CalculatorAction {
        /**
         * Inserts text at the cursor.
         *
         * Use the companion factory methods to build instances for the different
         * kinds of tokens — numbers, constants, operators, functions, variables,
         * or plain text.
         */
        class InsertText(
            val preCursorText: String,
            val postCursorText: String = "",
            val selectionPolicy: SelectionPolicy = SelectionPolicy.REPLACE,
        ) : Input {
            enum class SelectionPolicy { REPLACE, SURROUND, PARENTHESES }

            companion object {
                /** A digit 0–9. */
                fun number(text: String) =
                    InsertText(text)

                /** A constant value: π, e, i, ∞. */
                fun constant(symbol: String) =
                    InsertText(symbol)

                /** An operator: +, −, ^, ±, %, E … Inserts with [SelectionPolicy.PARENTHESES]. */
                fun operator(operator: String) =
                    InsertText(operator, selectionPolicy = SelectionPolicy.PARENTHESES)

                /** A function call: sin, ln, √ … Inserts "fn(" … ")" with [SelectionPolicy.SURROUND]. */
                fun function(function: String) =
                    InsertText("$function(", ")", selectionPolicy = SelectionPolicy.SURROUND)

                /** A named variable. Inserted as [name]. */
                fun variable(name: String) =
                    InsertText(name)

                /** Punctuation and other plain tokens: ( ) [ ] = , _ ; … */
                fun plain(text: String) =
                    InsertText(text)
            }
        }

        data class DeleteChars(val nChars: Int) : Input
        data object ClearAll : Input
        data class MoveCursor(val nChars: Int) : Input

        /**
         * Surrounds the whole input with [prefix] and [suffix].
         *
         * If [toggle] is set and the input already starts with [prefix] and ends
         * with [suffix], the surrounding is removed instead, which makes the
         * action act as a toggle. The whole resulting text is selected.
         */
        data class SurroundExpression(
            val prefix: String,
            val suffix: String,
            val toggle: Boolean = true,
        ) : Input
    }

    data object SubmitCalculation : CalculatorAction
    data class TraverseHistory(val nEntries: Int) : CalculatorAction
    data class StoreAsVariable(val name: String?) : CalculatorAction
    data class DeleteCalculation(val id: Long) : CalculatorAction
    data class SwitchKeypad(val id: Int) : CalculatorAction
    data class OpenSelectionMenu(val type: SelectionMenuType) : CalculatorAction

    /** Opens the catalog bottom sheet with the "All" filter. */
    data object OpenCatalog : CalculatorAction
}
