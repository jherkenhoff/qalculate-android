package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jherkenhoff.qalculate.model.CalculatorAction
import com.jherkenhoff.qalculate.model.KeyColorSpec
import com.jherkenhoff.qalculate.model.CalculatorAction.InsertText
import com.jherkenhoff.qalculate.model.Settings
import com.jherkenhoff.qalculate.model.superscriptSymbol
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
    color: KeyColorSpec,
    actionLabelMapper: CalcActionLabelMapper,
    onAction: (CalculatorAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val keyColors = CalculatorTheme.colors.colorsFor(color)
    // Darken a little and move down 1dp while pressed
    val container = if (pressed) lerp(keyColors.container, Color.Black, 0.12f) else keyColors.container

    Column(
        modifier = modifier
    ) {
        Box(
            Modifier.fillMaxWidth().height(14.sp.toDp()),
            contentAlignment = Alignment.BottomCenter,
        ) {
            secondaryAction?.let {
                when (val label = actionLabelMapper(it)) {
                    is CalculatorKeyButtonActionLabel.Text ->
                        Text(
                            text = label.text,
                            color = CalculatorTheme.colors.shiftLabel,
                            maxLines = 1,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.5.sp, lineHeight = 14.sp),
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

/** Maps a key's [KeyColorSpec] to its colors in the calculator color scheme. */
private fun CalculatorColors.colorsFor(color: KeyColorSpec): KeyColors = when (color) {
    KeyColorSpec.PRIMARY -> keyPrimary
    KeyColorSpec.SECONDARY -> keySecondary
    KeyColorSpec.TERTIARY -> keyTertiary
    KeyColorSpec.DANGER -> keyDanger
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
            color = KeyColorSpec.PRIMARY,
            actionLabelMapper = actionLabelMapper,
            onAction = {},
            modifier = Modifier.weight(1f)
        )
        Key(
            primaryAction = CalculatorAction.InsertMultiplicationSymbol,
            secondaryAction = CalculatorAction.InsertText.InsertOperator(superscriptSymbol("x", "■"), "^"),
            color = KeyColorSpec.SECONDARY,
            actionLabelMapper = actionLabelMapper,
            onAction = {},
            modifier = Modifier.weight(1f)
        )
        Key(
            primaryAction = CalculatorAction.InsertText.InsertFunction("sin"),
            secondaryAction = null,
            color = KeyColorSpec.TERTIARY,
            actionLabelMapper = actionLabelMapper,
            onAction = {},
            modifier = Modifier.weight(1f)
        )
        Key(
            primaryAction = CalculatorAction.SubmitCalculation,
            secondaryAction = CalculatorAction.InsertText.PlainText("=,<,>"),
            color = KeyColorSpec.SECONDARY,
            actionLabelMapper = actionLabelMapper,
            onAction = {},
            modifier = Modifier.weight(1f)
        )
        Key(
            primaryAction = CalculatorAction.SwitchKeypad(0),
            secondaryAction = CalculatorAction.InsertText.PlainText("=,<,>"),
            color = KeyColorSpec.TERTIARY,
            actionLabelMapper = actionLabelMapper,
            onAction = {},
            modifier = Modifier.weight(1f)
        )
    }
}