package com.jherkenhoff.qalculate.model

/**
 * A single calculator key.
 *
 * [primaryAction] is the primary (click) action, [secondaryAction] is the secondary
 * (long-click) action. The key's color is derived from [primaryAction].
 */
data class KeySpec(
    val primaryAction: CalculatorAction,
    val secondaryAction: CalculatorAction? = null,
)
