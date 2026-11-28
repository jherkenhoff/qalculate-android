package com.jherkenhoff.qalculate.ui.common

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for [mathExpressionPlainText].
 */
class MathExpressionPlainTextTest {

    // Should strip html tags and entities

    @Test
    fun `Should strip html tags and entities`() {
        assertEquals("π + ^(2)", mathExpressionPlainText("<i>π</i> + <sup>2</sup>"))
    }

    @Test
    fun `Should strip sub and i tags around plain text`() {
        assertEquals("x1", mathExpressionPlainText("<i>x</i><sub>1</sub>"))
    }

    @Test
    fun `Should strip small tags`() {
        assertEquals("2E3", mathExpressionPlainText("2<small>E</small>3"))
    }

    // Should map sup tags to parenthesized caret

    @Test
    fun `Should map sup tags to parenthesized caret`() {
        assertEquals("^(2)", mathExpressionPlainText("<sup>2</sup>"))
    }

    @Test
    fun `Should map sup nested inside a span to parenthesized caret`() {
        assertEquals("^(2)", mathExpressionPlainText("<span style=\"color:#008000\"><sup>2</sup></span>"))
    }

    @Test
    fun `Should map nested sup tags to nested parenthesized carets`() {
        assertEquals("^(^(2))", mathExpressionPlainText("<sup><sup>2</sup></sup>"))
    }

    // Should decode entities

    @Test
    fun `Should decode gt, lt and amp entities`() {
        assertEquals("> x < y & z", mathExpressionPlainText("&gt; x &lt; y &amp; z"))
    }

    @Test
    fun `Should decode nbsp entity to empty string`() {
        assertEquals("", mathExpressionPlainText("&nbsp;"))
    }

    // Should return plain text unchanged

    @Test
    fun `Should return plain text unchanged`() {
        assertEquals("-3.14159", mathExpressionPlainText("-3.14159"))
    }

    @Test
    fun `Should return plain unicode text unchanged`() {
        assertEquals("sin(π) = 1", mathExpressionPlainText("sin(π) = 1"))
    }

    // Should return empty string for empty input

    @Test
    fun `Should return empty string for empty input`() {
        assertEquals("", mathExpressionPlainText(""))
    }

    // Should pass through unknown/malformed tags as literal text

    @Test
    fun `Should pass through unknown complete tags as literal text`() {
        assertEquals("5 <b>bold</b> x", mathExpressionPlainText("5 <b>bold</b> x"))
    }

    @Test
    fun `Should pass through unknown entities as literal text`() {
        assertEquals("&pi;", mathExpressionPlainText("&pi;"))
    }

    @Test
    fun `Should pass through malformed entities as literal text`() {
        assertEquals("x&nbspi;2", mathExpressionPlainText("x&nbspi;2"))
    }

    // Should handle consecutive entities

    @Test
    fun `Should decode consecutive entities individually`() {
        assertEquals("<>&", mathExpressionPlainText("&lt;&gt;&amp;"))
    }

    @Test
    fun `Should decode a double-encoded ampersand to literal entity text`() {
        assertEquals("a < b &lt; c", mathExpressionPlainText("a &lt; b &amp;lt; c"))
    }

    // Lone characters and invalid entities

    @Test
    fun `Should pass through a lone less than sign that is not a tag`() {
        assertEquals("a < b", mathExpressionPlainText("a < b"))
    }

    @Test
    fun `Should pass through a bare ampersand that is not a lowercase entity`() {
        assertEquals("x &Nbsp; y", mathExpressionPlainText("x &Nbsp; y"))
    }

    @Test
    fun `Should pass through newlines unchanged`() {
        assertEquals("a\nb", mathExpressionPlainText("a\nb"))
    }

    // Realistic libqalculate-style compound input

    @Test
    fun `Should strip a realistic libqalculate html result`() {
        assertEquals("sin(x) + 1 < 2", mathExpressionPlainText("sin(<i>x</i>) + 1 &lt; 2"))
    }

    @Test
    fun `Should strip colored, superscripted libqalculate html result`() {
        assertEquals("sin(x) = 1", mathExpressionPlainText("<span style=\"color:#005858\">sin(<i>x</i>) = 1</span>"))
    }
}
