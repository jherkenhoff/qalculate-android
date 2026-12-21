package com.jherkenhoff.qalculate.model

enum class KeyRole {
    NUMBER, OPERATOR, FUNCTION, DESTRUCTIVE, PRIMARY
}

/**
 * A single calculator key.
 *
 * [action] is the primary (click) action, [shiftAction] is the secondary
 * (long-click) action. [role] determines the key's visual style.
 */
data class KeySpec(
    val action: CalculatorAction,
    val shiftAction: CalculatorAction? = null,
    val role: KeyRole = KeyRole.NUMBER
)
