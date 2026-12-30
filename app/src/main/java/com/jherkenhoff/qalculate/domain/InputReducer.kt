package com.jherkenhoff.qalculate.domain

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.getSelectedText
import androidx.compose.ui.text.input.getTextAfterSelection
import androidx.compose.ui.text.input.getTextBeforeSelection
import com.jherkenhoff.qalculate.model.CalculatorAction
import com.jherkenhoff.qalculate.model.CalculatorAction.Input.InsertText.SelectionPolicy
import kotlin.math.absoluteValue

/**
 * Pure functions for editing a [TextFieldValue]. No state, no side effects:
 * each function takes the current input and returns the next one.
 */
object InputReducer {

    /**
     * Applies an [CalculatorAction.Input] to [input] and returns the next input.
     */
    fun reduce(input: TextFieldValue, action: CalculatorAction.Input): TextFieldValue {
        return when (action) {
            is CalculatorAction.Input.InsertText ->
                insert(input, action.preCursorText, action.postCursorText, action.selectionPolicy)
            is CalculatorAction.Input.DeleteChars -> delete(input, action.nChars)
            is CalculatorAction.Input.MoveCursor -> moveCursor(input, action.nChars)
            is CalculatorAction.Input.SurroundExpression ->
                surround(input, action.prefix, action.suffix, action.toggle)
            is CalculatorAction.Input.ClearAll -> TextFieldValue()
        }
    }

    /**
     * Inserts [preCursorText] (and [postCursorText]) at the selection.
     *
     * If the selection is non-empty it is handled according to [selectionPolicy]:
     * [SelectionPolicy.REPLACE] replaces it, [SelectionPolicy.SURROUND] wraps it in
     * pre/post text, and [SelectionPolicy.PARENTHESES] wraps it in parentheses before
     * the pre/post text.
     */
    fun insert(
        input: TextFieldValue,
        preCursorText: String,
        postCursorText: String = "",
        selectionPolicy: SelectionPolicy = SelectionPolicy.REPLACE,
    ): TextFieldValue {
        val maxChars = input.text.length
        val before = input.getTextBeforeSelection(maxChars).text
        val selected = input.getSelectedText()
        val after = input.getTextAfterSelection(maxChars).text

        return if (selected.isNotEmpty()) {
            val newText = when (selectionPolicy) {
                SelectionPolicy.REPLACE -> "$before$preCursorText$postCursorText$after"
                SelectionPolicy.SURROUND -> "$before$preCursorText$selected$postCursorText$after"
                SelectionPolicy.PARENTHESES -> "$before($selected)$preCursorText$postCursorText$after"
            }

            val newSelection = when (selectionPolicy) {
                SelectionPolicy.REPLACE -> TextRange(before.length + preCursorText.length)
                SelectionPolicy.SURROUND -> TextRange(before.length, newText.length - after.length)
                SelectionPolicy.PARENTHESES -> TextRange(newText.length - postCursorText.length - after.length)
            }

            TextFieldValue(
                text = newText,
                selection = newSelection
            )
        } else {
            TextFieldValue(
                text = "$before$preCursorText$postCursorText$after",
                selection = TextRange(before.length + preCursorText.length)
            )
        }
    }

    /**
     * Deletes [nChars] characters around the (empty) selection, or the selection itself
     * if one is active, ignoring [nChars] in that case.
     */
    fun delete(input: TextFieldValue, nChars: Int): TextFieldValue {
        val maxChars = input.text.length
        var before = input.getTextBeforeSelection(maxChars).text
        var after = input.getTextAfterSelection(maxChars).text

        if (input.selection.length == 0) {
            if (nChars > 0) {
                after = after.drop(nChars.absoluteValue)
            } else if (nChars < 0) {
                before = before.dropLast(nChars.absoluteValue)
            }
        }

        return TextFieldValue(
            text = "$before$after",
            selection = TextRange(before.length)
        )
    }

    /**
     * Surrounds the whole input with [prefix] and [suffix], or removes the
     * surrounding again when [toggle] is set and the input already starts with
     * [prefix] and ends with [suffix]. The whole resulting text is selected.
     */
    fun surround(input: TextFieldValue, prefix: String, suffix: String, toggle: Boolean): TextFieldValue {
        val text = input.text
        val isWrapped = toggle &&
            text.startsWith(prefix) &&
            text.endsWith(suffix) &&
            text.length >= prefix.length + suffix.length
        val newText = if (isWrapped) {
            text.removePrefix(prefix).removeSuffix(suffix)
        } else {
            "$prefix$text$suffix"
        }

        return TextFieldValue(text = newText, selection = TextRange(0, newText.length))
    }

    /**
     * Moves the selection end by [nChars], clamped to the text bounds.
     * The text is left unchanged.
     */
    fun moveCursor(input: TextFieldValue, nChars: Int): TextFieldValue {
        val newCursorPosition = (input.selection.end.toLong() + nChars)
            .coerceIn(0L, input.text.length.toLong())
            .toInt()

        return input.copy(selection = TextRange(newCursorPosition))
    }

    /**
     * Replaces [range] with [preCursorText] + [postCursorText] and places the cursor
     * right after [preCursorText].
     */
    fun replaceRange(
        input: TextFieldValue,
        range: TextRange,
        preCursorText: String,
        postCursorText: String = "",
    ): TextFieldValue {
        val newText = input.text.replaceRange(
            range.start,
            range.end,
            "$preCursorText$postCursorText"
        )

        return TextFieldValue(
            text = newText,
            selection = TextRange(range.start + preCursorText.length)
        )
    }

    /**
     * Collapses the selection to its start. Returns [input] unchanged if the selection
     * is already collapsed.
     */
    fun collapseSelectionToStart(input: TextFieldValue): TextFieldValue {
        return if (input.selection.collapsed) {
            input
        } else {
            input.copy(selection = TextRange(input.selection.start))
        }
    }
}
