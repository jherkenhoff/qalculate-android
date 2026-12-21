package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jherkenhoff.qalculate.model.CalculatorAction
import com.jherkenhoff.qalculate.ui.PreviewData
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

/**
 * The calculation history: a separate, read-only list of submitted calculations.
 * Tapping an item loads a copy of it into the active calculation; drag reorders it.
 */
class CalculationListState(
    internal val lazyListState: LazyListState
)

@Composable
fun rememberCalculationListState(): CalculationListState {
    val lazyListState = rememberLazyListState()
    return remember { CalculationListState(lazyListState) }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CalculationList(
    calculationListData: CalculationListData,
    calculationListState: CalculationListState,
    modifier: Modifier = Modifier,
    onCalculationClick: (Long) -> Unit = {},
    onCalculationDragged: (Int, Int) -> Unit = { _, _ -> },
    onCalculationDragStopped: () -> Unit = {},
    onAction: (CalculatorAction) -> Unit = {}
) {
    val calculations = calculationListData.items

    val hapticFeedback = LocalHapticFeedback.current
    val reorderableListState = rememberReorderableLazyListState(calculationListState.lazyListState) { from, to ->
        onCalculationDragged(calculations.lastIndex - from.index + 1, calculations.lastIndex - to.index + 1)

        hapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
    }

    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        state = calculationListState.lazyListState,
        verticalArrangement = Arrangement.Bottom,
        reverseLayout = true,
        modifier = modifier
            .fillMaxWidth()
    ) {
        calculations.withIndex().reversed().forEach { (i, calculation) ->
            val isFirstItem = i == 0
            val isLastItem = i == calculations.lastIndex

            item(key = calculation.id) {
                ReorderableItem(
                    reorderableListState,
                    key = calculation.id,
                    animateItemModifier = Modifier
                ) { isDragging ->
                    Box(
                        Modifier.then( if (isFirstItem) Modifier.fillParentMaxSize() else Modifier ),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        SharedTransitionLayout() {
                            AnimatedVisibility(true) {
                                PassiveCalculationListItem(
                                    calculation.id,
                                    calculation.input,
                                    calculation.result,
                                    calculation.executionOrderNumber,
                                    topRounded = isFirstItem,
                                    bottomRounded = isLastItem,
                                    this@SharedTransitionLayout,
                                    this@AnimatedVisibility,
                                    onClick = { onCalculationClick(calculation.id) },
                                    onAction = onAction,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview()
@Composable
private fun DefaultPreview() {
    val calculationListData = CalculationListData(PreviewData.calculationList)
    val calculationListState = rememberCalculationListState()

    CalculationList(
        calculationListData = calculationListData,
        calculationListState = calculationListState
    )
}
