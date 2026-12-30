package com.jherkenhoff.qalculate.domain

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.jherkenhoff.qalculate.model.CalculatorAction.Input.InsertText.SelectionPolicy
import org.junit.Assert.assertEquals
import org.junit.Test

class InputReducerTest {

    private fun tv(text: String, start: Int = 0, end: Int = start) =
        TextFieldValue(text, TextRange(start, end))

    // insert, no selection

    @Test
    fun `insert without selection should insert in the middle`() {
        val input = tv("ab", 1)

        assertEquals(tv("axb", 2), InputReducer.insert(input, "x"))
    }

    @Test
    fun `insert without selection should insert at the start`() {
        val input = tv("ab", 0)

        assertEquals(tv("xab", 1), InputReducer.insert(input, "x"))
    }

    @Test
    fun `insert without selection should insert at the end`() {
        val input = tv("ab", 2)

        assertEquals(tv("abx", 3), InputReducer.insert(input, "x"))
    }

    @Test
    fun `insert without selection should place the cursor between pre and post cursor text`() {
        val input = tv("ab", 1)

        // "a" + "sin(" + ")" + "b" = "asin()b", cursor after preCursorText
        assertEquals(tv("asin()b", 5), InputReducer.insert(input, "sin(", ")"))
    }

    // insert, with selection

    @Test
    fun `insert with selection should replace it by default`() {
        val input = tv("abcde", 1, 3)

        // "a" + "x" + "de"
        assertEquals(tv("axde", 2), InputReducer.insert(input, "x"))
    }

    @Test
    fun `insert with selection and REPLACE policy should replace the selection`() {
        val input = tv("abcde", 1, 3)

        assertEquals(
            tv("axde", 2),
            InputReducer.insert(input, "x", "", SelectionPolicy.REPLACE)
        )
    }

    @Test
    fun `insert with selection and SURROUND policy should wrap the selection`() {
        val input = tv("abcde", 1, 3)

        // Existing behavior: the resulting selection spans pre + selected + post
        assertEquals(
            tv("asin(bc)de", 1, 8),
            InputReducer.insert(input, "sin(", ")", SelectionPolicy.SURROUND)
        )
    }

    @Test
    fun `insert with selection and PARENTHESES policy should wrap selection in parentheses then insert`() {
        val input = tv("ab+cd", 2, 3)

        // text: "ab" + "(" + "+" + ")" + "+" + "" + "cd" = "ab(+)+cd"
        // cursor after pre+post: len("ab(+)+") = 6
        assertEquals(
            tv("ab(+)+cd", 6),
            InputReducer.insert(input, "+", "", SelectionPolicy.PARENTHESES)
        )
    }

    // delete

    @Test
    fun `delete forward should remove chars after the cursor`() {
        val input = tv("abcdef", 2)

        // before="ab", after="cdef"; drop 2 -> "ef"
        assertEquals(tv("abef", 2), InputReducer.delete(input, 2))
    }

    @Test
    fun `delete backward should remove chars before the cursor`() {
        val input = tv("abcdef", 4)

        // before="abcd", after="ef"; dropLast 2 -> "ab"
        assertEquals(tv("abef", 2), InputReducer.delete(input, -2))
    }

    @Test
    fun `delete at the start should not remove anything before`() {
        val input = tv("ab", 0)

        assertEquals(tv("ab", 0), InputReducer.delete(input, -1))
    }

    @Test
    fun `delete at the end should not remove anything after`() {
        val input = tv("ab", 2)

        assertEquals(tv("ab", 2), InputReducer.delete(input, 1))
    }

    @Test
    fun `delete with nChars larger than available text should only remove what is available`() {
        val input = tv("abc", 1)

        assertEquals(tv("a", 1), InputReducer.delete(input, 10))
        assertEquals(tv("c", 0), InputReducer.delete(tv("abc", 2), -10))
    }

    @Test
    fun `delete with a selection should remove only the selection regardless of nChars`() {
        val input = tv("abcde", 1, 3)

        // "a" + "de"
        assertEquals(tv("ade", 1), InputReducer.delete(input, 5))
        assertEquals(tv("ade", 1), InputReducer.delete(input, -5))
        assertEquals(tv("ade", 1), InputReducer.delete(input, 0))
    }

    @Test
    fun `delete with nChars zero should keep the text unchanged`() {
        val input = tv("abc", 1)

        assertEquals(tv("abc", 1), InputReducer.delete(input, 0))
    }

    // moveCursor

    @Test
    fun `moveCursor should move the cursor by a positive offset`() {
        val input = tv("abcd", 1)

        assertEquals(tv("abcd", 3), InputReducer.moveCursor(input, 2))
    }

    @Test
    fun `moveCursor should move the cursor by a negative offset`() {
        val input = tv("abcd", 3)

        assertEquals(tv("abcd", 1), InputReducer.moveCursor(input, -2))
    }

    @Test
    fun `moveCursor should clamp at zero`() {
        val input = tv("abcd", 1)

        assertEquals(tv("abcd", 0), InputReducer.moveCursor(input, -10))
    }

    @Test
    fun `moveCursor should clamp at the end of the text`() {
        val input = tv("abcd", 2)

        assertEquals(tv("abcd", 4), InputReducer.moveCursor(input, 10))
    }

    @Test
    fun `moveCursor with an existing selection should move relative to selection end and collapse`() {
        val input = tv("abcd", 1, 3)

        assertEquals(tv("abcd", 4), InputReducer.moveCursor(input, 1))
        assertEquals(tv("abcd", 0), InputReducer.moveCursor(input, -10))
    }

    // replaceRange

    @Test
    fun `replaceRange should replace the range and place the cursor after the pre text`() {
        val input = tv("sin(ab")

        // "sin" + "cos(" + "b", cursor at 3 + 4
        assertEquals(tv("sincos(b", 7), InputReducer.replaceRange(input, TextRange(3, 5), "cos(", ""))
    }

    @Test
    fun `replaceRange over the whole text should replace the entire text`() {
        val input = tv("abc", 0, 3)

        assertEquals(tv("x()", 1), InputReducer.replaceRange(input, TextRange(0, 3), "x", "()"))
    }

    // surround

    @Test
    fun `surround should wrap the whole expression in prefix and suffix`() {
        val input = tv("1+2+3", 3)

        // Selection is ignored; the whole text is wrapped and selected.
        assertEquals(tv("-(1+2+3)", 0, 8), InputReducer.surround(input, "-(", ")", true))
    }

    @Test
    fun `surround with toggle should remove the surrounding when present`() {
        val input = tv("-(1+2+3)", 8)

        assertEquals(tv("1+2+3", 0, 5), InputReducer.surround(input, "-(", ")", true))
    }

    @Test
    fun `surround should toggle back and forth`() {
        var input = tv("1+2+3")

        input = InputReducer.surround(input, "-(", ")", true)
        assertEquals("-(1+2+3)", input.text)

        input = InputReducer.surround(input, "-(", ")", true)
        assertEquals("1+2+3", input.text)
    }

    @Test
    fun `surround with toggle disabled should wrap even when already wrapped`() {
        val input = tv("-(1+2)")

        assertEquals(tv("-(-(1+2))", 0, 9), InputReducer.surround(input, "-(", ")", false))
    }

    @Test
    fun `surround should not unwrap when the text only matches one side`() {
        val input = tv("-(1+2")

        assertEquals(tv("-(-(1+2)", 0, 8), InputReducer.surround(input, "-(", ")", true))
    }

    @Test
    fun `surround should not unwrap overlapping prefix and suffix`() {
        // text is shorter than prefix + suffix, so it cannot be a wrapping
        val input = tv("-")

        assertEquals(tv("-(-)", 0, 4), InputReducer.surround(input, "-(", ")", true))
    }

    @Test
    fun `surround should wrap an empty input`() {
        val input = tv("")

        assertEquals(tv("-()", 0, 3), InputReducer.surround(input, "-(", ")", true))
    }

    // collapseSelectionToStart

    @Test
    fun `collapseSelectionToStart should collapse a selection to its start`() {
        val input = tv("abcde", 1, 3)

        assertEquals(tv("abcde", 1), InputReducer.collapseSelectionToStart(input))
    }

    @Test
    fun `collapseSelectionToStart should return an equal value when already collapsed`() {
        val input = tv("abcde", 2)

        assertEquals(input, InputReducer.collapseSelectionToStart(input))
    }

    @Test
    fun `collapseSelectionToStart should be a no-op on an empty selection`() {
        val input = tv("")

        assertEquals(input, InputReducer.collapseSelectionToStart(input))
    }
}
