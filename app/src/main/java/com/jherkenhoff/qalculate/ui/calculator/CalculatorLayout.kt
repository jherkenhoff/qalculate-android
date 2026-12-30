package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** How much of the keypad stays visible below the fully expanded display. */
private val KeypadPeek: Dp = 72.dp

/**
 * Display on top, keypad at the bottom. The display is a top sheet: it grows downwards
 * with [sheetState] and overlaps the keypad, which keeps its size and position.
 *
 * [bottomInsetPx] is the part at the bottom covered by system bars or the IME.
 */
@Composable
fun CalculatorLayout(
    sheetState: TopSheetState,
    bottomInsetPx: Int,
    display: @Composable () -> Unit,
    keypad: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Placed after the keypad, so the display is drawn on top and gets touches first
    Layout(contents = listOf(keypad, display), modifier = modifier) { (keypadMeasurables, displayMeasurables), constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight

        val keypadPlaceables = keypadMeasurables.map {
            it.measure(Constraints(minWidth = width, maxWidth = width, maxHeight = height))
        }
        val keypadHeight = keypadPlaceables.maxOfOrNull { it.height } ?: 0

        val collapsedHeight = (height - keypadHeight).coerceAtLeast(0)
        val expandedHeight = (height - bottomInsetPx - KeypadPeek.roundToPx()).coerceAtLeast(collapsedHeight)
        val travel = expandedHeight - collapsedHeight
        sheetState.travelPx = travel.toFloat()

        // Reading the fraction here means dragging only re-runs layout, not composition
        val displayHeight = collapsedHeight + (travel * sheetState.fraction).roundToInt()
        val displayPlaceables = displayMeasurables.map {
            it.measure(Constraints.fixed(width, displayHeight))
        }

        layout(width, height) {
            keypadPlaceables.forEach { it.placeRelative(0, height - it.height) }
            displayPlaceables.forEach { it.placeRelative(0, 0) }
        }
    }
}

@Preview(widthDp = 390, heightDp = 700)
@Composable
private fun CalculatorLayoutPreview() {
    CalculatorLayout(
        sheetState = rememberTopSheetState(),
        bottomInsetPx = 0,
        display = { Box(Modifier.background(Color.Green)) },
        keypad = { Box(Modifier.fillMaxWidth().height(400.dp).background(Color.Red)) },
    )
}
