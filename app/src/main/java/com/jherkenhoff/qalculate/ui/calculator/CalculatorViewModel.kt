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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject

data class ActiveCalculationInput(
    val input: TextFieldValue,
    val doAutocomplete: Boolean,
)

data class ActiveCalculationData(
    val input: TextFieldValue,
    val parsed: String,
    val result: String,
    val autocompleteResult: AutocompleteResult
)

/**
 * The calculator always has a single active calculation, held only in memory
 * ([_activeCalculationInput]). It is separate from the calculation history
 * ([persistentCalculationList]): submitting appends the active calculation to the
 * history and starts a fresh one; tapping a history item loads a copy of it into the
 * active calculation, which can then be edited independently of the history.
 */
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

    private val _calculationDragOrder = MutableStateFlow<List<Long>?>(null)

    private val _activeCalculationInput = MutableStateFlow(ActiveCalculationInput(TextFieldValue(), false))

    val persistentCalculationList = calculationListRepository.allItemsSorted().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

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
            input = activeCalculationInput.input,
            parsed = parseUseCase(activeCalculationInput.input.text, settings),
            result = calculateUseCase(activeCalculationInput.input.text, settings),
            autocompleteResult = autocompleteResult
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        initialValue =
            ActiveCalculationData(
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
        _calculationExecutionOrder
    ) { calculations, displayOrder, executionOrder ->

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
            }
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        initialValue = CalculationListData(emptyList())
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

    /**
     * Loads a copy of a history item into the active calculation, ready to be edited.
     * The history item itself is not modified.
     */
    fun loadCalculationFromHistory(id: Long) {
        viewModelScope.launch {
            calculationListRepository.getItem(id)?.let { item ->
                _activeCalculationInput.update {
                    it.copy(
                        input = TextFieldValue(item.input, TextRange(item.input.length)),
                        doAutocomplete = true
                    )
                }
            }
            undoManager.clear()
        }
    }

    fun resetActiveCalculation() {
        _activeCalculationInput.update { it.copy(input = TextFieldValue(), doAutocomplete = false) }
        undoManager.clear()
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
        val inputText = activeCalculationData.value.input.text
        if (inputText.isEmpty()) return

        calculatorRepository.setAnsExpression(mathExpressionPlainText(activeCalculationData.value.result))

        viewModelScope.launch {
            val newId = calculationListRepository.addItem(
                CalculationHistoryItemData(
                    sortIndex = (persistentCalculationList.value.lastOrNull()?.sortIndex ?: 0.0) + 1.0,
                    input = inputText,
                    parsed = activeCalculationData.value.parsed,
                    result = activeCalculationData.value.result,
                    created = LocalDateTime.now(),
                    modified = LocalDateTime.now()
                )
            )

            _calculationExecutionOrder.update { it + newId }
        }

        resetActiveCalculation()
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
            is CalculatorAction.DeleteCalculation -> deleteCalculation(action.id)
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
