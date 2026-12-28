package com.jherkenhoff.qalculate.model

import androidx.compose.ui.text.AnnotatedString

enum class SelectionMenuType { CONSTANTS, VARIABLES, UNITS, FUNCTIONS, KEY_LAYOUTS }

sealed interface CalculatorAction {
    /**
     * Inserts text at the cursor.
     *
     * The subtype encodes the mathematical nature of the text — a number, constant,
     * operator, function, or variable — and the keypad derives the key's color from it.
     * [PlainText] is the residual for punctuation and other plain tokens.
     */
    sealed class InsertText(
        open val label: AnnotatedString,
        val preCursorText: String,
        val postCursorText: String = "",
        val selectionPolicy: SelectionPolicy = SelectionPolicy.REPLACE,
    ) : CalculatorAction {
        /** A digit 0–9. [label] may differ from [text] (e.g. printed "x⁰" for "⁰"). */
        data class InsertNumber(override val label: AnnotatedString, val text: String) :
            InsertText(label, text) {
            constructor(text: String) : this(AnnotatedString(text), text)
        }

        /** A constant value: π, e, i, ∞. */
        data class InsertConstant(val symbol: String) :
            InsertText(AnnotatedString(symbol), symbol)

        /** An operator: +, −, ^, ±, %, E … Inserts with [SelectionPolicy.PARENTHESES]. */
        data class InsertOperator(override val label: AnnotatedString, val operator: String) :
            InsertText(label, operator, selectionPolicy = SelectionPolicy.PARENTHESES) {
            constructor(operator: String) : this(AnnotatedString(operator), operator)
        }

        /** A function call: sin, ln, √ … Inserts "fn(" … ")" with [SelectionPolicy.SURROUND]. */
        data class InsertFunction(override val label: AnnotatedString, val function: String) :
            InsertText(label, "$function(", ")", selectionPolicy = SelectionPolicy.SURROUND) {
            constructor(function: String) : this(AnnotatedString(function), function)
            constructor(label: String, function: String) : this(AnnotatedString(label), function)
        }

        /** A named variable. Printed in uppercase, inserted as [name]. */
        data class InsertVariable(val name: String) :
            InsertText(AnnotatedString(name.uppercase()), name)

        /** Punctuation and other plain tokens: ( ) [ ] = , _ ; … */
        data class PlainText(override val label: AnnotatedString, val text: String) :
            InsertText(label, text) {
            constructor(text: String) : this(AnnotatedString(text), text)
        }
    }

    data object InsertMultiplicationSymbol : CalculatorAction
    data object InsertDivisionSymbol : CalculatorAction
    data object InsertDecimalSymbol : CalculatorAction
    data class DeleteChars(val nChars: Int) : CalculatorAction
    data object ClearAll: CalculatorAction
    data object SubmitCalculation: CalculatorAction
    data class MoveCursor(val nChars: Int): CalculatorAction
    data class TraverseHistory(val nEntries: Int): CalculatorAction
    data class StoreAsVariable(val name: String?): CalculatorAction
    data class DeleteCalculation(val id: Long): CalculatorAction
    data class SwitchKeypad(val id: Int): CalculatorAction
    data class OpenSelectionMenu(val type: SelectionMenuType): CalculatorAction
}
