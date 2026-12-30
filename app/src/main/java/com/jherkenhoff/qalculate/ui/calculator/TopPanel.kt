package com.jherkenhoff.qalculate.ui.calculator

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jherkenhoff.qalculate.R
import com.jherkenhoff.qalculate.data.database.model.CalculationHistoryItem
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

@Composable
fun TopPanel(
    input: TextFieldValue,
    onInputChange: (TextFieldValue) -> Unit,
    angleUnit: String,
    notation: String,
    onMenuClick: () -> Unit,
    onAngleUnitClick: () -> Unit,
    onNotationClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onClearHistoryClick: () -> Unit = {},
    parsedExpression: @Composable () -> Unit,
    result: @Composable () -> Unit,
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
            .shadow(6.dp, DisplayShape)
            .background(c.display, DisplayShape)
            .border(1.dp, c.displayOutline, DisplayShape)
            .insetShadow(DisplayShape, Color.Black.copy(alpha = 0.18f))
            .padding(horizontal = 18.dp, vertical = 10.dp),
    ) {
        // Header: menu on the left, RAD / ENG as quiet text buttons on the right;
        // while the history is open the RAD / ENG buttons are replaced by a clear button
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
                    DisplayTextButton(stringResource(R.string.clear_history)) { clearHistoryDialogOpen = true }
                } else {
                    Row() {
                        DisplayTextButton(angleUnit, onAngleUnitClick)
                        DisplayTextButton(notation, onNotationClick)
                    }
                }
            }
            IconButton(onClick = onHistoryClick) {
                Icon(Icons.Filled.History, contentDescription = "History", tint = c.onDisplayMuted)
            }
        }

        // Calculation history, newest at the bottom. Takes all height the input does not need.
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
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
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(history.asReversed(), key = { it.id }) { item ->
                    AdaptiveLeadTrailRow(
                        modifier = Modifier.fillMaxWidth(),
                        leading = {
                            Text(
                                text = item.input,
                                modifier = Modifier.copyOnLongClick(item.input),
                                color = c.onDisplayMuted,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        trailing = {
                            Text(
                                text = mathExpressionAnnotatedString(item.result, color = false),
                                modifier = Modifier.copyOnLongClick(mathExpressionPlainText(item.result)),
                                color = c.onDisplayMuted,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                    )
                }
            }
            // Empty state, only visible while the sheet is open
            if (expanded && history.isEmpty()) {
                Text(
                    text = stringResource(R.string.history_empty),
                    color = c.onDisplayMuted,
                    fontSize = 14.sp,
                )
            }
        }

        // Input, parsed expression
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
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
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(c.displayDivider))
            Box(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                CompositionLocalProvider(
                    LocalContentColor provides c.onDisplayMuted,
                    LocalTextStyle provides TextStyle(fontSize = 16.sp),
                ) { parsedExpression() }
            }
        }

        // Result
        Box(
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            result()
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

/** Soft shadow along the top edge inside [shape], like a recessed panel. */
private fun Modifier.insetShadow(shape: Shape, color: Color, height: Dp = 6.dp): Modifier =
    drawWithContent {
        drawContent()
        val path = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithContent)) }
        clipPath(path) {
            drawRect(
                brush = Brush.verticalGradient(listOf(color, Color.Transparent), startY = 0f, endY = height.toPx()),
                topLeft = Offset.Zero,
                size = Size(size.width, height.toPx()),
            )
        }
    }

@Composable
private fun DisplayPreviewContent() {
    var input by remember { mutableStateOf(TextFieldValue("pi/2*sqrt((2/3)^2-2*sqrt(cos(2*pi)))")) }
    Box(Modifier.background(CalculatorTheme.colors.panel).padding(12.dp)) {
        TopPanel(
            input = input,
            onInputChange = { input = it },
            angleUnit = "RAD",
            notation = "ENG",
            onMenuClick = {},
            onAngleUnitClick = {},
            onNotationClick = {},
            onHistoryClick = {},
            parsedExpression = { Text("π/2 × √((2/3)² − 2√cos(2π))") },
            result = { Text("= iπ√14 / 6") },
            history = listOf(
                CalculationHistoryItem(id = 0, "sqrt(2)+1", "", "2.41421", LocalDateTime.now(), LocalDateTime.now()),
                CalculationHistoryItem(1, "sin(pi/4)", "", "= 0.707107", LocalDateTime.now(), LocalDateTime.now()),
                CalculationHistoryItem(2, "2^10", "", "= 1024", LocalDateTime.now(), LocalDateTime.now()),
            ),
            modifier = Modifier.fillMaxWidth().height(250.dp),
        )
    }
}

@Preview(name = "Display – dark", widthDp = 390, heightDp = 280)
@Composable
private fun DisplayDarkPreview() = QalculateTheme(darkTheme = true) { DisplayPreviewContent() }

@Preview(name = "Display – light", widthDp = 390, heightDp = 280)
@Composable
private fun DisplayLightPreview() = QalculateTheme(darkTheme = false) { DisplayPreviewContent() }