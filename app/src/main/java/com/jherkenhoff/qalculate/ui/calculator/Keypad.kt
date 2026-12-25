package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import com.jherkenhoff.qalculate.model.CalculatorAction
import com.jherkenhoff.qalculate.model.KeypadSection
import com.jherkenhoff.qalculate.model.KeypadSpec
import com.jherkenhoff.qalculate.model.Settings
import com.jherkenhoff.qalculate.ui.common.CalcActionLabelMapper
import com.jherkenhoff.qalculate.ui.theme.CalculatorTheme
import com.jherkenhoff.qalculate.ui.theme.QalculateTheme

/** Fallback key height when the parent provides no bounded height. */
private val defaultKeyHeight: Dp = 70.dp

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
    keypadSpec: KeypadSpec,
    actionLabelMapper: CalcActionLabelMapper,
    modifier: Modifier = Modifier,
    onAction: (CalculatorAction) -> Unit = {},
) {
    Layout(
        modifier = modifier,
        content = {
            keypadSpec.sections.forEach { section ->
                section.rows.forEach { row ->
                    row.forEach { keySpec ->
                        key(keySpec.hashCode()) {
                            Key(
                                primaryAction = keySpec.primaryAction,
                                color = keySpec.color,
                                secondaryAction = keySpec.secondaryAction,
                                onAction = onAction,
                                actionLabelMapper = actionLabelMapper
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

        val sectionRows = keypadSpec.sections.map {
            it.rows.filter { it.isNotEmpty() }
        }
        val totalRows = sectionRows.sumOf { it.size }

        // Natural row height is weight * [defaultKeyHeight]. When the parent
        // offers less height than the natural total, everything scales down.
        val naturalHeight = sectionRows.indices.sumOf { i ->
            (keypadSpec.sections[i].weight * defaultRowHeight).roundToInt() * sectionRows[i].size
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
            val rowHeight = (keypadSpec.sections[i].weight * defaultRowHeight * scale)
                .roundToInt().coerceAtLeast(0)

            rows.forEach { row ->
                val cellWidth = (totalWidth - hSpace * (row.size - 1)) / row.size

                var column = 0
                row.forEach {
                    val placeable = measurables[child].measure(
                        Constraints(cellWidth, cellWidth, rowHeight, rowHeight)
                    )
                    placeables.add(placeable)
                    offsets.add(intArrayOf(column * (cellWidth + hSpace), y))
                    column++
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

@Preview(showBackground = true)
@Composable
private fun KeypadPreview() {
    QalculateTheme(darkTheme = true) {
        Keypad(
            keypads[0],
            CalcActionLabelMapper(Settings.Default, keypads),
        )
    }
}
