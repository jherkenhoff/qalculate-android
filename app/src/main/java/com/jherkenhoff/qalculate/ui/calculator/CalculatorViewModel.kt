package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jherkenhoff.qalculate.data.AutocompleteRepository
import com.jherkenhoff.qalculate.data.CalculatorRepository
import com.jherkenhoff.qalculate.data.SettingsRepository
import com.jherkenhoff.qalculate.data.database.model.CalculationHistoryItemData
import com.jherkenhoff.qalculate.data.repository.CalculationListRepository
import com.jherkenhoff.qalculate.domain.AutocompleteResult
import com.jherkenhoff.qalculate.domain.AutocompleteUseCase
import com.jherkenhoff.qalculate.domain.CalculateUseCase
import com.jherkenhoff.qalculate.domain.InputReducer
import com.jherkenhoff.qalculate.domain.ParseUseCase
import com.jherkenhoff.qalculate.model.AutocompleteItem
import com.jherkenhoff.qalculate.model.CalculatorAction
import com.jherkenhoff.qalculate.model.SelectionPolicy
import com.jherkenhoff.qalculate.model.UndoManager
import com.jherkenhoff.qalculate.model.Settings
import com.jherkenhoff.qalculate.ui.common.mathExpressionPlainText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject

data class ActiveCalculationInput(
    val id: Long?,
    val input: TextFieldValue,
    val doAutocomplete: Boolean,
)

data class ActiveCalculationData(
    val id: Long?,
    val input: TextFieldValue,
    val parsed: String,
    val result: String,
    val autocompleteResult: AutocompleteResult
)

@HiltViewModel
class CalculatorViewModel @Inject constructor(
    private val parseUseCase: ParseUseCase,
    private val calculateUseCase: CalculateUseCase,
    private val autocompleteUseCase: AutocompleteUseCase,
    private val settingsRepository: SettingsRepository,
    private val autocompleteRepository: AutocompleteRepository,
    private val calculationListRepository: CalculationListRepository,
    private val calculatorRepository: CalculatorRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            calculationListRepository.ensureNotEmpty()
        }
    }
    private val _calculationDragOrder = MutableStateFlow<List<Long>?>(null)

    private val _activeCalculationInput = MutableStateFlow(ActiveCalculationInput(null, TextFieldValue(), false))

    val persistentCalculationList = calculationListRepository.allItemsSorted().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            persistentCalculationList
                .collect { list ->
                    // Set the active calculation ID if not already set (hopefully only at startup)
                    val activeId = _activeCalculationInput.value.id

                    if (activeId == null || list.none { it.id == activeId }) {
                        list.lastOrNull()?.let { lastCalculation ->

                            if (lastCalculation.input.isEmpty()) {
                                changeActiveCalculation(lastCalculation.id)
                            } else {
                                calculationListRepository.insertBelow(
                                    lastCalculation.id,
                                    CalculationHistoryItemData(
                                        sortIndex = persistentCalculationList.value.last().sortIndex + 1.0,
                                        input = "",
                                        parsed = "",
                                        result = "",
                                        created = LocalDateTime.now(),
                                        modified = LocalDateTime.now()
                                    )
                                )
                            }

                        }
                    }
                }
        }
    }

    val settings = settingsRepository.settingsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        Settings()
    )

    val activeCalculationData = combine(_activeCalculationInput, settings, autocompleteRepository.trie) { activeCalculationInput, settings, autocompleteTrie ->
        val autocompleteResult = if (activeCalculationInput.doAutocomplete)
            autocompleteUseCase(autocompleteTrie, activeCalculationInput.input)
        else
            AutocompleteResult()

        ActiveCalculationData(
            id = activeCalculationInput.id,
            input = activeCalculationInput.input,
            parsed = parseUseCase(activeCalculationInput.input.text, settings),
            result = calculateUseCase(activeCalculationInput.input.text, settings),
            autocompleteResult = autocompleteResult
        )
    }.onEach {
        it.id?.let { id ->
            if (_calculationExecutionOrder.value.lastOrNull() != id) {
                _calculationExecutionOrder.update { it + id }
            }
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        initialValue =
            ActiveCalculationData(
                id = null,
                input = TextFieldValue(""),
                parsed = "",
                result = "",
                autocompleteResult = AutocompleteResult()
            )
    )

    private val _calculationExecutionOrder = MutableStateFlow<List<Long>>(emptyList())

    val calculationListData = combine(
        persistentCalculationList,
        _calculationDragOrder,
        activeCalculationData,
        _calculationExecutionOrder
    ) { calculations, displayOrder, activeCalculationData, executionOrder ->

        val sortedCalculations = if (displayOrder == null) {
            calculations
        } else {
            displayOrder.mapNotNull { id -> calculations.find { it.id == id } }
        }

        CalculationListData(
            items = sortedCalculations.map { calculation ->
                    CalculationItem(
                        id = calculation.id,
                        input = calculation.input,
                        parsed = calculation.parsed,
                        result = calculation.result,
                        executionOrderNumber = executionOrder
                            .indexOfLast { it == calculation.id }
                            .takeIf { it != -1 }
                    )
                },
            activeCalculationId = activeCalculationData.id
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        initialValue = CalculationListData(emptyList(), null)
    )

    val activeKeypadIndex = settings.map{
        it.activeKeypadIndex
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        Settings().activeKeypadIndex
    )

    private val undoManager = UndoManager<TextFieldValue>()
    val undoState = undoManager.state

    private val _autocompleteDismissed = MutableStateFlow(false)
    val autocompleteDismissed = _autocompleteDismissed.asStateFlow()

    fun setActiveKeypadIndex(i: Int) {
        updateSettings(
            settings.value.copy(activeKeypadIndex = i)
        )
    }

    fun persistActiveCalculation() {
        persistentCalculationList.value.find { it.id == _activeCalculationInput.value.id } ?.let { calculation ->
            viewModelScope.launch {
                calculationListRepository.updateItem(
                    calculation.copy(
                        input = activeCalculationData.value.input.text,
                        parsed = activeCalculationData.value.parsed,
                        result = activeCalculationData.value.result,
                        modified = LocalDateTime.now()
                    )
                )
            }
        }
    }

    fun changeActiveCalculation(calculation: ActiveCalculationInput) {
        persistActiveCalculation()
        viewModelScope.launch {
            _activeCalculationInput.update { calculation }
        }
    }

    fun changeActiveCalculation(id: Long) {
        persistActiveCalculation()

        viewModelScope.launch {
            // HACK: Querying the room DB each time the active calculation is changed might be a minor performance overhead
            // It is currently implemented this way to avoid a race condition after adding a new calculation
            val input = calculationListRepository.getItem(id).input

            _activeCalculationInput.update {
                ActiveCalculationInput(
                    id = id,
                    input = TextFieldValue(input, TextRange(input.length)),
                    doAutocomplete = true
                )
            }
        }
    }

    fun clearCalculationHistory() {
        viewModelScope.launch {
            calculationListRepository.deleteAll()
        }
    }

    fun updateSettings(settings: Settings) {
        viewModelScope.launch {
            settingsRepository.updateSettings(settings)
        }
    }

    fun submitActiveCalculation() {
        val currentId = activeCalculationData.value.id ?: return

        calculatorRepository.setAnsExpression(mathExpressionPlainText(activeCalculationData.value.result))

        // Append a new, blank calculation at the end if the currently submitted calculation was the last
        if (currentId == persistentCalculationList.value.last().id) {
            viewModelScope.launch {
                val newId = calculationListRepository.addItem(
                    CalculationHistoryItemData(
                        sortIndex = persistentCalculationList.value.last().sortIndex + 1.0,
                        input = activeCalculationData.value.input.text,
                        parsed = activeCalculationData.value.parsed,
                        result = activeCalculationData.value.result,
                        created = LocalDateTime.now(),
                        modified = LocalDateTime.now()
                    )
                )

                changeActiveCalculation(
                    ActiveCalculationInput(
                        id = newId,
                        input = activeCalculationData.value.input.copy(selection = TextRange(0, activeCalculationData.value.input.text.length)),
                        doAutocomplete = true
                    )
                )
            }
        } else {
            val nextIdx = persistentCalculationList.value.indexOfFirst { it.id == currentId } + 1
            val nextId = persistentCalculationList.value[nextIdx].id
            changeActiveCalculation(nextId)
        }

        undoManager.clear()
    }

    fun reorderCalculation(fromIdx: Int, toIdx: Int) {
        val currentOrder = _calculationDragOrder.value?: persistentCalculationList.value.map { it.id }

        _calculationDragOrder.update {
            currentOrder.toMutableList().apply {
                add(toIdx, removeAt(fromIdx))
            }
        }
    }

    fun persistCalculationOrder() {
        _calculationDragOrder.value?.let {
            viewModelScope.launch {
                calculationListRepository.updateSortIndex(it)
                _calculationDragOrder.update { null }
            }
        }
    }

    fun deleteCalculation(id: Long) {
        val deletedCalculationSortIndex = _calculationDragOrder.value?.indexOf(id)

        persistentCalculationList.value.find { it.id == id }?.let { calculation ->
            viewModelScope.launch {
                calculationListRepository.deleteItem(calculation)
            }
        }
    }

    fun handleAction(action: CalculatorAction) {
        when (action) {
            is CalculatorAction.InsertText -> edit {
                InputReducer.insert(it, action.preCursorText, action.postCursorText, action.selectionPolicy)
            }
            is CalculatorAction.DeleteChars -> edit { InputReducer.delete(it, action.nChars) }
            is CalculatorAction.SubmitCalculation -> submitActiveCalculation()
            is CalculatorAction.ClearAll -> clearInput()
            is CalculatorAction.MoveCursor -> edit { InputReducer.moveCursor(it, action.nChars) }
            is CalculatorAction.TraverseHistory -> traverseHistory(action.nEntries)
            is CalculatorAction.StoreAsVariable -> null
            is CalculatorAction.InsertDecimalSymbol -> edit {
                InputReducer.insert(it, settings.value.getDecimalSeparatorString())
            }
            is CalculatorAction.InsertDivisionSymbol -> edit {
                InputReducer.insert(it, settings.value.getDivisionSignString(), selectionPolicy = SelectionPolicy.PARENTHESES)
            }
            is CalculatorAction.InsertMultiplicationSymbol -> edit {
                InputReducer.insert(it, settings.value.getMultiplicationSignString(), selectionPolicy = SelectionPolicy.PARENTHESES)
            }
            is CalculatorAction.AddCalculation -> insertCalculation(action.referenceId, action.direction)
            is CalculatorAction.DeleteCalculation -> deleteCalculation(action.id)
        }
    }

    fun insertCalculation(referenceId: Long, direction: CalculatorAction.AddCalculation.Direction) {
        viewModelScope.launch {
            val newId = when (direction) {
                CalculatorAction.AddCalculation.Direction.ABOVE ->
                    calculationListRepository.insertAbove(
                        referenceId,
                        CalculationHistoryItemData(
                            input = "",
                            parsed = "",
                            result = "",
                            created = LocalDateTime.now(),
                            modified = LocalDateTime.now(),
                            sortIndex = 0.0,
                        )
                    )

                CalculatorAction.AddCalculation.Direction.BELOW ->
                    calculationListRepository.insertBelow(
                        referenceId,
                        CalculationHistoryItemData(
                            input = "",
                            parsed = "",
                            result = "",
                            created = LocalDateTime.now(),
                            modified = LocalDateTime.now(),
                            sortIndex = 0.0,
                        )
                    )
            }

            changeActiveCalculation(newId)
        }
    }

    fun traverseHistory(nEntries: Int) {
        if (nEntries == -1) undo()
        else if (nEntries == 1) redo()
        else throw IllegalArgumentException("Traversing history by more then one entry is currently not supported.")
    }

    fun undo() {
        val undoState = undoManager.undo(_activeCalculationInput.value.input)
        if (undoState !== null)
            _activeCalculationInput.update { it.copy(input = undoState, doAutocomplete = false) }
    }

    fun redo() {
        val redoState = undoManager.redo(_activeCalculationInput.value.input)
        if (redoState !== null)
            _activeCalculationInput.update { it.copy(input = redoState, doAutocomplete = false) }
    }

    fun updateInput(input: TextFieldValue, doAutocomplete: Boolean = false) {
        val textChanged = input.text != _activeCalculationInput.value.input.text
        if (textChanged)
            undoManager.snapshot(_activeCalculationInput.value.input)

        _activeCalculationInput.update {
            it.copy(
                input = input,
                doAutocomplete = doAutocomplete && textChanged
            )
        }

        _activeCalculationInput.value.id?.let { id ->
            if (_calculationExecutionOrder.value.lastOrNull() != id) {
                _calculationExecutionOrder.update { it + id }
            }
        }
    }

    fun updateInput(input: String, doAutocomplete: Boolean = false) {
        updateInput(TextFieldValue(input), doAutocomplete)
    }

    /**
     * Collapses the input selection to its start (if any). Selection-only changes do not
     * create an undo snapshot (see [updateInput]), so this is undo-neutral.
     */
    fun clearInputSelection() {
        val input = _activeCalculationInput.value.input
        if (!input.selection.collapsed) {
            edit { InputReducer.collapseSelectionToStart(it) }
        }
    }

    fun clearInput() {
        updateInput("")
    }

    /** Applies a pure [InputReducer] transform to the current input via [updateInput]. */
    private fun edit(transform: (TextFieldValue) -> TextFieldValue) =
        updateInput(transform(_activeCalculationInput.value.input))

    fun acceptAutocomplete(autocompleteItem: AutocompleteItem) {
        edit {
            InputReducer.replaceRange(
                it,
                activeCalculationData.value.autocompleteResult.contextRange,
                autocompleteItem.typeBeforeCursor,
                autocompleteItem.typeAfterCursor
            )
        }
    }
}