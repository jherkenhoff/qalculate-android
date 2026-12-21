package com.jherkenhoff.qalculate.model

/**
 * A single calculator key.
 *
 * [action] is the primary (click) action, [shiftAction] is the secondary
 * (long-click) action. The key's color is derived from [action].
 */
data class KeySpec(
    val action: CalculatorAction,
    val shiftAction: CalculatorAction? = null,
)
