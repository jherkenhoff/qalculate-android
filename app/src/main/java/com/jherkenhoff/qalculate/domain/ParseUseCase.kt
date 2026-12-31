package com.jherkenhoff.qalculate.domain

import com.jherkenhoff.qalculate.data.repository.CalculatorRepository
import com.jherkenhoff.qalculate.model.Settings
import javax.inject.Inject

class ParseUseCase @Inject constructor(
    private val calculatorRepository: CalculatorRepository
) {
    operator fun invoke(input: String, settings: Settings): String {
        val parseOptions = settings.getParseOptions()
        parseOptions.preserve_format = true

        val printOptions = settings.getPrintOptions()
        printOptions.preserve_format = true
        printOptions.negative_exponents = true
        printOptions.abbreviate_names   = false
        printOptions.spacious           = true
        printOptions.improve_division_multipliers = false
        printOptions.place_units_separately = false

        return calculatorRepository.parseAndPrint(input, parseOptions, printOptions)
    }
}