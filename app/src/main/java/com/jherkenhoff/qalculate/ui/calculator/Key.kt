package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jherkenhoff.qalculate.R
import com.jherkenhoff.qalculate.model.CalculatorAction
import com.jherkenhoff.qalculate.model.KeySpec
import com.jherkenhoff.qalculate.model.SelectionMenuType
import com.jherkenhoff.qalculate.ui.theme.CalculatorColors
import com.jherkenhoff.qalculate.ui.theme.CalculatorTheme
import com.jherkenhoff.qalculate.ui.theme.KeyColors
import com.jherkenhoff.qalculate.ui.theme.QalculateTheme

private val KeyShape = RoundedCornerShape(9.dp)

/**
 * One calculator key with its shift function printed above it.
 */
@Composable
fun Key(
    keySpec: KeySpec,
    onAction: (CalculatorAction) -> Unit,
    modifier: Modifier = Modifier,
    keyVibration: Boolean = true,
) {
    val haptics = LocalHapticFeedback.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        SecondaryKeyLabel(
            keySpec.secondaryLabel,
            colors = CalculatorTheme.colors.secondaryLabelColor(keySpec.secondaryAction),
        )
        PrimaryKeyButton(
            keySpec.primaryLabel,
            keySpec.color,
            onClick = {
                if (keyVibration) haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                onAction(keySpec.primaryAction)
            },
            onLongClick = {
                keySpec.secondaryAction?.let {
                    if (keyVibration) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onAction(it)
                }
            },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PrimaryKeyButton(
    label: KeySpec.Label,
    colorSpec: KeySpec.KeyColor,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val keyColors = CalculatorTheme.colors.keyColor(colorSpec)
    // Darken a little and move down 1dp while pressed
    val container = if (pressed) lerp(keyColors.container, Color.Black, 0.12f) else keyColors.container

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .offset(y = if (pressed) 1.dp else 0.dp)
            .background(container, KeyShape)
            //.keySurface(container, KeyShape)
            .border(1.dp, CalculatorTheme.colors.keyOutline, KeyShape)
            .innerShadow(
                KeyShape,
                shadow = Shadow(
                    radius = 2.dp,
                    spread = -0.dp,
                    color = CalculatorTheme.colors.bevelHighlight.copy(alpha = 0.2f),
                    offset = DpOffset(x = 0.dp, 2.dp)
                )
            )
            .innerShadow(
                KeyShape,
                shadow = Shadow(
                    radius = 2.dp,
                    spread = -0.dp,
                    color = CalculatorTheme.colors.bevelShadow.copy(alpha = 0.2f),
                    offset = DpOffset(x = 0.dp, -2.dp)
                )
            )
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        when (label) {
            is KeySpec.Label.Text ->
                Text(
                    text = label.text,
                    color = keyColors.content,
                    maxLines = 1,
                    style = MaterialTheme.typography.labelLarge,
                )

            is KeySpec.Label.Icon ->
                Icon(
                    imageVector = label.icon,
                    label.description,
                    tint = keyColors.content,
                    modifier = Modifier.size(MaterialTheme.typography.labelLarge.fontSize.toDp())
                )
        }
    }
}

@Composable
private fun SecondaryKeyLabel(
    label: KeySpec.Label?,
    colors: KeyColors,
) {
    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier.height(14.sp.toDp())
    ) {
        label?.let {
            Box(
                modifier = Modifier.background(colors.container, RoundedCornerShape(100f)).padding(horizontal = 4.dp)
            ) {
                when (it) {
                    is KeySpec.Label.Text ->
                        Text(
                            text = it.text,
                            color = colors.content,
                            maxLines = 1,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.5.sp, lineHeight = 14.sp),
                        )

                    is KeySpec.Label.Icon ->
                        Icon(
                            imageVector = it.icon,
                            it.description,
                            tint = colors.content,
                            modifier = Modifier.size(10.5.sp.toDp())
                        )
                }
            }
        }
    }
}

/** Maps a key's [KeySpec.KeyColor] to its colors in the calculator color scheme. */
private fun CalculatorColors.keyColor(color: KeySpec.KeyColor): KeyColors = when (color) {
    KeySpec.KeyColor.PRIMARY -> keyPrimary
    KeySpec.KeyColor.SECONDARY -> keySecondary
    KeySpec.KeyColor.TERTIARY -> keyTertiary
    KeySpec.KeyColor.DANGER -> keyDanger
}

private fun CalculatorColors.secondaryLabelColor(action: CalculatorAction?): KeyColors = when (action) {
    is CalculatorAction.OpenSelectionMenu -> secondaryLabelMenu
    else -> secondaryLabelDefault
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
    Row(
        modifier = Modifier.background(c.panel).padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Key(
            KeySpec(
                primaryAction = CalculatorAction.Input.InsertText.number("7"),
                primaryLabel = KeySpec.Label.Text("7"),
                secondaryAction = CalculatorAction.Input.InsertText.plain("CPLX"),
                secondaryLabel = KeySpec.Label.Text("CPLX"),
                color = KeySpec.KeyColor.PRIMARY
            ),
            onAction = {},
            modifier = Modifier.weight(1f)
        )
        Key(
            KeySpec(
                primaryAction = CalculatorAction.Input.InsertText.operator("×"),
                primaryLabel = KeySpec.Label.Text("×"),
                secondaryAction = CalculatorAction.Input.InsertText.operator("^"),
                secondaryLabel = KeySpec.Label.Text("x^y"),
                color = KeySpec.KeyColor.SECONDARY
            ),
            onAction = {},
            modifier = Modifier.weight(1f)
        )
        Key(
            KeySpec(
                primaryAction = CalculatorAction.Input.InsertText.function("sin"),
                primaryLabel = KeySpec.Label.Text("sin"),
                secondaryAction = null,
                color = KeySpec.KeyColor.TERTIARY
            ),
            onAction = {},
            modifier = Modifier.weight(1f)
        )
        Key(
            KeySpec(
                primaryAction = CalculatorAction.SubmitCalculation,
                primaryLabel = KeySpec.Label.Icon(ImageVector.vectorResource(R.drawable.ic_nth_root), "Submit"),
                secondaryAction = CalculatorAction.Input.InsertText.plain("=,<,>"),
                secondaryLabel = KeySpec.Label.Text("=,<,>"),
                color = KeySpec.KeyColor.SECONDARY
            ),
            onAction = {},
            modifier = Modifier.weight(1f)
        )
        Key(
            KeySpec(
                primaryAction = CalculatorAction.SwitchKeypad(0),
                primaryLabel = KeySpec.Label.Icon(ImageVector.vectorResource(R.drawable.ic_power), "Switch keypad"),
                secondaryAction = CalculatorAction.OpenSelectionMenu(SelectionMenuType.KEY_LAYOUTS),
                secondaryLabel = KeySpec.Label.Text("LAYOUT"),
                color = KeySpec.KeyColor.TERTIARY
            ),
            onAction = {},
            modifier = Modifier.weight(1f)
        )
    }
}
