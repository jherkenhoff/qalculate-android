package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jherkenhoff.qalculate.ui.theme.CalculatorTheme
import com.jherkenhoff.qalculate.ui.theme.KeyColors
import com.jherkenhoff.qalculate.ui.theme.QalculateTheme
import com.jherkenhoff.qalculate.ui.theme.keySurface

private val KeyShape = RoundedCornerShape(9.dp)

/**
 * One calculator key with its shift function printed above it.
 * Pass an icon (or any content) instead of text for keys like backspace.
 */
@Composable
fun CalculatorKey(
    onClick: () -> Unit,
    colors: KeyColors,
    modifier: Modifier = Modifier,
    shiftLabel: AnnotatedString? = null,
    contentDescription: String? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    // Darken a little and move down 1dp while pressed
    val container = if (pressed) lerp(colors.container, Color.Black, 0.12f) else colors.container

    Column(modifier) {
        if (shiftLabel != null) {
            Text(
                text = shiftLabel,
                color = CalculatorTheme.colors.shiftLabel,
                fontSize = 10.5.sp,
                lineHeight = 14.sp,
                maxLines = 1,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .heightIn(min = 48.dp)
                .offset(y = if (pressed) 1.dp else 0.dp)
                .keySurface(container, KeyShape)
                .clip(KeyShape)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = null,        // the darkening above is the feedback
                    role = Role.Button,
                    onClickLabel = contentDescription,
                    onClick = onClick,
                    onLongClick = onLongClick,
                ),
            contentAlignment = Alignment.Center,
        ) { content() }
    }
}

/** Convenience overload for text keys. */
@Composable
fun CalculatorKey(
    text: String,
    onClick: () -> Unit,
    colors: KeyColors,
    modifier: Modifier = Modifier,
    shiftLabel: AnnotatedString? = null,
) = CalculatorKey(onClick, colors, modifier, shiftLabel, contentDescription = null) {
    Text(
        text = text,
        color = colors.content,
        fontSize = 22.sp,
        fontWeight = FontWeight.Medium,
        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 22.sp),
    )
}


@Composable
fun KeyLabel(
    label: CalculatorKeyButtonActionLabel?,
    color: Color = MaterialTheme.colorScheme.onSurface,
    style: TextStyle = MaterialTheme.typography.labelLarge,
    modifier: Modifier = Modifier
) {
    when (label) {
        null ->
            Box(
                modifier
                    .padding(2.dp)
                    .size(3.dp)
                    .background(MaterialTheme.colorScheme.secondary, CircleShape)
            )

        is CalculatorKeyButtonActionLabel.Text ->
            Text(
                text = label.text,
                color = color,
                style = style,
                modifier = modifier.padding(4.dp, 0.dp)
            )

        is CalculatorKeyButtonActionLabel.Icon ->
            Icon(
                label.icon,
                label.description,
                tint = color,
                modifier = modifier.padding(2.dp).size(style.fontSize.toDp())
            )
    }
}

@Preview(name = "Keys – dark", widthDp = 500,  heightDp = 80)
@Composable
private fun CalculatorKeyDarkPreview() = KeyPreviewRow(darkTheme = true)

@Preview(name = "Keys – light", widthDp = 500)
@Composable
private fun CalculatorKeyLightPreview() = KeyPreviewRow(darkTheme = false)

@Composable
private fun KeyPreviewRow(darkTheme: Boolean) = QalculateTheme(darkTheme) {
    val c = CalculatorTheme.colors
    Row(
        modifier = Modifier.background(c.panel).padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CalculatorKey("7", {}, c.number, Modifier.weight(1f), shiftLabel = AnnotatedString("CPLX"))
        CalculatorKey("×", {}, c.operator, Modifier.weight(1f), shiftLabel = AnnotatedString("►BIN"))
        CalculatorKey("sin", {}, c.function, Modifier.weight(1f), shiftLabel = AnnotatedString("sin⁻¹"))
        CalculatorKey("✓", {}, c.equals, Modifier.weight(1f), shiftLabel = AnnotatedString("=,<,>"))
    }
}