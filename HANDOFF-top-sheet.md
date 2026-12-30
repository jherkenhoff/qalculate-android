# Handoff: history top sheet

## Goal (user request)
- The top panel (`CalculatorDisplay`) extends downwards when the calculation history list is dragged/scrolled, like a top sheet.
- When extended it **overlaps** the keypad (the keypad does not move or resize).
- It does **not** reach the bottom, so the user sees that something is underneath.
- In the dragged state it shows a small drag handle.

## Status
Nothing is changed in the repository yet. The code below was tried in a scratch copy:
`compileDebugKotlin` and `testDebugUnitTest` passed. **No gesture or visual behaviour
was tested on a device.** That is the main remaining risk (see "Verify on emulator").

## Current code (relevant facts)
All paths are under `app/src/main/java/com/jherkenhoff/qalculate/ui/calculator/`.
- `CalculatorScreen.kt`: `CalculatorScreenContent` is a `Column` with `CalculatorDisplay` (`weight(1f)`) above an `AnimatedContent` holding the `Keypad`.
- `CalculatorDisplay.kt`: header row, history `Column` (`weight(1f)`, only if non-empty), input column (`weight(1f)`), result.
- History is ordered `id ASC`, so the newest entry is last. The list currently starts scrolled to the oldest.
- `CalculatorLayout.kt` is an empty, unused stub. Reuse it for the new layout.
- `QalculateApp.kt` has drawer gestures disabled while closed, so no gesture conflict there.

## Design
| Topic | Decision |
|---|---|
| State | `TopSheetState.fraction`, 0 = collapsed, 1 = expanded. A fraction survives size changes (IME, rotation). |
| Layout | Custom `Layout`: keypad at the bottom, display on top with height `collapsed + travel * fraction`. |
| Expanded limit | 72 dp of keypad stays visible above the bottom inset. |
| Drag down on history | Sheet expands first, then the list scrolls to older entries. |
| Drag up on history | List scrolls to the newest entry first, then the sheet collapses. |
| Release | Fling decides by direction, otherwise snaps to the nearest anchor. |
| Extra height | All goes to the history. The input column becomes wrap-content. |
| History order | `reverseScrolling = true` keeps the newest entry at the bottom. |
| Drag handle | At the bottom edge; zero height when collapsed. Drag or tap it to collapse. |
| Back button | Collapses the sheet. |
| Empty history | Sheet cannot expand. |

Intentional visible change in the collapsed state: history is now bottom-aligned directly
above the input and gets all free space (before: a fixed half, top-aligned). The display
also gets a 6 dp drop shadow. Mention both to the user when done.

Out of scope: the History icon button (still a no-op), tapping history items, autocomplete.

## Steps

### 1. New file `app/src/main/java/com/jherkenhoff/qalculate/ui/calculator/TopSheetState.kt`
```kotlin
package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateTo
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import kotlin.math.abs

/** Flings faster than this (px/s) decide the target by direction alone. */
private const val FlingThreshold = 800f

/**
 * State of the top sheet. [fraction] is 0 when collapsed and 1 when fully expanded.
 * All drag deltas are in px, positive = finger moving down = expanding.
 */
@Stable
class TopSheetState {
    var fraction by mutableFloatStateOf(0f)
        private set

    /** Travel distance between collapsed and expanded. Set by the layout while measuring. */
    var travelPx = 0f

    /** Expanding is only allowed while there is something to show. */
    var enabled = true

    // Incremented to abort a running animation as soon as something else moves the sheet.
    private var generation = 0

    /** Moves the sheet by [delta] px and returns the part of it that was used. */
    fun dragBy(delta: Float): Float {
        if (travelPx <= 0f || (delta > 0f && !enabled)) return 0f
        generation++
        val old = fraction
        fraction = (old + delta / travelPx).coerceIn(0f, 1f)
        return (fraction - old) * travelPx
    }

    /** Animates to the anchor that matches the release [velocity] (px/s). */
    suspend fun settle(velocity: Float) {
        val expand = if (abs(velocity) > FlingThreshold) velocity > 0f else fraction > 0.5f
        animateTo(if (expand && enabled) 1f else 0f, velocity)
    }

    suspend fun collapse() = animateTo(0f)

    private suspend fun animateTo(target: Float, velocity: Float = 0f) {
        val myGeneration = ++generation
        val initialVelocity = if (travelPx > 0f) velocity / travelPx else 0f
        AnimationState(initialValue = fraction, initialVelocity = initialVelocity).animateTo(
            targetValue = target,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow, visibilityThreshold = 0.001f),
        ) {
            if (myGeneration != generation) cancelAnimation()
            else fraction = value.coerceIn(0f, 1f)
        }
    }

    /**
     * Connects the history list to the sheet. Dragging down expands the sheet first and
     * scrolls the list afterwards; dragging up scrolls the list to its newest entry
     * first and collapses the sheet with what is left over.
     */
    val nestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
            if (source == NestedScrollSource.UserInput && available.y > 0f)
                Offset(0f, dragBy(available.y))
            else Offset.Zero

        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
            if (source == NestedScrollSource.UserInput && available.y < 0f)
                Offset(0f, dragBy(available.y))
            else Offset.Zero

        override suspend fun onPreFling(available: Velocity): Velocity {
            // Only take over the fling if the sheet was left between its two anchors
            if (fraction <= 0f || fraction >= 1f) return Velocity.Zero
            settle(available.y)
            return available
        }
    }
}

@Composable
fun rememberTopSheetState(): TopSheetState = remember { TopSheetState() }
```

### 2. Replace `app/src/main/java/com/jherkenhoff/qalculate/ui/calculator/CalculatorLayout.kt`
```kotlin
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
```

### 3. Edit `CalculatorDisplay.kt`

**3a. Imports** to add:
```kotlin
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
```

**3b. Parameter**: add before `enableImeInput`:
```kotlin
    sheetState: TopSheetState = rememberTopSheetState(),
```

**3c. Start of the body**: replace the line `val c = CalculatorTheme.colors` with:
```kotlin
    val c = CalculatorTheme.colors
    val scope = rememberCoroutineScope()
    val historyScrollState = rememberScrollState()
    val expanded by remember(sheetState) { derivedStateOf { sheetState.fraction > 0f } }

    SideEffect { sheetState.enabled = history.isNotEmpty() }
    LaunchedEffect(history.isEmpty()) { if (history.isEmpty()) sheetState.collapse() }
    // Jump back to the newest entry when one is added
    LaunchedEffect(history.lastOrNull()?.id) { historyScrollState.scrollTo(0) }
    BackHandler(enabled = expanded) { scope.launch { sheetState.collapse() } }
```

**3d. Root `Column` modifier**: the chain now starts like this (`.background` and the rest stay as they are):
```kotlin
        modifier = modifier
            // Without this, touches on empty areas of the sheet would reach the keys below
            .pointerInput(Unit) {}
            .shadow(6.dp, DisplayShape)
```

**3e. History**: replace the whole `// Calculation history` block including `if (history.isNotEmpty())` with:
```kotlin
        // Calculation history, newest at the bottom. Takes all height the input does not need.
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .nestedScroll(sheetState.nestedScrollConnection)
                .verticalScroll(historyScrollState, reverseScrolling = true),
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.Bottom),
        ) {
            history.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.input,
                        modifier = Modifier.weight(1f),
                        color = c.onDisplayMuted,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = mathExpressionAnnotatedString(item.result, color = false),
                        color = c.onDisplayMuted,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
```

**3f. Input column**: change only `modifier` and `verticalArrangement` of the `// Input, parsed expression` column:
```kotlin
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
```

**3g. Handle**: after the `// Result` `Box`, as the last child of the root `Column`, add:
```kotlin
        DragHandle(sheetState, expanded)
```

and add this composable next to `DisplayTextButton`:
```kotlin
/**
 * Grows from zero height as the sheet is pulled down, so the collapsed display looks
 * as before. Drag it (or tap it) to close the sheet again.
 */
@Composable
private fun DragHandle(sheetState: TopSheetState, expanded: Boolean) {
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .layout { measurable, constraints ->
                // Fully visible after the first fifth of the travel
                val visibility = (sheetState.fraction * 5f).coerceAtMost(1f)
                val height = (20.dp.toPx() * visibility).roundToInt()
                val placeable = measurable.measure(constraints.copy(minHeight = height, maxHeight = height))
                layout(placeable.width, height) { placeable.place(0, 0) }
            }
            .clipToBounds()
            .draggable(
                state = rememberDraggableState { sheetState.dragBy(it) },
                orientation = Orientation.Vertical,
                enabled = expanded,
                onDragStopped = { velocity -> sheetState.settle(velocity) },
            )
            .clickable(enabled = expanded, onClickLabel = "Collapse history") {
                scope.launch { sheetState.collapse() }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(width = 32.dp, height = 4.dp)
                .background(CalculatorTheme.colors.onDisplayMuted.copy(alpha = 0.5f), CircleShape),
        )
    }
}
```

**3h. Preview**: `DisplayPreviewContent` needs no change to compile.

### 4. Edit `CalculatorScreen.kt`
In `CalculatorScreenContent`, add below `val keypads = ...`:
```kotlin
    val sheetState = rememberTopSheetState()
```

Replace the whole root `Column(...) { ... }` (to the end of the function) with the following.
The parameters of `CalculatorDisplay` and the keypad are unchanged except `sheetState` and
the display modifier (`weight(1f).fillMaxWidth()` becomes `fillMaxSize()`).
```kotlin
    CalculatorLayout(
        sheetState = sheetState,
        bottomInsetPx = WindowInsets.safeContent.getBottom(localDensity),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 8.dp),
        display = {
            CalculatorDisplay(
                input = activeCalculationData.input,
                onInputChange = onInputFieldValueChange,
                angleUnit = "RAD",
                notation = "ENG",
                onMenuClick = onMenuClick,
                history = calculationHistory,
                enableImeInput = keypads[activeKeypadIndex].imeEnabled,
                onAngleUnitClick = { },
                onNotationClick = { },
                onHistoryClick = { },
                parsedExpression = { Text(mathExpressionAnnotatedString(activeCalculationData.parsed)) },
                result = {
                    AutoSizeText(
                        text = mathExpressionAnnotatedString(activeCalculationData.result),
                        alignment = Alignment.CenterEnd,
                        minTextSize = 14.sp,
                        maxTextSize = 40.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
                sheetState = sheetState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = WindowInsets.safeContent.getTop(localDensity).toDp()
                    )
                    .padding(vertical = 6.dp),
            )
        },
        keypad = {
            AnimatedContent(
                activeKeypadIndex,
                transitionSpec = {
                    val forward = targetState > initialState
                    slideInHorizontally(
                        initialOffsetX = { if (forward) it else -it },
                        animationSpec = tween(150, easing = FastOutSlowInEasing)
                    ) togetherWith
                    slideOutHorizontally(
                        targetOffsetX = { if (forward) -it else it },
                        animationSpec = tween(150, easing = FastOutSlowInEasing)
                    )
                }
            ) {
                Keypad(
                    keypads[it],
                    onAction = onAction,
                    keyVibration = settings.keyVibration,
                    modifier = Modifier
                        .padding(
                            bottom = WindowInsets.safeContent.getBottom(localDensity).toDp()
                        )
                )
            }
        },
    )
}
```

Then remove the now unused import `androidx.compose.foundation.layout.Column`.

### 5. New test `app/src/test/java/com/jherkenhoff/qalculate/ui/calculator/TopSheetStateTest.kt`
```kotlin
package com.jherkenhoff.qalculate.ui.calculator

import org.junit.Assert.assertEquals
import org.junit.Test

class TopSheetStateTest {
    private fun state() = TopSheetState().apply { travelPx = 200f }

    @Test
    fun dragByReturnsOnlyTheUsedDelta() {
        val state = state()
        assertEquals(50f, state.dragBy(50f), 0.01f)
        assertEquals(150f, state.dragBy(500f), 0.01f)
        assertEquals(1f, state.fraction, 0.001f)
        assertEquals(-200f, state.dragBy(-500f), 0.01f)
        assertEquals(0f, state.fraction, 0.001f)
    }

    @Test
    fun disabledSheetCannotExpand() {
        val state = state().apply { enabled = false }
        assertEquals(0f, state.dragBy(50f), 0.01f)
        assertEquals(0f, state.fraction, 0.001f)
    }
}
```

### 6. Build
```sh
./gradlew :app:compileDebugKotlin :app:testDebugUnitTest --offline
```

## Verify on emulator
SDK is at `~/Android/Sdk`, AVD name `Medium_Phone`:
```sh
~/Android/Sdk/emulator/emulator -avd Medium_Phone &
~/Android/Sdk/platform-tools/adb wait-for-device
./gradlew :app:installDebug --offline
```
`adb devices` may also list an offline physical phone; use `adb -e` to target the emulator.
Add a few calculations first (the keypad's submit key), then check:

1. Drag down on history: sheet follows the finger, covers the keypad, leaves about one key row visible; handle appears.
2. Repeat with only 1–2 entries (list not scrollable). It must still expand. If it does not, add
   `Modifier.draggable` (vertical, calling `dragBy` / `settle`) to the history area for the case where
   the list cannot scroll.
3. With many entries, expanded: dragging down scrolls to older entries; dragging up returns to the newest, then collapses.
4. Release halfway: snaps. A quick flick goes in the flick direction.
5. Drag the handle up: it must track the finger smoothly (it moves while being dragged, so watch for jitter). Tap on handle collapses.
6. Touches on blank areas of the expanded sheet do **not** trigger keys underneath; the visible key row still works.
7. Back button collapses; a second press behaves as before.
8. Clear history from the drawer while expanded: sheet collapses and cannot be pulled down.
9. Submit a calculation after scrolling up in history: list jumps to the newest entry.
10. With the system keyboard open (a keypad with `imeEnabled`), and in landscape: no crash, sheet stays above the keyboard.
11. Light and dark theme: shadow and handle are visible.

## Open choices (defaults picked, easy to change)
- Peek height: `KeypadPeek` in `CalculatorLayout.kt`.
- Keys in the visible strip stay active. Alternative: tapping the strip only collapses the sheet.
- Dragging on the header or input area does not expand the sheet (the request only named the history list).
