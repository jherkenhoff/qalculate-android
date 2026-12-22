package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jherkenhoff.qalculate.model.CalculatorAction
import com.jherkenhoff.qalculate.model.CalculatorAction.InsertText
import com.jherkenhoff.qalculate.model.Settings
import com.jherkenhoff.qalculate.ui.common.CalcActionLabelMapper
import com.jherkenhoff.qalculate.ui.theme.CalculatorColors
import com.jherkenhoff.qalculate.ui.theme.CalculatorTheme
import com.jherkenhoff.qalculate.ui.theme.KeyColors
import com.jherkenhoff.qalculate.ui.theme.QalculateTheme
import com.jherkenhoff.qalculate.ui.theme.keySurface

private val KeyShape = RoundedCornerShape(9.dp)

/**
 * One calculator key with its shift function printed above it.
 * Pass an icon (or any content) instead of text for keys like backspace.
 */
@Composable
fun Key(
    primaryAction: CalculatorAction,
    secondaryAction: CalculatorAction?,
    actionLabelMapper: CalcActionLabelMapper,
    onAction: (CalculatorAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val keyColors = CalculatorTheme.colors.colorsFor(primaryAction)
    // Darken a little and move down 1dp while pressed
    val container = if (pressed) lerp(keyColors.container, Color.Black, 0.12f) else keyColors.container

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {

        Box(
            Modifier.height(14.sp.toDp())
        ) {
            secondaryAction?.let {
                when (val label = actionLabelMapper(it)) {
                    is CalculatorKeyButtonActionLabel.Text ->
                        Text(
                            text = label.text,
                            color = CalculatorTheme.colors.shiftLabel,
                            maxLines = 1,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.5.sp, lineHeight = 14.sp)
                        )

                    is CalculatorKeyButtonActionLabel.Icon ->
                        Icon(
                            label.icon,
                            label.description,
                            tint = CalculatorTheme.colors.shiftLabel,
                            modifier = Modifier.size(10.5.sp.toDp())
                        )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .heightIn(min = 48.dp)
                .offset(y = if (pressed) 1.dp else 0.dp)
                .keySurface(container, KeyShape)
                .clip(KeyShape)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = null,
                    role = Role.Button,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        onAction(primaryAction)
                    },
                    onLongClick = {
                        secondaryAction?.let {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onAction(it)
                        }
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            when (val label = actionLabelMapper(primaryAction)) {
                is CalculatorKeyButtonActionLabel.Text ->
                    Text(
                        text = label.text,
                        color = keyColors.content,
                        maxLines = 1,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = modifier
                    )

                is CalculatorKeyButtonActionLabel.Icon ->
                    Icon(
                        label.icon,
                        label.description,
                        tint = keyColors.content,
                        modifier = Modifier.size(MaterialTheme.typography.labelLarge.fontSize.toDp())
                    )
            }
        }
    }
}

/**
 * Maps a key's primary [action] to its colors in the calculator color scheme.
 *
 * Purely a function of the action's type: adding a case to [CalculatorAction]
 * makes this `when` non-exhaustive until a color has been chosen for it.
 */
private fun CalculatorColors.colorsFor(action: CalculatorAction): KeyColors = when (action) {
    is InsertText.InsertNumber -> number
    is InsertText.InsertConstant -> number
    is CalculatorAction.InsertDecimalSymbol -> number
    is InsertText.InsertOperator -> operator
    is CalculatorAction.InsertMultiplicationSymbol -> operator
    is CalculatorAction.InsertDivisionSymbol -> operator
    is InsertText.InsertFunction -> function
    is InsertText.InsertVariable -> function
    is InsertText.PlainText -> function
    is CalculatorAction.StoreAsVariable -> function
    is CalculatorAction.ClearAll -> clear
    is CalculatorAction.DeleteChars -> clear
    is CalculatorAction.MoveCursor -> control
    is CalculatorAction.TraverseHistory -> control
    is CalculatorAction.DeleteCalculation -> control
    is CalculatorAction.SubmitCalculation -> operator
    is CalculatorAction.SwitchKeypad -> keypadSwitch
}

@Preview(name = "Keys – dark", widthDp = 500,  heightDp = 80)
@Composable
private fun CalculatorKeyDarkPreview() = KeyPreviewRow(darkTheme = true)

@Preview(name = "Keys – light", widthDp = 500, heightDp = 80)
@Composable
private fun CalculatorKeyLightPreview() = KeyPreviewRow(darkTheme = false)

@Composable
private fun KeyPreviewRow(darkTheme: Boolean) = QalculateTheme(darkTheme) {
    val c = CalculatorTheme.colors
    val actionLabelMapper = CalcActionLabelMapper(Settings.Default, keypads)
    Row(
        modifier = Modifier.background(c.panel).padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Key(
            primaryAction = CalculatorAction.InsertText.InsertNumber("7"),
            secondaryAction = CalculatorAction.InsertText.PlainText("CPLX"),
            actionLabelMapper = actionLabelMapper,
            onAction = {},
            modifier = Modifier.weight(1f)
        )
        Key(
            primaryAction = CalculatorAction.InsertMultiplicationSymbol,
            secondaryAction = CalculatorAction.InsertText.PlainText("►BIN"),
            actionLabelMapper = actionLabelMapper,
            onAction = {},
            modifier = Modifier.weight(1f)
        )
        Key(
            primaryAction = CalculatorAction.InsertText.InsertFunction("sin"),
            secondaryAction = null,
            actionLabelMapper = actionLabelMapper,
            onAction = {},
            modifier = Modifier.weight(1f)
        )
        Key(
            primaryAction = CalculatorAction.SubmitCalculation,
            secondaryAction = CalculatorAction.InsertText.PlainText("=,<,>"),
            actionLabelMapper = actionLabelMapper,
            onAction = {},
            modifier = Modifier.weight(1f)
        )
        Key(
            primaryAction = CalculatorAction.SwitchKeypad(0),
            secondaryAction = CalculatorAction.InsertText.PlainText("=,<,>"),
            actionLabelMapper = actionLabelMapper,
            onAction = {},
            modifier = Modifier.weight(1f)
        )
    }
}