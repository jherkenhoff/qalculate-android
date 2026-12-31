package com.jherkenhoff.qalculate.domain

import com.jherkenhoff.qalculate.data.repository.CalculatorRepository
import com.jherkenhoff.qalculate.model.Settings
import javax.inject.Inject

class CalculateUseCase @Inject constructor(
    private val calculatorRepository: CalculatorRepository
) {
    operator fun invoke(input: String, settings: Settings, format: Boolean = true): String {
        val evaluationOptions = settings.getEvaluationOptions()
        val printOptions = settings.getPrintOptions()

        return calculatorRepository.calculateAndPrint(
            input,
            evaluationOptions,
            printOptions,
            format = format
        )
    }
}