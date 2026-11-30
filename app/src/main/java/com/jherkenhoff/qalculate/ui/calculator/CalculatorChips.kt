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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jherkenhoff.qalculate.R
import com.jherkenhoff.qalculate.model.UserPreferences
import com.jherkenhoff.qalculate.ui.common.SingleEnumSelectDialog

@Composable
fun CalculatorChips(
    userPreferences: UserPreferences,
    modifier: Modifier = Modifier,
    onUserPreferencesChanged: (UserPreferences) -> Unit = {},
) {

    var angleUnitDialogOpen by remember { mutableStateOf(false) }
    var approximationModeDialogOpen by remember { mutableStateOf(false) }
    var numericalDisplayModeDialogOpen by remember { mutableStateOf(false) }
    var numberFractionFormatDialogOpen by remember { mutableStateOf(false) }

    val angleUnitTitle = stringResource(R.string.chip_angle_unit)
    val degreesLabel = stringResource(R.string.chip_degrees)
    val radiansLabel = stringResource(R.string.chip_radians)
    val gradiansLabel = stringResource(R.string.chip_gradians)
    val approximationTitle = stringResource(R.string.chip_approximation_mode)
    val alwaysExactLabel = stringResource(R.string.chip_always_exact)
    val tryExactLabel = stringResource(R.string.chip_try_exact)
    val approximateLabel = stringResource(R.string.chip_approximate)
    val numericalDisplayTitle = stringResource(R.string.chip_numerical_display)
    val normalLabel = stringResource(R.string.chip_normal)
    val scientificLabel = stringResource(R.string.chip_scientific)
    val engineeringLabel = stringResource(R.string.chip_engineering)
    val fractionFormatTitle = stringResource(R.string.chip_fraction_format)
    val decimalLabel = stringResource(R.string.chip_decimal)
    val decimalExactLabel = stringResource(R.string.chip_decimal_exact)
    val fractionalLabel = stringResource(R.string.chip_fractional)
    val combinedLabel = stringResource(R.string.chip_combined)
    val percentLabel = stringResource(R.string.chip_percent)
    val permilleLabel = stringResource(R.string.chip_permille)
    val permyriadLabel = stringResource(R.string.chip_permyriad)

    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Chip(
            text =when (userPreferences.angleUnit) {
                UserPreferences.AngleUnit.DEGREES -> "DEG"
                UserPreferences.AngleUnit.RADIANS -> "RAD"
                UserPreferences.AngleUnit.GRADIANS -> "GRA"
            },
            onClick = { angleUnitDialogOpen = true }
        )
        Chip(
            text =
                when (userPreferences.numericalDisplayMode) {
                    UserPreferences.NumericalDisplayMode.NORMAL -> "NORM"
                    UserPreferences.NumericalDisplayMode.SCIENTIFIC -> "SCI"
                    UserPreferences.NumericalDisplayMode.ENGINEERING -> "ENG"
                },
            onClick = { numericalDisplayModeDialogOpen = true }
        )
        Chip(
            text =
                when (userPreferences.numberFractionFormat) {
                    UserPreferences.NumberFractionFormat.FRACTION_DECIMAL -> "0.00"
                    UserPreferences.NumberFractionFormat.FRACTION_DECIMAL_EXACT -> "0.00"
                    UserPreferences.NumberFractionFormat.FRACTION_FRACTIONAL -> "1/2"
                    UserPreferences.NumberFractionFormat.FRACTION_COMBINED -> "1+1/2"
                    UserPreferences.NumberFractionFormat.FRACTION_PERCENT -> "%"
                    UserPreferences.NumberFractionFormat.FRACTION_PERMILLE -> "‰"
                    UserPreferences.NumberFractionFormat.FRACTION_PERMYRIAD -> "‱"
                },
            onClick = { numberFractionFormatDialogOpen = true }
        )
        Chip(
            text = when (userPreferences.approximationMode) {
                UserPreferences.ApproximationMode.EXACT -> "EXACT"
                UserPreferences.ApproximationMode.TRY_EXACT -> "EXACT"
                UserPreferences.ApproximationMode.APPROXIMATE -> "APPROX"
            },
            onClick = { approximationModeDialogOpen = true },
            highlight = true
        )
    }


    if (angleUnitDialogOpen) {
        SingleEnumSelectDialog<UserPreferences.AngleUnit>(
            angleUnitTitle,
            enumLabelMap = { when (it) {
                UserPreferences.AngleUnit.DEGREES -> degreesLabel
                UserPreferences.AngleUnit.RADIANS -> radiansLabel
                UserPreferences.AngleUnit.GRADIANS -> gradiansLabel
            }},
            currentSelection = userPreferences.angleUnit,
            onSelect = { onUserPreferencesChanged(userPreferences.copy(angleUnit = it)) },
            onDismissRequest = { angleUnitDialogOpen = false }
        )
    }

    if (approximationModeDialogOpen) {
        SingleEnumSelectDialog<UserPreferences.ApproximationMode>(
            approximationTitle,
            enumLabelMap = { when (it) {
                UserPreferences.ApproximationMode.EXACT -> alwaysExactLabel
                UserPreferences.ApproximationMode.TRY_EXACT -> tryExactLabel
                UserPreferences.ApproximationMode.APPROXIMATE -> approximateLabel
            }},
            currentSelection = userPreferences.approximationMode,
            onSelect = { onUserPreferencesChanged(userPreferences.copy(approximationMode = it)) },
            onDismissRequest = { approximationModeDialogOpen = false }
        )
    }

    if (numericalDisplayModeDialogOpen) {
        SingleEnumSelectDialog<UserPreferences.NumericalDisplayMode>(
            numericalDisplayTitle,
            enumLabelMap = { when (it) {
                UserPreferences.NumericalDisplayMode.NORMAL -> normalLabel
                UserPreferences.NumericalDisplayMode.SCIENTIFIC -> scientificLabel
                UserPreferences.NumericalDisplayMode.ENGINEERING -> engineeringLabel
            }},
            currentSelection = userPreferences.numericalDisplayMode,
            onSelect = { onUserPreferencesChanged(userPreferences.copy(numericalDisplayMode = it)) },
            onDismissRequest = { numericalDisplayModeDialogOpen = false }
        )
    }

    if (numberFractionFormatDialogOpen) {
        SingleEnumSelectDialog<UserPreferences.NumberFractionFormat>(
            fractionFormatTitle,
            enumLabelMap = { when (it) {
                UserPreferences.NumberFractionFormat.FRACTION_DECIMAL -> decimalLabel
                UserPreferences.NumberFractionFormat.FRACTION_DECIMAL_EXACT -> decimalExactLabel
                UserPreferences.NumberFractionFormat.FRACTION_FRACTIONAL -> fractionalLabel
                UserPreferences.NumberFractionFormat.FRACTION_COMBINED -> combinedLabel
                UserPreferences.NumberFractionFormat.FRACTION_PERCENT -> percentLabel
                UserPreferences.NumberFractionFormat.FRACTION_PERMILLE -> permilleLabel
                UserPreferences.NumberFractionFormat.FRACTION_PERMYRIAD -> permyriadLabel
            }},
            currentSelection = userPreferences.numberFractionFormat,
            onSelect = { onUserPreferencesChanged(userPreferences.copy(numberFractionFormat = it)) },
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
        userPreferences = UserPreferences(),
        onUserPreferencesChanged = {}
    )
}