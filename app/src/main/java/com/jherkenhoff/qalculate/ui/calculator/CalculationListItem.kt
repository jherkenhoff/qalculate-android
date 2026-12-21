package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jherkenhoff.qalculate.model.CalculatorAction
import com.jherkenhoff.qalculate.ui.PreviewData
import com.jherkenhoff.qalculate.ui.common.AdaptiveLeadTrailRow
import com.jherkenhoff.qalculate.ui.common.mathExpressionAnnotatedString
import com.jherkenhoff.qalculate.ui.common.mathExpressionPlainText

private val largeCornerRadius = 16.dp
private val smallCornerRadius = 4.dp

fun Modifier.onLongPress(
    onLongPress: () -> Unit
): Modifier = pointerInput(onLongPress) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)

        val longPress = awaitLongPressOrCancellation(down.id)
        if (longPress != null) {
            onLongPress()
            // Consume everything until the finger is released.
            do {
                val event = awaitPointerEvent()
                event.changes.forEach { it.consume() }
            } while (event.changes.any { it.pressed })

        }
    }
}

@Composable
fun PassiveCalculationListItem(
    id: Long,
    input: String,
    result: String,
    executionOrderNumber: Int?,
    topRounded: Boolean,
    bottomRounded: Boolean,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    onAction: (CalculatorAction) -> Unit = {}
) {
    var menuOpen by remember { mutableStateOf(false) }

    val clipboardManager = LocalClipboardManager.current

    with(sharedTransitionScope) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(
                topStart = if (topRounded) largeCornerRadius else smallCornerRadius,
                topEnd = if (topRounded) largeCornerRadius else smallCornerRadius,
                bottomStart = if (bottomRounded) largeCornerRadius else smallCornerRadius,
                bottomEnd = if (bottomRounded) largeCornerRadius else smallCornerRadius
            ),
            modifier = modifier.fillMaxWidth().clickable { onClick() }.sharedElement(
                rememberSharedContentState("container"),
                animatedVisibilityScope
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .fillMaxHeight()
                ) {
                    Text(
                        executionOrderNumber?.toString() ?: "•",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.Center).padding(6.dp)
                            .sharedElement(
                                rememberSharedContentState("number"),
                                animatedVisibilityScope
                            )
                    )
                }
                VerticalDivider(Modifier.padding(vertical = 8.dp))
                AdaptiveLeadTrailRow(
                    leading = {
                        Text(
                            input,
                            modifier = Modifier
                                .padding(vertical = 8.dp, horizontal = 8.dp)
                                .sharedElement(
                                    rememberSharedContentState("input"),
                                    animatedVisibilityScope
                                ).onLongPress({
                                    clipboardManager.setText(
                                        AnnotatedString(input)
                                    )
                                })
                        )
                    },
                    trailing = {
                        Text(
                            mathExpressionAnnotatedString(result),
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .padding(vertical = 8.dp)
                                .sharedElement(
                                    rememberSharedContentState("result"),
                                    animatedVisibilityScope
                                ).onLongPress({
                                    clipboardManager.setText(
                                        AnnotatedString(mathExpressionPlainText(result))
                                    )
                                })
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
                Box(
                ) {
                    IconButton(
                        onClick = { menuOpen = true }
                    ) {
                        Icon(
                            Icons.Outlined.MoreVert,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Menu(
                        menuOpen,
                        id,
                        onDismissRequest = { menuOpen = false },
                        onAction = onAction
                    )
                }
            }
        }
    }
}


@Composable
private fun Menu(
    expanded: Boolean,
    calculationId: Long,
    onDismissRequest: () -> Unit,
    onAction: (CalculatorAction) -> Unit = {},
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest
    ) {
        DropdownMenuItem(
            text = { Text("Delete") },
            leadingIcon = { Icon(Icons.Outlined.Delete, contentDescription = null) },
            onClick = { onDismissRequest(); onAction(CalculatorAction.DeleteCalculation(calculationId)) }
        )
    }
}


@Preview
@Composable
private fun PassivePreview() {
    SharedTransitionLayout() {
        AnimatedVisibility(true) {
            Column() {
                PreviewData.calculationList.forEach {
                    PassiveCalculationListItem(
                        it.id,
                        it.input,
                        it.result,
                        it.executionOrderNumber,
                        topRounded = false,
                        bottomRounded = false,
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this@AnimatedVisibility
                    )
                }
            }
        }
    }
}

