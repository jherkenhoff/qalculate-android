package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** How much of the keypad stays visible below the fully expanded display. */
private val KeypadPeek: Dp = 72.dp

/** How dark the scrim gets once the sheet is fully expanded. */
private const val ScrimMaxAlpha = 0.6f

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
    val scope = rememberCoroutineScope()

    // Backdrop behind the sheet: it covers everything the sheet does not, so the keys
    // in the visible keypad strip stop working while the sheet is out. A tap collapses.
    val scrim = @Composable {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = ScrimMaxAlpha * sheetState.fraction))
                // detectTapGestures instead of clickable: no ripple on a full-screen scrim
                .pointerInput(Unit) { detectTapGestures(onTap = { scope.launch { sheetState.collapse() } }) }
        )
    }

    // Placed after the keypad and scrim, so the display is drawn on top and gets touches first
    Layout(contents = listOf(keypad, scrim, display), modifier = modifier) { (keypadMeasurables, scrimMeasurables, displayMeasurables), constraints ->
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

        // Zero height while collapsed, so the keypad stays fully interactive
        val scrimHeight = if (sheetState.fraction > 0f) height - displayHeight else 0
        val scrimPlaceables = scrimMeasurables.map {
            it.measure(Constraints.fixed(width, scrimHeight))
        }

        layout(width, height) {
            keypadPlaceables.forEach { it.placeRelative(0, height - it.height) }
            scrimPlaceables.forEach { it.placeRelative(0, displayHeight) }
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
