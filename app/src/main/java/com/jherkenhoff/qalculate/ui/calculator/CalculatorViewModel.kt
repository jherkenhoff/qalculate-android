package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jherkenhoff.qalculate.data.repository.AutocompleteRepository
import com.jherkenhoff.qalculate.data.repository.CalculatorRepository
import com.jherkenhoff.qalculate.data.repository.SettingsRepository
import com.jherkenhoff.qalculate.data.database.model.CalculationHistoryItem
import com.jherkenhoff.qalculate.data.repository.CalculationHistoryRepository
import com.jherkenhoff.qalculate.domain.AutocompleteResult
import com.jherkenhoff.qalculate.domain.AutocompleteUseCase
import com.jherkenhoff.qalculate.domain.CalculateUseCase
import com.jherkenhoff.qalculate.domain.InputReducer
import com.jherkenhoff.qalculate.domain.ParseUseCase
import com.jherkenhoff.qalculate.model.AutocompleteItem
import com.jherkenhoff.qalculate.model.CalculatorAction
import com.jherkenhoff.qalculate.model.UndoManager
import com.jherkenhoff.qalculate.model.Settings
import com.jherkenhoff.qalculate.ui.common.mathExpressionPlainText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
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
 * ([calculationHistory]): submitting appends the active calculation to the
 * history and keeps the input selected in the text field for easy re-editing; tapping a history item loads a copy of it into the
 * active calculation, which can then be edited independently of the history.
 */
@HiltViewModel
class CalculatorViewModel @Inject constructor(
    private val parseUseCase: ParseUseCase,
    private val calculateUseCase: CalculateUseCase,
    private val autocompleteUseCase: AutocompleteUseCase,
    private val settingsRepository: SettingsRepository,
    private val autocompleteRepository: AutocompleteRepository,
    private val calculationHistoryRepository: CalculationHistoryRepository,
    private val calculatorRepository: CalculatorRepository
) : ViewModel() {

    private val _activeCalculationInput = MutableStateFlow(ActiveCalculationInput(TextFieldValue(), false))

    val calculationHistory = calculationHistoryRepository.allItems().stateIn(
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

    val catalogItems = calculatorRepository.expressionItems
        .map { items ->
            items.map { it.toCatalogItem() }
                // The list in the catalog needs unique keys
                .distinctBy { it.category to it.name }
                .sortedBy { it.title.lowercase() }
        }
        .flowOn(Dispatchers.Default)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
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
     * The history item itself is not modified. The input is selected, so typing replaces
     * it. If the input field is not empty, the replacement is a normal undoable edit, so
     * the previous draft can be recovered via undo.
     */
    fun loadCalculationFromHistory(id: Long) {
        viewModelScope.launch {
            calculationHistoryRepository.getItem(id)?.let { item ->
                updateInput(TextFieldValue(item.input, TextRange(0, item.input.length)), doAutocomplete = true)
            }
        }
    }

    fun resetActiveCalculation() {
        _activeCalculationInput.update { it.copy(input = TextFieldValue(), doAutocomplete = false) }
        undoManager.clear()
    }

    fun clearCalculationHistory() {
        viewModelScope.launch {
            calculationHistoryRepository.deleteAll()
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
            calculationHistoryRepository.addItem(
                CalculationHistoryItem(
                    input = inputText,
                    parsed = activeCalculationData.value.parsed,
                    result = activeCalculationData.value.result,
                    created = LocalDateTime.now(),
                    modified = LocalDateTime.now()
                )
            )
        }

        // Keep the submitted input in the text field and select it all, so the user
        // can easily re-edit and re-submit it.
        _activeCalculationInput.update {
            it.copy(
                input = it.input.copy(selection = TextRange(0, it.input.text.length)),
                doAutocomplete = false
            )
        }
    }

    fun deleteCalculation(id: Long) {
        calculationHistory.value.find { it.id == id }?.let { calculation ->
            viewModelScope.launch {
                calculationHistoryRepository.deleteItem(calculation)
            }
        }
    }

    /** Re-inserts a previously deleted history item, for "undo". */
    fun restoreCalculation(item: CalculationHistoryItem) {
        viewModelScope.launch {
            calculationHistoryRepository.addItem(item)
        }
    }

    fun handleAction(action: CalculatorAction) {
        when (action) {
            is CalculatorAction.Input -> edit { InputReducer.reduce(it, action) }
            is CalculatorAction.SubmitCalculation -> submitActiveCalculation()
            is CalculatorAction.TraverseHistory -> traverseHistory(action.nEntries)
            is CalculatorAction.StoreAsVariable -> null
            is CalculatorAction.DeleteCalculation -> deleteCalculation(action.id)
            is CalculatorAction.SwitchKeypad -> setActiveKeypadIndex(action.id)
            is CalculatorAction.OpenSelectionMenu -> null
            is CalculatorAction.OpenCatalog -> null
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
