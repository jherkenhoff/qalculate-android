package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jherkenhoff.qalculate.model.Settings
import com.jherkenhoff.qalculate.ui.common.SingleEnumSelectDialog

@Composable
fun CalculatorChips(
    settings: Settings,
    modifier: Modifier = Modifier,
    onSettingsChanged: (Settings) -> Unit = {},
) {

    var angleUnitDialogOpen by remember { mutableStateOf(false) }
    var approximationModeDialogOpen by remember { mutableStateOf(false) }
    var numericalDisplayModeDialogOpen by remember { mutableStateOf(false) }
    var numberFractionFormatDialogOpen by remember { mutableStateOf(false) }

    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Chip(
            text =when (settings.angleUnit) {
                Settings.AngleUnit.DEGREES -> "DEG"
                Settings.AngleUnit.RADIANS -> "RAD"
                Settings.AngleUnit.GRADIANS -> "GRA"
            },
            onClick = { angleUnitDialogOpen = true }
        )
        Chip(
            text =
                when (settings.numericalDisplayMode) {
                    Settings.NumericalDisplayMode.NORMAL -> "NORM"
                    Settings.NumericalDisplayMode.SCIENTIFIC -> "SCI"
                    Settings.NumericalDisplayMode.ENGINEERING -> "ENG"
                },
            onClick = { numericalDisplayModeDialogOpen = true }
        )
        Chip(
            text =
                when (settings.numberFractionFormat) {
                    Settings.NumberFractionFormat.FRACTION_DECIMAL -> "0.00"
                    Settings.NumberFractionFormat.FRACTION_DECIMAL_EXACT -> "0.00"
                    Settings.NumberFractionFormat.FRACTION_FRACTIONAL -> "1/2"
                    Settings.NumberFractionFormat.FRACTION_COMBINED -> "1+1/2"
                    Settings.NumberFractionFormat.FRACTION_PERCENT -> "%"
                    Settings.NumberFractionFormat.FRACTION_PERMILLE -> "‰"
                    Settings.NumberFractionFormat.FRACTION_PERMYRIAD -> "‱"
                },
            onClick = { numberFractionFormatDialogOpen = true }
        )
        Chip(
            text = when (settings.approximationMode) {
                Settings.ApproximationMode.EXACT -> "EXACT"
                Settings.ApproximationMode.TRY_EXACT -> "EXACT"
                Settings.ApproximationMode.APPROXIMATE -> "APPROX"
            },
            onClick = { approximationModeDialogOpen = true },
            highlight = true
        )
    }


    if (angleUnitDialogOpen) {
        SingleEnumSelectDialog<Settings.AngleUnit>(
            "Angle unit",
            enumLabelMap = { when (it) {
                Settings.AngleUnit.DEGREES -> "Degrees"
                Settings.AngleUnit.RADIANS -> "Radians"
                Settings.AngleUnit.GRADIANS -> "Gradians"
            }},
            currentSelection = settings.angleUnit,
            onSelect = { onSettingsChanged(settings.copy(angleUnit = it)) },
            onDismissRequest = { angleUnitDialogOpen = false }
        )
    }

    if (approximationModeDialogOpen) {
        SingleEnumSelectDialog<Settings.ApproximationMode>(
            "Approximation mode",
            enumLabelMap = { when (it) {
                Settings.ApproximationMode.EXACT -> "Always exact"
                Settings.ApproximationMode.TRY_EXACT -> "Try exact"
                Settings.ApproximationMode.APPROXIMATE -> "Approximate"
            }},
            currentSelection = settings.approximationMode,
            onSelect = { onSettingsChanged(settings.copy(approximationMode = it)) },
            onDismissRequest = { approximationModeDialogOpen = false }
        )
    }

    if (numericalDisplayModeDialogOpen) {
        SingleEnumSelectDialog<Settings.NumericalDisplayMode>(
            "Numerical display",
            enumLabelMap = { when (it) {
                Settings.NumericalDisplayMode.NORMAL -> "Normal"
                Settings.NumericalDisplayMode.SCIENTIFIC -> "Scientific"
                Settings.NumericalDisplayMode.ENGINEERING -> "Engineering"
            }},
            currentSelection = settings.numericalDisplayMode,
            onSelect = { onSettingsChanged(settings.copy(numericalDisplayMode = it)) },
            onDismissRequest = { numericalDisplayModeDialogOpen = false }
        )
    }

    if (numberFractionFormatDialogOpen) {
        SingleEnumSelectDialog<Settings.NumberFractionFormat>(
            "Number fraction format",
            enumLabelMap = { when (it) {
                Settings.NumberFractionFormat.FRACTION_DECIMAL -> "Decimal"
                Settings.NumberFractionFormat.FRACTION_DECIMAL_EXACT -> "Decimal exact"
                Settings.NumberFractionFormat.FRACTION_FRACTIONAL -> "Fractional"
                Settings.NumberFractionFormat.FRACTION_COMBINED -> "Combined"
                Settings.NumberFractionFormat.FRACTION_PERCENT -> "Percent"
                Settings.NumberFractionFormat.FRACTION_PERMILLE -> "Permille"
                Settings.NumberFractionFormat.FRACTION_PERMYRIAD -> "Permyriad"
            }},
            currentSelection = settings.numberFractionFormat,
            onSelect = { onSettingsChanged(settings.copy(numberFractionFormat = it)) },
            onDismissRequest = { numberFractionFormatDialogOpen = false }
        )
    }
}

@Composable
fun Chip(
    text: String,
    onClick: () -> Unit = {},
    highlight: Boolean = false
) {
    Surface(
        color = if (highlight) MaterialTheme.colorScheme.tertiary else Color.Transparent,
        border = if (highlight) null else BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.height(28.dp),
        onClick = onClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Text(text, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
@Preview(showBackground = true)
private fun DefaultPreview() {
    CalculatorChips(
        settings = Settings(),
        onSettingsChanged = {}
    )
}