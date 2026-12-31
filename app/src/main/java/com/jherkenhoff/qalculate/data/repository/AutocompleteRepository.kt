package com.jherkenhoff.qalculate.data.repository

import com.jherkenhoff.libqalculate.MathFunction
import com.jherkenhoff.libqalculate.Unit
import com.jherkenhoff.libqalculate.Variable
import com.jherkenhoff.qalculate.model.AbstractMathFunction
import com.jherkenhoff.qalculate.model.AbstractMathVariable
import com.jherkenhoff.qalculate.model.AutocompleteItem
import com.jherkenhoff.qalculate.model.AutocompleteType
import com.jherkenhoff.qalculate.model.MathUnit
import com.jherkenhoff.qalculate.model.MutableTrie
import com.jherkenhoff.qalculate.model.Trie
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class AutocompleteRepository @Inject constructor(
    calculatorRepository: CalculatorRepository,
    appScope: CoroutineScope
) {
    val trie = combine(
        calculatorRepository.variables,
        calculatorRepository.units,
        calculatorRepository.functions
    ) { variables, units, functions ->
        return@combine buildTree(variables, units, functions)
    }.stateIn(
        scope = appScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MutableTrie<AutocompleteItem>()
    )

    fun buildTree(variables: List<AbstractMathVariable>, units: List<MathUnit>, functions: List<AbstractMathFunction>): Trie<AutocompleteItem> {
        val trie = MutableTrie<AutocompleteItem>()

        // TODO: Include variables

        units.forEach { unit ->
            unit.names.forEach { expressionName ->
                val item = AutocompleteItem(
                    type = if (unit.isCurrency) AutocompleteType.CURRENCY else AutocompleteType.UNIT,
                    name = expressionName.name,
                    title = unit.title,
                    abbreviations = emptyList(),
                    description = unit.description,
                    typeBeforeCursor = expressionName.name,
                    typeAfterCursor = ""
                )
                trie.insert(expressionName.name, item)
            }
        }

        functions.forEach { function ->
            function.names.forEach { expressionName ->
                val item = AutocompleteItem(
                    type = AutocompleteType.FUNCTION,
                    name = expressionName.name + "()",
                    title = function.title,
                    abbreviations = emptyList(),
                    description = function.description,
                    typeBeforeCursor = expressionName.name + "(",
                    typeAfterCursor = ")"
                )
                trie.insert(expressionName.name, item)
            }
        }

        return trie
    }

    fun getAutocompleteSuggestions(key: String): List<AutocompleteItem> {
        return trie.value.search(key).map {
            it.value
        }
    }
}