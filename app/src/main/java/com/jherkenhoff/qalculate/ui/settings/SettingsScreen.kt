package com.jherkenhoff.qalculate.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jherkenhoff.qalculate.R
import com.jherkenhoff.qalculate.model.Settings
import com.jherkenhoff.qalculate.ui.common.SegmentedListItem


@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateUp: () -> Unit = {}
) {
    SettingsScreenContent(
        settings = viewModel.settings.collectAsStateWithLifecycle().value,
        onSettingChange = viewModel::updateSettings,
        onNavigateUp = onNavigateUp,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreenContent(
    settings: Settings,
    onSettingChange: (Settings) -> Unit = {},
    onNavigateUp: () -> Unit = {}
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                title = { Text("Settings")},
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.open_menu_content_description)
                        )
                    }

                },
                scrollBehavior = scrollBehavior
            )
        },
        modifier = Modifier.imePadding().nestedScroll(scrollBehavior.nestedScrollConnection),
    ) { innerPadding ->
        LazyColumn (
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
        ) {

            item {
                SettingsHeading("General")
            }

            item {
                SingleEnumSelectSettingsListItem<Settings.DecimalSeparator>(
                    "Decimal separator",
                    enumLabelMap = {
                        when (it) {
                            Settings.DecimalSeparator.DOT -> "Dot"
                            Settings.DecimalSeparator.COMMA -> "Comma"
                        }
                    },
                    currentSelection = settings.decimalSeparator,
                    onSelect = { onSettingChange(settings.copy(decimalSeparator = it)) },
                    top = true
                )
            }

            item {
                SingleEnumSelectSettingsListItem<Settings.MultiplicationSign>(
                    "Multiplication sign",
                    enumLabelMap = {
                        when (it) {
                            Settings.MultiplicationSign.DOT -> "Dot"
                            Settings.MultiplicationSign.X -> "Times"
                            Settings.MultiplicationSign.ASTERISK -> "Asterisk"
                            Settings.MultiplicationSign.ALTDOT -> "Alt. dot"
                        }
                    },
                    currentSelection = settings.multiplicationSign,
                    onSelect = { onSettingChange(settings.copy(multiplicationSign = it)) }
                )
            }

            item {
                SingleEnumSelectSettingsListItem<Settings.DivisionSign>(
                    "Division sign",
                    enumLabelMap = {
                        when (it) {
                            Settings.DivisionSign.DIVISION_SLASH -> "Division slash"
                            Settings.DivisionSign.SLASH -> "Slash"
                            Settings.DivisionSign.DIVISION -> "Division"
                        }
                    },
                    currentSelection = settings.divisionSign,
                    onSelect = { onSettingChange(settings.copy(divisionSign = it)) }
                )
            }

            item {
                SegmentedListItem(
                    headlineContent = { Text("Key vibration") },
                    supportingContent = { Text("Vibrate when calculator keys are pressed") },
                    trailingContent = {
                        Switch(
                            checked = settings.keyVibration,
                            onCheckedChange = { onSettingChange(settings.copy(keyVibration = it)) }
                        )
                    },
                    colors = ListItemDefaults.colors().copy(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    bottom = true
                )
            }

            item {
                SettingsHeading("Calculation")
            }

            item {
                SegmentedListItem(
                    headlineContent = { Text("Preserve structure") },
                    supportingContent = { Text("Preserve the input structure as much as possible") },
                    trailingContent = {
                        Switch(
                            checked = settings.preserveFormat,
                            onCheckedChange = {
                                onSettingChange(
                                    settings.copy(
                                        preserveFormat = it
                                    )
                                )
                            }
                        )
                    },
                    colors = ListItemDefaults.colors().copy(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    top = true,
                    bottom = true
                )
            }

            item {
                SettingsHeading("Output")
            }
            item {
                SegmentedListItem(
                    headlineContent = { Text("Digit grouping") },
                    trailingContent = {
                        Switch(
                            checked = settings.digitGrouping,
                            onCheckedChange = { onSettingChange(settings.copy(digitGrouping = it)) }
                        )
                    },
                    colors = ListItemDefaults.colors().copy(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    top = true
                )
            }
            item {
                SegmentedListItem(
                    headlineContent = { Text("Negative exponents") },
                    supportingContent = { Text("Print A${settings.getMultiplicationSignString()}B⁻¹ instead of A${settings.getDivisionSignString()}B") },
                    trailingContent = {
                        Switch(
                            checked = settings.negativeExponents,
                            onCheckedChange = {
                                onSettingChange(
                                    settings.copy(
                                        negativeExponents = it
                                    )
                                )
                            }
                        )
                    },
                    colors = ListItemDefaults.colors().copy(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
                )
            }

            item {
                SegmentedListItem(
                    headlineContent = { Text("Abbreviate names") },
                    supportingContent = { Text("Print m instead of meter")},
                    trailingContent = {
                        Switch(
                            checked = settings.abbreviateNames,
                            onCheckedChange = { onSettingChange(settings.copy(abbreviateNames = it)) }
                        )
                    },
                    colors = ListItemDefaults.colors().copy(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                )
            }

            item {
                SegmentedListItem(
                    headlineContent = { Text("Spacious output") },
                    supportingContent = { Text("Use more spaces to improve readability")},
                    trailingContent = {
                        Switch(
                            checked = settings.spaciousOutput,
                            onCheckedChange = { onSettingChange(settings.copy(spaciousOutput = it)) }
                        )
                    },
                    colors = ListItemDefaults.colors().copy(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                )
            }
            item {
                SegmentedListItem(
                    headlineContent = { Text("Allow prefix in denominator") },
                    supportingContent = { Text("Print km${settings.getDivisionSignString()}ms instead of Mm${settings.getDivisionSignString()}s")},
                    trailingContent = {
                        Switch(
                            checked = settings.useDenominatorPrefix,
                            onCheckedChange = { onSettingChange(settings.copy(useDenominatorPrefix = it)) }
                        )
                    },
                    colors = ListItemDefaults.colors().copy(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                )
            }
            item {
                SegmentedListItem(
                    headlineContent = { Text("Isolate units") },
                    supportingContent = { Text("Place units at the end of the result")},
                    trailingContent = {
                        Switch(
                            checked = settings.placeUnitsSeparately,
                            onCheckedChange = { onSettingChange(settings.copy(placeUnitsSeparately = it)) }
                        )
                    },
                    colors = ListItemDefaults.colors().copy(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                )
            }
            item {
                SingleEnumSelectSettingsListItem<Settings.ExpDisplay>(
                    "Exp display",
                    enumLabelMap = {
                        when (it) {
                            Settings.ExpDisplay.POWER_OF_10 -> "2.3${settings.getMultiplicationSignString()}10³"
                            Settings.ExpDisplay.LOWERCASE_E -> "2.3e3"
                            Settings.ExpDisplay.UPPERCASE_E -> "2.3E3"
                        }
                    },
                    currentSelection = settings.expDisplay,
                    onSelect = { onSettingChange(settings.copy(expDisplay = it)) },
                    bottom = true
                )
            }
            item {
                SingleEnumSelectSettingsListItem<Settings.IntervalDisplay>(
                    "Interval display",
                    enumLabelMap = {
                        when (it) {
                            Settings.IntervalDisplay.CONCISE -> "Concise"
                            Settings.IntervalDisplay.INTERVAL -> "Interval"
                            Settings.IntervalDisplay.PLUSMINUS -> "Plus minus"
                            Settings.IntervalDisplay.MIDPOINT -> "Midpoint"
                            Settings.IntervalDisplay.RELATIVE -> "Relative"
                            Settings.IntervalDisplay.SIGNIFICANT_DIGITS -> "Significant digits"
                        }
                    },
                    currentSelection = settings.intervalDisplay,
                    onSelect = { onSettingChange(settings.copy(intervalDisplay = it)) },
                    bottom = true
                )
            }
        }
    }
}

@Composable
fun SettingsHeading(
    text: String
) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.tertiary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 4.dp)
    )
}


@Preview
@Composable
private fun DefaultPreview() {
    SettingsScreenContent(Settings())
}
