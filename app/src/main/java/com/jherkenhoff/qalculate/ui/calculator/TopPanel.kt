package com.jherkenhoff.qalculate.ui.calculator

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jherkenhoff.qalculate.R
import com.jherkenhoff.qalculate.data.database.model.CalculationHistoryItem
import com.jherkenhoff.qalculate.model.Settings
import com.jherkenhoff.qalculate.ui.common.AdaptiveLeadTrailRow
import com.jherkenhoff.qalculate.ui.common.ClearHistoryDialog
import com.jherkenhoff.qalculate.ui.common.copyOnLongClick
import com.jherkenhoff.qalculate.ui.common.mathExpressionAnnotatedString
import com.jherkenhoff.qalculate.ui.common.mathExpressionPlainText
import com.jherkenhoff.qalculate.ui.theme.CalculatorTheme
import com.jherkenhoff.qalculate.ui.theme.QalculateTheme
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import kotlin.math.roundToInt

private val DisplayShape = RoundedCornerShape(14.dp)

/** Short label for the setting, as shown on the text button. */
private val Settings.AngleUnit.label: String
    get() = when (this) {
        Settings.AngleUnit.DEGREES -> "DEG"
        Settings.AngleUnit.RADIANS -> "RAD"
        Settings.AngleUnit.GRADIANS -> "GRAD"
    }

private val Settings.NumericalDisplayMode.label: String
    get() = when (this) {
        Settings.NumericalDisplayMode.NORMAL -> "NORM"
        Settings.NumericalDisplayMode.SCIENTIFIC -> "SCI"
        Settings.NumericalDisplayMode.ENGINEERING -> "ENG"
    }

/** Full name for the setting, as shown in the dropdown menu. */
private val Settings.AngleUnit.displayName: String
    get() = when (this) {
        Settings.AngleUnit.DEGREES -> "Degrees"
        Settings.AngleUnit.RADIANS -> "Radians"
        Settings.AngleUnit.GRADIANS -> "Gradians"
    }

private val Settings.NumericalDisplayMode.displayName: String
    get() = when (this) {
        Settings.NumericalDisplayMode.NORMAL -> "Normal"
        Settings.NumericalDisplayMode.SCIENTIFIC -> "Scientific"
        Settings.NumericalDisplayMode.ENGINEERING -> "Engineering"
    }

@Composable
fun TopPanel(
    input: TextFieldValue,
    onInputChange: (TextFieldValue) -> Unit,
    angleUnit: Settings.AngleUnit,
    notation: Settings.NumericalDisplayMode,
    onMenuClick: () -> Unit,
    onAngleUnitSelected: (Settings.AngleUnit) -> Unit,
    onNumericalDisplayModeSelected: (Settings.NumericalDisplayMode) -> Unit,
    onHistoryClick: () -> Unit,
    onClearHistoryClick: () -> Unit = {},
    onHistoryItemClicked: (CalculationHistoryItem) -> Unit = {},
    onHistoryItemDeleted: (CalculationHistoryItem) -> Unit = {},
    parsedExpression: String,
    resultExpression: String,
    sheetState: TopPanelState = rememberTopPanelState(),
    enableImeInput: Boolean = true,
    history: List<CalculationHistoryItem> = emptyList(),
    modifier: Modifier = Modifier,
) {
    val c = CalculatorTheme.colors
    val scope = rememberCoroutineScope()
    var clearHistoryDialogOpen by remember { mutableStateOf(false) }
    val historyScrollState = rememberLazyListState()
    val expanded by remember(sheetState) { derivedStateOf { sheetState.fraction > 0.8f } }
    // Whether the history list overflows and needs scrolling
    val historyOverflowing by remember(historyScrollState) {
        derivedStateOf { historyScrollState.layoutInfo.totalItemsCount != historyScrollState.layoutInfo.visibleItemsInfo.size }
    }

    LaunchedEffect(history.isEmpty()) { if (history.isEmpty()) sheetState.collapse() }
    // Jump back to the newest entry when one is added
    LaunchedEffect(history.lastOrNull()?.id) { if (history.isNotEmpty()) historyScrollState.requestScrollToItem(0) }
    // Scroll to the newest entry when the sheet is dragged back to its default size
    DisposableEffect(sheetState) {
        sheetState.onSettled = { if (it <= 0f) scope.launch { if (historyScrollState.layoutInfo.totalItemsCount > 0) historyScrollState.animateScrollToItem(0) } }
        onDispose { sheetState.onSettled = null }
    }
    BackHandler(enabled = expanded) { scope.launch { sheetState.collapse() } }

    Column(
        modifier = modifier
            // Without this, touches on empty areas of the sheet would reach the keys below
            .pointerInput(Unit) {}
            // The whole sheet moves with a vertical drag; a touch on the (enabled) history
            // list still scrolls it first, because inner pointer handlers claim the gesture
            .draggable(
                state = rememberDraggableState { sheetState.dragBy(it) },
                orientation = Orientation.Vertical,
                onDragStopped = { velocity -> sheetState.settle(velocity) },
            )
            .background(c.display, DisplayShape)
            .border(1.dp, c.displayOutline, DisplayShape)
            .innerShadow(
                DisplayShape,
                shadow = Shadow(
                    radius = 9.dp,
                    spread = 5.dp,
                    color = Color.Black.copy(alpha = 0.15f),
                    offset = DpOffset(x = 0.dp, 5.dp)
                )
            )
            .padding(horizontal = 18.dp, vertical = 10.dp),
    ) {
        Header(
            angleUnit = angleUnit,
            notation = notation,
            expanded = expanded,
            onMenuClick = onMenuClick,
            onAngleUnitSelected = onAngleUnitSelected,
            onNumericalDisplayModeSelected = onNumericalDisplayModeSelected,
            onHistoryClick = onHistoryClick,
            onClearHistoryClick = { clearHistoryDialogOpen = true },
        )

        // Calculation history, newest at the bottom. Takes all height the input does not need.
        HistoryList(
            modifier = Modifier.weight(1f),
            history = history,
            expanded = expanded,
            historyScrollState = historyScrollState,
            historyOverflowing = historyOverflowing,
            sheetState = sheetState,
            onHistoryItemClicked = onHistoryItemClicked,
            onHistoryItemDeleted = onHistoryItemDeleted,
        )

        // Input, parsed expression
        InputSection(
            input = input,
            onInputChange = onInputChange,
            enableImeInput = enableImeInput,
            parsedExpression = parsedExpression,
        )

        // Result
        Box(
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            AutoSizeText(
                text = mathExpressionAnnotatedString(resultExpression),
                alignment = Alignment.CenterEnd,
                minTextSize = 14.sp,
                maxTextSize = 40.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .copyOnLongClick(mathExpressionPlainText(resultExpression)),
            )
        }

        DragHandle(sheetState, expanded)
    }

    if (clearHistoryDialogOpen) {
        ClearHistoryDialog(
            onClearHistoryClick = onClearHistoryClick,
            onDismissRequest = { clearHistoryDialogOpen = false },
        )
    }
}

@Composable
private fun Header(
    angleUnit: Settings.AngleUnit,
    notation: Settings.NumericalDisplayMode,
    expanded: Boolean,
    onMenuClick: () -> Unit,
    onAngleUnitSelected: (Settings.AngleUnit) -> Unit,
    onNumericalDisplayModeSelected: (Settings.NumericalDisplayMode) -> Unit,
    onHistoryClick: () -> Unit,
    onClearHistoryClick: () -> Unit,
) {
    val c = CalculatorTheme.colors

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onMenuClick, modifier = Modifier.offset(x = (-12).dp)) {
            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = c.onDisplay)
        }
        Box(Modifier.weight(1f))
        AnimatedContent(
            targetState = expanded,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "headerButtons",
        ) { clearHistoryVisible ->
            if (clearHistoryVisible) {
                DisplayTextButton(stringResource(R.string.clear_history), onClearHistoryClick)
            } else {
                Row() {
                    SettingMenuButton(
                        label = angleUnit.label,
                        entries = Settings.AngleUnit.entries,
                        entryName = { it.displayName },
                        onEntrySelected = onAngleUnitSelected,
                    )
                    SettingMenuButton(
                        label = notation.label,
                        entries = Settings.NumericalDisplayMode.entries,
                        entryName = { it.displayName },
                        onEntrySelected = onNumericalDisplayModeSelected,
                    )
                }
            }
        }
        IconButton(onClick = onHistoryClick) {
            Icon(Icons.Filled.History, contentDescription = "History", tint = c.onDisplayMuted)
        }
    }
}

@Composable
private fun HistoryList(
    modifier: Modifier = Modifier,
    history: List<CalculationHistoryItem>,
    expanded: Boolean,
    historyScrollState: LazyListState,
    historyOverflowing: Boolean,
    sheetState: TopPanelState,
    onHistoryItemClicked: (CalculationHistoryItem) -> Unit,
    onHistoryItemDeleted: (CalculationHistoryItem) -> Unit,
) {
    val c = CalculatorTheme.colors

    val fadeHeight = 48.dp

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        LazyColumn(
            state = historyScrollState,
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(sheetState.nestedScrollConnection),
            reverseLayout = true,
            // Disabled while the list fits, so a drag on it moves the sheet instead
            userScrollEnabled = historyOverflowing,
            verticalArrangement = Arrangement.Bottom,
        ) {
            items(history.asReversed(), key = { it.id }) { item ->
                HistoryItem(
                    modifier = Modifier.fillMaxWidth(),
                    item = item,
                    onItemClicked = onHistoryItemClicked,
                    onItemDeleted = onHistoryItemDeleted,
                )
            }
            item {
                Spacer(Modifier.height(fadeHeight))
            }
        }
        AnimatedVisibility(expanded && history.isEmpty()) {
            Text(
                text = stringResource(R.string.history_empty),
                color = c.onDisplayMuted,
                fontSize = 14.sp,
            )
        }
        // Fade items out at the top edge, where the list overflows
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(fadeHeight)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(c.display, c.display.copy(alpha = 0f))
                    )
                )
        )
    }
}

@Composable
private fun HistoryItem(
    modifier: Modifier = Modifier,
    item: CalculationHistoryItem,
    onItemClicked: (CalculationHistoryItem) -> Unit,
    onItemDeleted: (CalculationHistoryItem) -> Unit,
) {
    val c = CalculatorTheme.colors
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var menuOpen by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        AdaptiveLeadTrailRow(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = { onItemClicked(item) },
                    onLongClick = { menuOpen = true },
                )
                .padding(vertical = 4.dp),
            leading = {
                Text(
                    text = item.input,
                    color = c.onDisplayMuted,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            trailing = {
                Text(
                    text = mathExpressionAnnotatedString(item.result, color = false),
                    color = c.onDisplayMuted,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
        )
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            if (item.input.isNotBlank()) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.history_copy_input)) },
                    onClick = {
                        menuOpen = false
                        copyToClipboard(clipboard, context, item.input)
                    },
                )
            }
            if (mathExpressionPlainText(item.result).isNotBlank()) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.history_copy_result)) },
                    onClick = {
                        menuOpen = false
                        copyToClipboard(clipboard, context, mathExpressionPlainText(item.result))
                    },
                )
            }
            DropdownMenuItem(
                text = { Text(stringResource(R.string.history_delete_entry)) },
                onClick = {
                    menuOpen = false
                    onItemDeleted(item)
                },
            )
        }
    }
}

private fun copyToClipboard(clipboard: ClipboardManager, context: Context, text: String) {
    clipboard.setText(AnnotatedString(text))
    Toast.makeText(context, context.getString(R.string.copied_to_clipboard), Toast.LENGTH_SHORT).show()
}

@Composable
private fun InputSection(
    input: TextFieldValue,
    onInputChange: (TextFieldValue) -> Unit,
    enableImeInput: Boolean,
    parsedExpression: String,
) {
    val c = CalculatorTheme.colors
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        @OptIn(ExperimentalComposeUiApi::class)
        InterceptPlatformTextInput(
            interceptor = { request, nextHandler ->
                if (enableImeInput) {
                    nextHandler.startInputMethod(request)
                } else {
                    awaitCancellation()
                }
            }
        ) {
            BasicTextField(
                value = input,
                onValueChange = onInputChange,
                textStyle = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 18.sp,
                    lineHeight = 26.sp,
                    color = c.onDisplay,
                ),
                cursorBrush = SolidColor(c.displayResult),
                keyboardOptions = KeyboardOptions(
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Send,
                    showKeyboardOnFocus = false
                ),
                modifier = Modifier.focusRequester(focusRequester).fillMaxWidth(),
            )
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.displayDivider))
        Box(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            CompositionLocalProvider(
                LocalContentColor provides c.onDisplayMuted,
                LocalTextStyle provides TextStyle(fontSize = 16.sp),
            ) { Text(mathExpressionAnnotatedString(parsedExpression)) }
        }
    }
}

/**
 * Grows from zero height as the sheet is pulled down, so the collapsed display looks
 * as before. Drag it (or tap it) to close the sheet again.
 */
@Composable
private fun DragHandle(sheetState: TopPanelState, expanded: Boolean) {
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
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(width = 32.dp, height = 4.dp)
                .background(CalculatorTheme.colors.onDisplayMuted.copy(alpha = 0.5f), CircleShape),
        )
    }
}

@Composable
private fun DisplayTextButton(text: String, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 8.dp),
        colors = ButtonDefaults.textButtonColors(contentColor = CalculatorTheme.colors.onDisplayMuted),
    ) {
        Text(text, fontSize = 13.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.4.sp)
    }
}

/**
 * A quiet text button showing the current value of a setting. Tapping it opens a
 * dropdown menu with the values to choose from.
 */
@Composable
private fun <T : Enum<T>> SettingMenuButton(
    label: String,
    entries: List<T>,
    entryName: (T) -> String,
    onEntrySelected: (T) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    // The menu anchors to the layout node it is composed in, so it must live in the
    // same Box as the button to open directly below it.
    Box {
        DisplayTextButton(label) { expanded = true }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            entries.forEach { entry ->
                DropdownMenuItem(
                    text = { Text(entryName(entry)) },
                    onClick = {
                        expanded = false
                        onEntrySelected(entry)
                    },
                )
            }
        }
    }
}

@Composable
private fun DisplayPreviewContent() {
    var input by remember { mutableStateOf(TextFieldValue("pi/2*sqrt((2/3)^2-2*sqrt(cos(2*pi)))")) }
    Box(Modifier.background(CalculatorTheme.colors.panel).padding(12.dp)) {
        TopPanel(
            input = input,
            onInputChange = { input = it },
            angleUnit = Settings.AngleUnit.RADIANS,
            notation = Settings.NumericalDisplayMode.ENGINEERING,
            onMenuClick = {},
            onAngleUnitSelected = {},
            onNumericalDisplayModeSelected = {},
            onHistoryClick = {},
            parsedExpression = "π/2 × √((2/3)² − 2√cos(2π))",
            resultExpression = "= iπ√14 / 6",
            history = listOf(
                CalculationHistoryItem(id = 0, "sqrt(2)+1", "", "2.41421", LocalDateTime.now(), LocalDateTime.now()),
                CalculationHistoryItem(1, "sin(pi/4)", "", "= 0.707107", LocalDateTime.now(), LocalDateTime.now()),
                CalculationHistoryItem(2, "2^10", "", "= 1024", LocalDateTime.now(), LocalDateTime.now()),
            ),
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Preview(name = "Display – dark", widthDp = 390, heightDp = 500)
@Composable
private fun DisplayDarkPreview() = QalculateTheme(darkTheme = true) { DisplayPreviewContent() }

@Preview(name = "Display – light", widthDp = 390, heightDp = 500)
@Composable
private fun DisplayLightPreview() = QalculateTheme(darkTheme = false) { DisplayPreviewContent() }