package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jherkenhoff.qalculate.model.CalculatorAction
import com.jherkenhoff.qalculate.model.CalcKey
import com.jherkenhoff.qalculate.model.KeypadKeySpec
import com.jherkenhoff.qalculate.model.KeyRole
import com.jherkenhoff.qalculate.model.Settings
import com.jherkenhoff.qalculate.ui.common.CalcActionLabelMapper
import com.jherkenhoff.qalculate.ui.theme.CalculatorColors
import com.jherkenhoff.qalculate.ui.theme.CalculatorTheme
import com.jherkenhoff.qalculate.ui.theme.KeyColors
import com.jherkenhoff.qalculate.ui.theme.QalculateTheme

/** Fallback key height when the parent provides no bounded height. */
private val defaultKeyHeight: Dp = 60.dp

private val keyHSpacing: Dp = 8.dp
private val keyVSpacing: Dp = 0.dp

/**
 * Lays out all [rows] of a keypad in a single grid.
 *
 * Every row fills the full width and divides it equally among its keys.
 * Each row is as tall as its keys' minimum size.
 */
@Composable
fun Keypad(
    rows: List<List<KeypadKeySpec>>,
    calcActionLabelMapper: CalcActionLabelMapper,
    modifier: Modifier = Modifier,
    onKeyAction: (CalculatorAction) -> Unit = {},
) {
    val keyColors = CalculatorTheme.colors
    val haptics = LocalHapticFeedback.current

    Layout(
        modifier = modifier.padding(horizontal = 3.dp),
        content = {
            rows.forEach { row ->
                row.forEach { spec ->
                    key(spec.key.hashCode()) {
                        KeypadKey(
                            calcKey = spec.key,
                            calcActionLabelMapper = calcActionLabelMapper,
                            keyColors = keyColors,
                            haptics = haptics,
                            onKeyAction = onKeyAction,
                        )
                    }
                }
            }
        }
    ) { measurables, constraints ->
        val hSpace = keyHSpacing.roundToPx()
        val vSpace = keyVSpacing.roundToPx()
        val totalWidth = constraints.maxWidth
        // Cap the key measurement height when the parent has no bounded height.
        val maxKeyHeight = if (constraints.hasBoundedHeight) {
            constraints.maxHeight
        } else {
            defaultKeyHeight.roundToPx()
        }

        val placeables = ArrayList<Placeable>(measurables.size)
        val offsets = ArrayList<IntArray>(measurables.size)

        var child = 0
        var y = 0
        rows.forEach { row ->
            val cols = row.sumOf { s -> s.columnSpan }
            if (cols == 0) return@forEach
            val cellWidth = (totalWidth - hSpace * (cols - 1)) / cols

            var rowHeight = 0
            var column = 0
            row.forEach { spec ->
                val width = cellWidth * spec.columnSpan + hSpace * (spec.columnSpan - 1)
                val placeable = measurables[child].measure(
                    Constraints(width, width, 0, maxKeyHeight)
                )
                placeables.add(placeable)
                offsets.add(intArrayOf(column * (cellWidth + hSpace), y))
                rowHeight = maxOf(rowHeight, placeable.height)
                column += spec.columnSpan
                child++
            }
            y += rowHeight + vSpace
        }

        layout(totalWidth, y - vSpace) {
            placeables.forEachIndexed { i, placeable ->
                placeable.placeRelative(offsets[i][0], offsets[i][1])
            }
        }
    }
}

/**
 * Renders a single key of the keypad.
 *
 * [CalcKey.Default] keys use the new [CalculatorKey]; the shift (long-click)
 * function is printed above the key and fired on long press.
 * [CalcKey.Selector] and [CalcKey.CornerDrag] keep their interactive
 * implementations, but use the same role-based key colors.
 */
@Composable
private fun KeypadKey(
    calcKey: CalcKey,
    calcActionLabelMapper: CalcActionLabelMapper,
    keyColors: CalculatorColors,
    haptics: HapticFeedback,
    onKeyAction: (CalculatorAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = keyColors.colorsFor(calcKey.role)

    when (calcKey) {
        is CalcKey.Default -> CalculatorKey(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                onKeyAction(calcKey.clickAction)
            },
            onLongClick = calcKey.longClickAction?.let { longAction ->
                {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onKeyAction(longAction)
                }
            },
            colors = colors,
            modifier = modifier,
            shiftLabel = (calcKey.longClickAction
                ?.let { calcActionLabelMapper(it) } as? CalculatorKeyButtonActionLabel.Text)?.text
                ?: AnnotatedString(""), // keep the shift label row at a constant height
        ) {
            KeyLabel(calcActionLabelMapper(calcKey.clickAction), color = colors.content)
        }

        is CalcKey.Selector -> SelectorKey(
            calcKey,
            calcActionLabelMapper,
            modifier = modifier,
            onKeyAction = onKeyAction,
            labelColor = colors.content,
            containerColor = colors.container,
        )

        is CalcKey.CornerDrag -> CornerDragKey(
            calcKey,
            calcActionLabelMapper,
            modifier = modifier,
            onKeyAction = onKeyAction,
            labelColor = colors.content,
            containerColor = colors.container,
        )
    }
}

/** Maps a key's role to its colors in the calculator color scheme. */
private fun CalculatorColors.colorsFor(role: KeyRole): KeyColors = when (role) {
    KeyRole.NUMBER -> number
    KeyRole.OPERATOR -> operator
    KeyRole.FUNCTION -> function
    KeyRole.DESTRUCTIVE -> control
    KeyRole.PRIMARY -> equals
}

@Preview(showBackground = true)
@Composable
private fun KeypadPreview() {
    QalculateTheme(darkTheme = true) {
        Keypad(
            keypads.first().rows,
            CalcActionLabelMapper(Settings.Default),
        )
    }
}
