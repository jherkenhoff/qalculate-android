package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jherkenhoff.qalculate.data.database.model.CalculationHistoryItem
import com.jherkenhoff.qalculate.domain.AutocompleteResult
import com.jherkenhoff.qalculate.model.AutocompleteItem
import com.jherkenhoff.qalculate.model.CalculatorAction
import com.jherkenhoff.qalculate.model.Settings
import com.jherkenhoff.qalculate.model.UndoState
import com.jherkenhoff.qalculate.ui.common.copyOnLongClick
import com.jherkenhoff.qalculate.ui.common.mathExpressionAnnotatedString
import com.jherkenhoff.qalculate.ui.common.mathExpressionPlainText
import com.jherkenhoff.qalculate.ui.theme.QalculateTheme
import kotlinx.coroutines.launch


@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel = viewModel(),
    isModalDrawerOpen: Boolean = false,
    openDrawer: () -> Unit = { },
    openSettings: () -> Unit = { }
) {
    CalculatorScreenContent(
        activeCalculationData = viewModel.activeCalculationData.collectAsStateWithLifecycle().value,
        isModalDrawerOpen = isModalDrawerOpen,
        calculationHistory = viewModel.calculationHistory.collectAsStateWithLifecycle().value,
        activeKeypadIndex = viewModel.activeKeypadIndex.collectAsStateWithLifecycle().value,
        settings = viewModel.settings.collectAsStateWithLifecycle().value,
        onSettingsChanged = viewModel::updateSettings,
        onAction = viewModel::handleAction,
        undoState = viewModel.undoState.collectAsStateWithLifecycle().value,
        onInputFieldValueChange = { viewModel.updateInput(it, true) },
        onDeleteCalculation = viewModel::deleteCalculation,
        onClearHistoryClick = viewModel::clearCalculationHistory,
        onMenuClick = openDrawer,
        onSettingsClick = openSettings,
        onAutocompleteClick = viewModel::acceptAutocomplete,
        onActiveKeypadIndexChanged = viewModel::setActiveKeypadIndex,
        onActiveCalculationChanged = viewModel::loadCalculationFromHistory
    )
}

fun Modifier.shrinkHeightAbsolute(shrinkPx: Int): Modifier = this.then(
    Modifier.layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        val height = (placeable.height - shrinkPx).coerceAtLeast(0)
        layout(placeable.width, height) {
            // Place at top; clip the bottom part
            placeable.place(0, 0)
        }
    }
)

@Composable
fun CalculatorScreenContent(
    activeCalculationData: ActiveCalculationData,
    isModalDrawerOpen: Boolean = false,
    activeKeypadIndex: Int,
    settings: Settings,
    onSettingsChanged : (Settings) -> Unit,
    calculationHistory: List<CalculationHistoryItem>,
    undoState: UndoState<TextFieldValue>,
    onAction: (CalculatorAction) -> Unit = { },
    onInputFieldValueChange: (TextFieldValue) -> Unit = { },
    onDeleteCalculation: (Long) -> Unit = { },
    onClearHistoryClick: () -> Unit = { },
    onAutocompleteClick: (AutocompleteItem) -> Unit = { },
    onMenuClick: () -> Unit = {  },
    onSettingsClick: () -> Unit = {  },
    onActiveKeypadIndexChanged: (Int) -> Unit = {},
    onActiveCalculationChanged: (Long) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val localDensity = LocalDensity.current
    val keypads = remember(settings) { keypads(settings) }
    val sheetState = rememberTopPanelState()

    val imeHeight = WindowInsets.ime.getBottom(localDensity)
    val imeFullyHidden = imeHeight == 0

    var keypadVisible by remember { mutableStateOf(true) }

    var autocompleteDismissed by remember { mutableStateOf(false) }
    if (activeCalculationData.autocompleteResult.relevantText.isEmpty()) {
        autocompleteDismissed = false
    }
    val internalAutocompleteResult = if (autocompleteDismissed) AutocompleteResult() else activeCalculationData.autocompleteResult

    CalculatorLayout(
        sheetState = sheetState,
        bottomInsetPx = WindowInsets.safeContent.getBottom(localDensity),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        display = {
            TopPanel(
                input = activeCalculationData.input,
                onInputChange = onInputFieldValueChange,
                angleUnit = "RAD",
                notation = "ENG",
                onMenuClick = onMenuClick,
                history = calculationHistory,
                enableImeInput = keypads[activeKeypadIndex].imeEnabled,
                onAngleUnitClick = { },
                onNotationClick = { },
                onHistoryClick = { scope.launch { sheetState.toggle() } },
                onClearHistoryClick = onClearHistoryClick,
                parsedExpression = { Text(mathExpressionAnnotatedString(activeCalculationData.parsed)) },
                result = {
                    AutoSizeText(
                        text = mathExpressionAnnotatedString(activeCalculationData.result),
                        alignment = Alignment.CenterEnd,
                        minTextSize = 14.sp,
                        maxTextSize = 40.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .copyOnLongClick(mathExpressionPlainText(activeCalculationData.result)),
                    )
                },
                sheetState = sheetState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = WindowInsets.safeContent.getTop(localDensity).toDp()
                    )
                    .padding(vertical = 6.dp, horizontal = 8.dp),
            )
        },
        keypad = {
            AnimatedContent(
                activeKeypadIndex,
                transitionSpec = {
                    val forward = targetState > initialState
                    slideInHorizontally(
                        initialOffsetX = { if (forward) it else -it },
                        animationSpec = tween(150, easing = FastOutSlowInEasing)
                    ) togetherWith
                    slideOutHorizontally(
                        targetOffsetX = { if (forward) -it else it },
                        animationSpec = tween(150, easing = FastOutSlowInEasing)
                    )
                }
            ) {
                Keypad(
                    keypads[it],
                    onAction = onAction,
                    keyVibration = settings.keyVibration,
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .padding(
                            bottom = WindowInsets.safeContent.getBottom(localDensity).toDp()
                        )
                )
            }
        },
    )
}


@Preview(name = "Dark Mode", showSystemUi = true, device = Devices.DEFAULT, uiMode = UI_MODE_NIGHT_YES)
@Preview(name = "Light Mode", showSystemUi = true, device = Devices.DEFAULT)
@Composable
private fun DefaultPreview() {
    var activeKeypadIndex by remember { mutableIntStateOf(0) }

    QalculateTheme() {
        CalculatorScreenContent(
            activeCalculationData = ActiveCalculationData(
                input = TextFieldValue("c"),
                parsed = "SpeedOfLight",
                result = "299.792 458 km/ms",
                autocompleteResult = AutocompleteResult(),
            ),
            calculationHistory = emptyList(),
            activeKeypadIndex = activeKeypadIndex,
            settings = Settings(),
            onSettingsChanged = {},
            undoState = UndoState<TextFieldValue>(),
            onActiveKeypadIndexChanged = { activeKeypadIndex = it }
        )
    }
}


@Preview(showSystemUi = true, device = Devices.DEFAULT)
@Composable
private fun SingleCalculationPreview() {
    var activeKeypadIndex by remember { mutableIntStateOf(0) }

    QalculateTheme() {
        CalculatorScreenContent(
            activeCalculationData = ActiveCalculationData(
                input = TextFieldValue("c"),
                parsed = "SpeedOfLight",
                result = "299.792 458 km/ms",
                autocompleteResult = AutocompleteResult(),
            ),
            activeKeypadIndex = activeKeypadIndex,
            calculationHistory = emptyList(),
            settings = Settings(),
            onSettingsChanged = {},
            undoState = UndoState<TextFieldValue>(),
            onActiveKeypadIndexChanged = { activeKeypadIndex = it }
        )
    }
}