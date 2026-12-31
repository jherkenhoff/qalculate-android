package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jherkenhoff.qalculate.R
import com.jherkenhoff.qalculate.data.database.model.CalculationHistoryItem
import com.jherkenhoff.qalculate.domain.AutocompleteResult
import com.jherkenhoff.qalculate.model.AutocompleteItem
import com.jherkenhoff.qalculate.model.CalculatorAction
import com.jherkenhoff.qalculate.model.SelectionMenuType
import com.jherkenhoff.qalculate.model.Settings
import com.jherkenhoff.qalculate.model.UndoState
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
        catalogItems = viewModel.catalogItems.collectAsStateWithLifecycle().value,
        undoState = viewModel.undoState.collectAsStateWithLifecycle().value,
        onInputFieldValueChange = { viewModel.updateInput(it, true) },
        onDeleteCalculation = viewModel::deleteCalculation,
        onRestoreCalculation = viewModel::restoreCalculation,
        onUndo = viewModel::undo,
        onClearHistoryClick = viewModel::clearCalculationHistory,
        onMenuClick = openDrawer,
        onSettingsClick = openSettings,
        onAutocompleteClick = viewModel::acceptAutocomplete,
        onActiveKeypadIndexChanged = viewModel::setActiveKeypadIndex,
        onActiveCalculationChanged = viewModel::loadCalculationFromHistory
    )
}

@Composable
fun CalculatorScreenContent(
    activeCalculationData: ActiveCalculationData,
    isModalDrawerOpen: Boolean = false,
    activeKeypadIndex: Int,
    settings: Settings,
    onSettingsChanged : (Settings) -> Unit,
    calculationHistory: List<CalculationHistoryItem>,
    undoState: UndoState<TextFieldValue>,
    catalogItems: List<CatalogItem> = emptyList(),
    onAction: (CalculatorAction) -> Unit = { },
    onInputFieldValueChange: (TextFieldValue) -> Unit = { },
    onDeleteCalculation: (Long) -> Unit = { },
    onRestoreCalculation: (CalculationHistoryItem) -> Unit = { },
    onUndo: () -> Unit = { },
    onClearHistoryClick: () -> Unit = { },
    onAutocompleteClick: (AutocompleteItem) -> Unit = { },
    onMenuClick: () -> Unit = {  },
    onSettingsClick: () -> Unit = {  },
    onActiveKeypadIndexChanged: (Int) -> Unit = {},
    onActiveCalculationChanged: (Long) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val localDensity = LocalDensity.current
    val snackbarHostState = remember { SnackbarHostState() }
    val keypads = remember(settings) { keypads(settings) }
    val sheetState = rememberTopPanelState()

    val imeHeight = WindowInsets.ime.getBottom(localDensity)
    val imeFullyHidden = imeHeight == 0

    var keypadVisible by remember { mutableStateOf(true) }

    // The category the catalog was opened with, null while it is closed
    var catalogCategory by remember { mutableStateOf<CatalogCategory?>(null) }

    var autocompleteDismissed by remember { mutableStateOf(false) }
    if (activeCalculationData.autocompleteResult.relevantText.isEmpty()) {
        autocompleteDismissed = false
    }
    val internalAutocompleteResult = if (autocompleteDismissed) AutocompleteResult() else activeCalculationData.autocompleteResult
    val historyEntryDeletedMessage = stringResource(R.string.history_entry_deleted)
    val historyLoadedMessage = stringResource(R.string.history_loaded)
    val undoLabel = stringResource(R.string.undo)

    Box(modifier = Modifier.fillMaxSize()) {
    CalculatorLayout(
        sheetState = sheetState,
        bottomInsetPx = WindowInsets.safeContent.getBottom(localDensity),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        topPanel = {
            TopPanel(
                input = activeCalculationData.input,
                onInputChange = onInputFieldValueChange,
                angleUnit = settings.angleUnit,
                notation = settings.numericalDisplayMode,
                onMenuClick = onMenuClick,
                history = calculationHistory,
                enableImeInput = keypads[activeKeypadIndex].imeEnabled,
                onAngleUnitSelected = { unit -> onSettingsChanged(settings.copy(angleUnit = unit)) },
                onNumericalDisplayModeSelected = { mode -> onSettingsChanged(settings.copy(numericalDisplayMode = mode)) },
                onHistoryClick = { scope.launch { sheetState.toggle() } },
                onClearHistoryClick = onClearHistoryClick,
                onHistoryItemClicked = { item ->
                    val replacedDraft = activeCalculationData.input.text.isNotEmpty()
                    // Load kicks off in its own coroutine, so the collapse runs concurrently
                    onActiveCalculationChanged(item.id)
                    scope.launch {
                        sheetState.collapse()
                        // Only offer undo when we actually replaced a non-empty draft. By the
                        // time the collapse animation has finished, the load's undo snapshot
                        // is guaranteed to be registered.
                        if (replacedDraft) {
                            val result = snackbarHostState.showSnackbar(
                                message = historyLoadedMessage,
                                actionLabel = undoLabel,
                                duration = SnackbarDuration.Short,
                            )
                            if (result == SnackbarResult.ActionPerformed) {
                                onUndo()
                            }
                        }
                    }
                },
                onHistoryItemDeleted = { item ->
                    scope.launch {
                        onDeleteCalculation(item.id)
                        val result = snackbarHostState.showSnackbar(
                            message = historyEntryDeletedMessage,
                            actionLabel = undoLabel,
                            duration = SnackbarDuration.Short,
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            onRestoreCalculation(item)
                        }
                    }
                },
                parsedExpression = activeCalculationData.parsed,
                resultExpression = activeCalculationData.result,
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
                    onAction = { action ->
                        when (action) {
                            is CalculatorAction.OpenCatalog -> catalogCategory = CatalogCategory.ALL
                            is CalculatorAction.OpenSelectionMenu -> {
                                val category = action.type.catalogCategory()
                                if (category != null) catalogCategory = category else onAction(action)
                            }
                            else -> onAction(action)
                        }
                    },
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

    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.align(Alignment.BottomCenter),
    ) { data ->
        Snackbar(snackbarData = data)
    }
    }

    catalogCategory?.let {
        CatalogBottomSheet(
            items = catalogItems,
            initialCategory = it,
            onDismissRequest = { catalogCategory = null },
            onItemClick = { item ->
                val input = activeCalculationData.input
                val start = input.selection.start.coerceIn(0, input.text.length)
                val text = input.text
                onInputFieldValueChange(
                    TextFieldValue(
                        text = text.substring(0, start) + item.name + text.substring(start),
                        selection = TextRange(start + item.name.length),
                    )
                )
                catalogCategory = null
            },
        )
    }
}

private fun SelectionMenuType.catalogCategory(): CatalogCategory? = when (this) {
    SelectionMenuType.CONSTANTS -> CatalogCategory.CONSTANT
    SelectionMenuType.VARIABLES -> CatalogCategory.VARIABLE
    SelectionMenuType.UNITS -> CatalogCategory.UNIT
    SelectionMenuType.FUNCTIONS -> CatalogCategory.FUNCTION
    SelectionMenuType.KEY_LAYOUTS -> null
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