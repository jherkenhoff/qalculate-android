package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jherkenhoff.qalculate.model.CalculatorAction
import com.jherkenhoff.qalculate.model.CalcKey
import com.jherkenhoff.qalculate.model.KeypadSection
import com.jherkenhoff.qalculate.model.KeyRole
import com.jherkenhoff.qalculate.model.Settings
import com.jherkenhoff.qalculate.ui.common.CalcActionLabelMapper
import com.jherkenhoff.qalculate.ui.theme.CalculatorColors
import com.jherkenhoff.qalculate.ui.theme.CalculatorTheme
import com.jherkenhoff.qalculate.ui.theme.KeyColors

@Composable
fun Keypad(
    keypadSections: List<KeypadSection>,
    calcActionLabelMapper: CalcActionLabelMapper,
    modifier: Modifier = Modifier,
    onKeyAction: (CalculatorAction) -> Unit = {},
) {
    val keyColors = CalculatorTheme.colors
    val haptics = LocalHapticFeedback.current

    Column(
        modifier.padding(horizontal = 3.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        keypadSections.forEach { keypad ->
            val items = keypad.keys.map {
                GridItem(
                    it.first.row,
                    it.first.column,
                    it.first.rowSpan,
                    it.first.columnSpan,
                    key = it.hashCode()
                ) {
                    KeypadKey(
                        calcKey = it.second,
                        calcActionLabelMapper = calcActionLabelMapper,
                        keyColors = keyColors,
                        haptics = haptics,
                        onKeyAction = onKeyAction,
                    )
                }
            }

            GridLayout(
                keypad.rows,
                keypad.cols,
                items,
                horizontalSpacing = 8.dp,
                verticalSpacing = 3.dp,
                aspectRatio = keypad.aspectRatio,
                modifier = Modifier.fillMaxWidth()
            )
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

@Preview
@Composable
private fun DefaultPreview() {
    Keypad(
        emptyList(),
        CalcActionLabelMapper(Settings.Default)
    )
}
