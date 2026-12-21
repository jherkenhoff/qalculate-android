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
import kotlin.math.roundToInt
import com.jherkenhoff.qalculate.model.CalculatorAction
import com.jherkenhoff.qalculate.model.Key
import com.jherkenhoff.qalculate.model.KeypadKeySpec
import com.jherkenhoff.qalculate.model.KeypadSection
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
 * Lays out all [sections] of a keypad in a single grid.
 *
 * Every row fills the full width and divides it equally among its keys.
 * A section's height is distributed equally among its rows, so all keys in
 * a section have the same height. Section heights are proportional to their
 * [KeypadSection.weight].
 */
@Composable
fun Keypad(
    sections: List<KeypadSection>,
    calcActionLabelMapper: CalcActionLabelMapper,
    modifier: Modifier = Modifier,
    onKeyAction: (CalculatorAction) -> Unit = {},
) {
    val keyColors = CalculatorTheme.colors
    val haptics = LocalHapticFeedback.current

    Layout(
        modifier = modifier,
        content = {
            sections.forEach { section ->
                section.rows.forEach { row ->
                    row.forEach { spec ->
                        key(spec.key.hashCode()) {
                            KeypadKey(
                                key = spec.key,
                                calcActionLabelMapper = calcActionLabelMapper,
                                keyColors = keyColors,
                                haptics = haptics,
                                onKeyAction = onKeyAction,
                            )
                        }
                    }
                }
            }
        }
    ) { measurables, constraints ->
        val hSpace = keyHSpacing.roundToPx()
        val vSpace = keyVSpacing.roundToPx()
        val totalWidth = constraints.maxWidth
        val defaultRowHeight = defaultKeyHeight.roundToPx()

        val sectionRows = sections.map {
            it.rows.filter { row -> row.sumOf { s -> s.columnSpan } > 0 }
        }
        val totalRows = sectionRows.sumOf { it.size }

        // Natural row height is weight * [defaultKeyHeight]. When the parent
        // offers less height than the natural total, everything scales down.
        val naturalHeight = sectionRows.indices.sumOf { i ->
            (sections[i].weight * defaultRowHeight).roundToInt() * sectionRows[i].size
        } + vSpace * (totalRows - 1).coerceAtLeast(0)
        val scale = if (constraints.hasBoundedHeight) {
            (constraints.maxHeight.toFloat() / naturalHeight.coerceAtLeast(1).toFloat())
                .coerceAtMost(1f)
        } else {
            1f
        }

        val placeables = ArrayList<Placeable>(measurables.size)
        val offsets = ArrayList<IntArray>(measurables.size)

        var child = 0
        var y = 0
        sectionRows.forEachIndexed { i, rows ->
            if (rows.isEmpty()) return@forEachIndexed
            val rowHeight = (sections[i].weight * defaultRowHeight * scale)
                .roundToInt().coerceAtLeast(0)

            rows.forEach { row ->
                val cols = row.sumOf { s -> s.columnSpan }
                val cellWidth = (totalWidth - hSpace * (cols - 1)) / cols

                var column = 0
                row.forEach { spec ->
                    val width = cellWidth * spec.columnSpan + hSpace * (spec.columnSpan - 1)
                    val placeable = measurables[child].measure(
                        Constraints(width, width, rowHeight, rowHeight)
                    )
                    placeables.add(placeable)
                    offsets.add(intArrayOf(column * (cellWidth + hSpace), y))
                    column += spec.columnSpan
                    child++
                }
                y += rowHeight + vSpace
            }
        }

        layout(totalWidth, (y - vSpace).coerceAtLeast(0)) {
            placeables.forEachIndexed { i, placeable ->
                placeable.placeRelative(offsets[i][0], offsets[i][1])
            }
        }
    }
}

/**
 * Renders a single key of the keypad.
 *
 * The key's [Key.shiftAction] (shift) function is printed above the key and
 * fired on long press.
 */
@Composable
private fun KeypadKey(
    key: Key,
    calcActionLabelMapper: CalcActionLabelMapper,
    keyColors: CalculatorColors,
    haptics: HapticFeedback,
    onKeyAction: (CalculatorAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = keyColors.colorsFor(key.role)

    CalculatorKey(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
            onKeyAction(key.action)
        },
        onLongClick = key.shiftAction?.let { shiftAction ->
            {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onKeyAction(shiftAction)
            }
        },
        colors = colors,
        modifier = modifier,
        shiftLabel = (key.shiftAction
            ?.let { calcActionLabelMapper(it) } as? CalculatorKeyButtonActionLabel.Text)?.text
            ?: AnnotatedString(""), // keep the shift label row at a constant height
    ) {
        KeyLabel(calcActionLabelMapper(key.action), color = colors.content)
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
            keypads.first().sections,
            CalcActionLabelMapper(Settings.Default),
        )
    }
}
