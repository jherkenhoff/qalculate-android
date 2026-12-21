package com.jherkenhoff.qalculate.ui.common

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.unit.em
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for [mathExpressionAnnotatedString], the pure (non-composable) core of
 * [mathExpressionFormatter].
 */
class MathExpressionAnnotatedStringTest {

    private val colors = MathExpressionSpanColors(
        error = Color(0xFF800000),
        number = Color(0xFF005858),
        constant = Color(0xFF585800),
        unit = Color(0xFF008000),
    )

    /** All styles currently in effect at [index] of this AnnotatedString. */
    private fun AnnotatedString.stylesAt(index: Int): List<SpanStyle> =
        spanStyles.mapNotNull { it.takeIf { r -> r.start <= index && index < r.end }?.item }

    // region Plain text

    @Test
    fun `Should return empty annotated string for empty input`() {
        assertEquals(AnnotatedString(""), mathExpressionAnnotatedString("", colors))
    }

    @Test
    fun `Should return plain text unchanged with no spans`() {
        assertEquals(AnnotatedString("-3.14159"), mathExpressionAnnotatedString("-3.14159", colors))
    }

    @Test
    fun `Should return plain unicode text unchanged`() {
        assertEquals(AnnotatedString("sin(π) = 1"), mathExpressionAnnotatedString("sin(π) = 1", colors))
    }

    @Test
    fun `Should pass through newlines unchanged`() {
        assertEquals(AnnotatedString("a\nb"), mathExpressionAnnotatedString("a\nb", colors))
    }

    // endregion

    // region Entities

    @Test
    fun `Should decode lt, gt and amp entities`() {
        assertEquals(AnnotatedString("> x < y & z"), mathExpressionAnnotatedString("&gt; x &lt; y &amp; z", colors))
    }

    @Test
    fun `Should decode consecutive entities individually`() {
        assertEquals(AnnotatedString("<>&"), mathExpressionAnnotatedString("&lt;&gt;&amp;", colors))
    }

    @Test
    fun `Should decode a double-encoded ampersand to literal entity text`() {
        assertEquals(AnnotatedString("a < b &lt; c"), mathExpressionAnnotatedString("a &lt; b &amp;lt; c", colors))
    }

    @Test
    fun `Should strip nbsp entity`() {
        assertEquals(AnnotatedString(""), mathExpressionAnnotatedString("&nbsp;", colors))
        assertEquals(AnnotatedString("23"), mathExpressionAnnotatedString("2&nbsp;3", colors))
    }

    // endregion

    // region Unknown and malformed input

    @Test
    fun `Should pass through unknown entities as literal text`() {
        assertEquals(AnnotatedString("&pi;"), mathExpressionAnnotatedString("&pi;", colors))
    }

    @Test
    fun `Should pass through malformed entities as literal text`() {
        assertEquals(AnnotatedString("x&nbspi;2"), mathExpressionAnnotatedString("x&nbspi;2", colors))
    }

    @Test
    fun `Should pass through entities with uppercase letters as literal text`() {
        assertEquals(AnnotatedString("x &Nbsp; y"), mathExpressionAnnotatedString("x &Nbsp; y", colors))
    }

    @Test
    fun `Should pass through a lone less than sign that is not a tag`() {
        assertEquals(AnnotatedString("a < b"), mathExpressionAnnotatedString("a < b", colors))
    }

    @Test
    fun `Should pass through a bare ampersand that is not an entity`() {
        assertEquals(AnnotatedString("x & y"), mathExpressionAnnotatedString("x & y", colors))
    }

    @Test
    fun `Should pass through unknown complete tags as literal text`() {
        assertEquals(AnnotatedString("5 <b>bold</b> x"), mathExpressionAnnotatedString("5 <b>bold</b> x", colors))
    }

    // endregion

    // region Styles

    @Test
    fun `Should apply italic style to text inside i tags`() {
        val actual = mathExpressionAnnotatedString("<i>π</i> + 2", colors)
        assertEquals("π + 2", actual.text)
        val italic = actual.stylesAt(0)
        assertEquals(1, italic.size)
        assertEquals(FontStyle.Italic, italic.first().fontStyle)
        // The style must not leak beyond the tag.
        assertEquals(emptyList<SpanStyle>(), actual.stylesAt(1))
    }

    @Test
    fun `Should apply superscript style to text inside sup tags`() {
        val actual = mathExpressionAnnotatedString("2<sup>3</sup>", colors)
        assertEquals("23", actual.text)
        val sup = actual.stylesAt(1).single()
        assertEquals(BaselineShift.Superscript, sup.baselineShift)
        assertEquals(0.7.em, sup.fontSize)
    }

    @Test
    fun `Should apply subscript style to text inside sub tags`() {
        val actual = mathExpressionAnnotatedString("x<sub>1</sub>", colors)
        assertEquals("x1", actual.text)
        assertEquals(BaselineShift.Subscript, actual.stylesAt(1).single().baselineShift)
    }

    @Test
    fun `Should apply small font size to text inside small tags`() {
        val actual = mathExpressionAnnotatedString("1.2<small>E</small>5", colors)
        assertEquals("1.2E5", actual.text)
        val small = actual.stylesAt(3).single()
        assertEquals(0.7.em, small.fontSize)
        assertEquals(emptyList<SpanStyle>(), actual.stylesAt(2))
        assertEquals(emptyList<SpanStyle>(), actual.stylesAt(4))
    }

    @Test
    fun `Should apply adjacent styles to adjacent tags`() {
        val actual = mathExpressionAnnotatedString("<i>x</i><sub>1</sub>", colors)
        assertEquals("x1", actual.text)
        assertEquals(FontStyle.Italic, actual.stylesAt(0).single().fontStyle)
        assertEquals(BaselineShift.Subscript, actual.stylesAt(1).single().baselineShift)
    }

    @Test
    fun `Should apply nested sup tags as overlapping superscript spans`() {
        val actual = mathExpressionAnnotatedString("<sup><sup>2</sup></sup>", colors)
        assertEquals("2", actual.text)
        val styles = actual.stylesAt(0)
        assertEquals(2, styles.size)
        assertEquals(BaselineShift.Superscript, styles.map { it.baselineShift }.toSet().single())
    }

    // endregion

    // region Colors

    @Test
    fun `Should map each libqalculate span color to the matching palette color`() {
        val cases = listOf(
            "#800000" to colors.error,
            "#005858" to colors.number,
            "#585800" to colors.constant,
            "#008000" to colors.unit,
        )
        for ((hex, expected) in cases) {
            val actual = mathExpressionAnnotatedString(
                "<span style=\"color:$hex\">7</span>",
                colors = colors,
            )
            assertEquals("7", actual.text)
            assertEquals(expected, actual.stylesAt(0).single().color)
        }
    }

    @Test
    fun `Should strip span markup without coloring when colors is null`() {
        val actual = mathExpressionAnnotatedString(
            "<span style=\"color:#008000\">7</span>",
            colors = null,
        )
        assertEquals(AnnotatedString("7"), actual)
    }

    @Test
    fun `Should combine color span with inner italic style`() {
        val actual = mathExpressionAnnotatedString(
            "<span style=\"color:#005858\">sin(<i>x</i>)</span>",
            colors = colors,
        )
        assertEquals("sin(x)", actual.text)
        val stylesAtX = actual.stylesAt(4)
        assertEquals(2, stylesAtX.size)
        assertEquals(FontStyle.Italic, stylesAtX.mapNotNull { it.fontStyle }.single())
        val colorsAtX = stylesAtX.map { it.color }.filterNot { it == Color.Unspecified }
        assertEquals(listOf(colors.number), colorsAtX)
        // The color span must cover the whole text.
        assertEquals(colors.number, actual.stylesAt(0).single().color)
        assertEquals(colors.number, actual.stylesAt(5).single().color)
    }

    @Test
    fun `Should ignore span colors not in the libqalculate palette without crashing`() {
        val actual = mathExpressionAnnotatedString(
            "<span style=\"color:#FF0000\">7</span>",
            colors = colors,
        )
        // The unknown span tag is stripped; its no-op style must not introduce a color.
        assertEquals("7", actual.text)
        assertEquals(Color.Unspecified, actual.spanStyles.singleOrNull()?.item?.color)
    }

    // endregion

    // region Realistic libqalculate-style input

    @Test
    fun `Should format a colored variable with italic and decoded entities`() {
        val actual = mathExpressionAnnotatedString("sin(<i>x</i>) + 1 &lt; 2", colors = colors)
        assertEquals("sin(x) + 1 < 2", actual.text)
        assertEquals(FontStyle.Italic, actual.stylesAt(4).single().fontStyle)
        assertEquals(emptyList<SpanStyle>(), actual.stylesAt(0))
    }

    @Test
    fun `Should format a colored number followed by a superscript exponent`() {
        val actual = mathExpressionAnnotatedString(
            "<span style=\"color:#800000\">2</span><sup>3</sup>",
            colors = colors,
        )
        assertEquals("23", actual.text)
        assertEquals(colors.error, actual.stylesAt(0).single().color)
        val sup = actual.stylesAt(1).single()
        assertEquals(BaselineShift.Superscript, sup.baselineShift)
        assertEquals(0.7.em, sup.fontSize)
    }

    @Test
    fun `Should format a scientific notation exponent with a small tag`() {
        val actual = mathExpressionAnnotatedString("1.2<small>E</small>5", colors = colors)
        assertEquals("1.2E5", actual.text)
        assertEquals(0.7.em, actual.stylesAt(3).single().fontSize)
        assertEquals(emptyList<SpanStyle>(), actual.stylesAt(0))
    }

    // endregion
}
