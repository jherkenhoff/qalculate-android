package com.jherkenhoff.qalculate.ui.common

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.unit.em
import com.jherkenhoff.qalculate.ui.theme.CalculatorTheme

/**
 * Resolved span colors for the four colors libqalculate emits in its HTML output,
 * by token role: numbers, units, variables/constants, and errors. (libqalculate
 * tags no other tokens, so operators and the like inherit the display color.)
 */
data class MathExpressionSpanColors(
    val number: Color,
    val unit: Color,
    val constant: Color,
    val error: Color,
)

@Composable
fun mathExpressionAnnotatedString(
    text: String,
    color: Boolean = true
): AnnotatedString {
    val syntax = CalculatorTheme.colors.syntax
    // libqalculate span colors: #005858 = numbers, #008000 = units, #585800 = variables/constants,
    // #800000 = errors/undefined (operators are untagged and inherit the display color).
    return mathExpressionAnnotatedString(
        text = text,
        colors = if (color) MathExpressionSpanColors(
            number = syntax.number,
            unit = syntax.unit,
            constant = syntax.constant,
            error = MaterialTheme.colorScheme.error,
        ) else null,
    )
}

// The trailing `[\s\S]` consumes any character that no other alternative
// matches (e.g. a lone `<` or a bare `&`), so nothing is silently dropped.
private val mathExpressionTokens = Regex("""<.*?>|(&[a-z]+;)|([^<&]+)|[\s\S]""")

/**
 * Pure (non-composable) core of [mathExpressionAnnotatedString]: tokenizes libqalculate's
 * HTML-tagged output into an [AnnotatedString].
 *
 * @param text HTML-tagged expression as produced by libqalculate.
 * @param colors resolved palette for the four libqalculate span colors, or `null`
 *   to drop span markup without applying any color.
 */
fun mathExpressionAnnotatedString(
    text: String,
    colors: MathExpressionSpanColors?
): AnnotatedString {
    return buildAnnotatedString {
        var openSpans = 0

        for (token in mathExpressionTokens.findAll(text)) {
            when (token.value) {
                "<i>" -> pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                "</i>" -> pop()
                "<span style=\"color:#800000\">" -> colors?.let { openSpans++; pushStyle(SpanStyle(color = it.error)) }
                "<span style=\"color:#005858\">" -> colors?.let { openSpans++; pushStyle(SpanStyle(color = it.number)) }
                "<span style=\"color:#585800\">" -> colors?.let { openSpans++; pushStyle(SpanStyle(color = it.constant)) }
                "<span style=\"color:#008000\">" -> colors?.let { openSpans++; pushStyle(SpanStyle(color = it.unit)) }
                "</span>" -> if (openSpans > 0) { openSpans--; pop() }
                "<sup>" -> pushStyle(SpanStyle(baselineShift = BaselineShift.Superscript, fontSize = 0.7.em))
                "</sup>" -> pop()
                "<sub>" -> pushStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 0.7.em))
                "</sub>" -> pop()
                "<small>" -> pushStyle(SpanStyle(fontSize = 0.7.em))
                "</small>" -> pop()
                "&nbsp;" -> append("")
                "&lt;" -> append("<")
                "&gt;" -> append(">")
                "&amp;" -> append("&")
                else -> when {
                    // A span tag with a color outside the libqalculate palette: strip it, but
                    // push a no-op style so the matching `</span>` pop stays balanced.
                    token.value.startsWith("<span") && token.value.endsWith(">") ->
                        colors?.let { openSpans++; pushStyle(SpanStyle()) }
                    else -> append(token.value)
                }
            }
        }

    }
}
