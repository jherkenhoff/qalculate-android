package com.jherkenhoff.qalculate.ui.calculator

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jherkenhoff.qalculate.domain.AutocompleteResult
import com.jherkenhoff.qalculate.model.AutocompleteItem
import com.jherkenhoff.qalculate.model.CalculatorAction
import com.jherkenhoff.qalculate.model.UndoState
import com.jherkenhoff.qalculate.model.Settings
import com.jherkenhoff.qalculate.ui.PreviewData
import com.jherkenhoff.qalculate.ui.common.CalcActionLabelMapper
import com.jherkenhoff.qalculate.ui.common.mathExpressionAnnotatedString
import com.jherkenhoff.qalculate.ui.theme.QalculateTheme
import kotlinx.coroutines.launch


@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel = viewModel(),
    isModalDrawerOpen: Boolean = false,
    openDrawer: () -> Unit = { },
    openSettings: () -> Unit = { }
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.persistActiveCalculation()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    CalculatorScreenContent(
        activeCalculationData = viewModel.activeCalculationData.collectAsStateWithLifecycle().value,
        isModalDrawerOpen = isModalDrawerOpen,
        calculationListData = viewModel.calculationListData.collectAsStateWithLifecycle().value,
        activeKeypadIndex = viewModel.activeKeypadIndex.collectAsStateWithLifecycle().value,
        settings = viewModel.settings.collectAsStateWithLifecycle().value,
        onSettingsChanged = viewModel::updateSettings,
        onAction = viewModel::handleAction,
        undoState = viewModel.undoState.collectAsStateWithLifecycle().value,
        onInputFieldValueChange = { viewModel.updateInput(it, true) },
        onDeleteCalculation = viewModel::deleteCalculation,
        onMenuClick = openDrawer,
        onSettingsClick = openSettings,
        onAutocompleteClick = viewModel::acceptAutocomplete,
        onActiveKeypadIndexChanged = viewModel::setActiveKeypadIndex,
        onActiveCalculationChanged = viewModel::changeActiveCalculation,
        onCalculationReorder = viewModel::reorderCalculation,
        onCalculationReorderFinished = viewModel::persistCalculationOrder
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

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class,
    ExperimentalSharedTransitionApi::class, ExperimentalLayoutApi::class
)
@Composable
fun CalculatorScreenContent(
    activeCalculationData: ActiveCalculationData,
    isModalDrawerOpen: Boolean = false,
    activeKeypadIndex: Int,
    settings: Settings,
    onSettingsChanged : (Settings) -> Unit,
    calculationListData: CalculationListData,
    undoState: UndoState<TextFieldValue>,
    onAction: (CalculatorAction) -> Unit = { },
    onInputFieldValueChange: (TextFieldValue) -> Unit = { },
    onDeleteCalculation: (Long) -> Unit = { },
    onAutocompleteClick: (AutocompleteItem) -> Unit = { },
    onMenuClick: () -> Unit = {  },
    onSettingsClick: () -> Unit = {  },
    onActiveKeypadIndexChanged: (Int) -> Unit = {},
    onActiveCalculationChanged: (Long) -> Unit = {},
    onCalculationReorder: (Int, Int) -> Unit = {_, _, ->},
    onCalculationReorderFinished: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val localDensity = LocalDensity.current

    val imeHeight = WindowInsets.ime.getBottom(localDensity)
    val imeFullyHidden = imeHeight == 0

    var keypadVisible by remember { mutableStateOf(true) }

    var autocompleteDismissed by remember { mutableStateOf(false) }
    if (activeCalculationData.autocompleteResult.relevantText.isEmpty()) {
        autocompleteDismissed = false
    }
    val internalAutocompleteResult = if (autocompleteDismissed) AutocompleteResult() else activeCalculationData.autocompleteResult

    val calculationListState = rememberCalculationListState()

    val calcActionLabelMapper = remember(settings) { CalcActionLabelMapper(settings) }

    LaunchedEffect(activeCalculationData.id) {
        calculationListState.animateScrollToActiveCalculation()
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 8.dp)
    ) {
        /*
        CalculationList(
            calculationListData = calculationListData,
            calculationListState = calculationListState,
            isModalDrawerOpen = isModalDrawerOpen,
            activeCalculationInput = activeCalculationData.input,
            activeCalculationParsed = activeCalculationData.parsed,
            activeCalculationResult = activeCalculationData.result,
            interceptKeyboard = !keypads[activeKeypadIndex].imeEnabled,
            settings = settings,
            onSettingsChanged = onSettingsChanged,
            onActiveCalculationChanged = onActiveCalculationChanged,
            onActiveCalculationInputChange = onInputFieldValueChange,
            onCalculationDragged = onCalculationReorder,
            onCalculationDragStopped = onCalculationReorderFinished,
            onAction = onAction,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 6.dp)
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to Color.White,
                            1f to Color.Transparent,
                            startY = size.height - 40,
                            endY = size.height
                        ), blendMode = BlendMode.DstIn
                    )
                },
        )
        */
        CalculatorDisplay(
            input = activeCalculationData.input,
            onInputChange = onInputFieldValueChange,
            angleUnit = "RAD",
            notation = "ENG",
            onMenuClick = onMenuClick,
            onAngleUnitClick = { },
            onNotationClick = { },
            onHistoryClick = { },
            parsedExpression = { Text(mathExpressionAnnotatedString(activeCalculationData.parsed)) },
            result = {
                AutoSizeText(
                    text = mathExpressionAnnotatedString(activeCalculationData.result),
                    alignment = Alignment.CenterEnd,
                    minTextSize = 14.sp,
                    maxTextSize = 40.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(
                    top = WindowInsets.safeContent.getTop(localDensity).toDp()
                )
                .padding(vertical = 6.dp),
        )
        Keypad(
            keypads[activeKeypadIndex].sections,
            calcActionLabelMapper,
            onKeyAction = onAction,
            modifier = Modifier
                .padding(
                    bottom = WindowInsets.safeContent.getBottom(localDensity).toDp()
                )
        )
    }
}


@Preview(name = "Light Mode", showSystemUi = true, device = Devices.DEFAULT)
@Preview(name = "Dark Mode", showSystemUi = true, device = Devices.DEFAULT, uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun DefaultPreview() {
    var activeKeypadIndex by remember { mutableIntStateOf(0) }

    QalculateTheme() {
        CalculatorScreenContent(
            activeCalculationData = ActiveCalculationData(
                id = 0,
                input = TextFieldValue("c"),
                parsed = "SpeedOfLight",
                result = "299.792 458 km/ms",
                autocompleteResult = AutocompleteResult(),
            ),
            calculationListData = CalculationListData(PreviewData.calculationList, 0),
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
                id = 0,
                input = TextFieldValue("c"),
                parsed = "SpeedOfLight",
                result = "299.792 458 km/ms",
                autocompleteResult = AutocompleteResult(),
            ),
            activeKeypadIndex = activeKeypadIndex,
            calculationListData = CalculationListData(PreviewData.calculationList.slice(0..0), 0),
            settings = Settings(),
            onSettingsChanged = {},
            undoState = UndoState<TextFieldValue>(),
            onActiveKeypadIndexChanged = { activeKeypadIndex = it }
        )
    }
}