package com.jherkenhoff.qalculate.model

/** Semantic color role of a key. Mapped to concrete colors by the calculator theme. */
enum class KeyColorSpec {
    /** Digits and other operand-like keys. */
    PRIMARY,
    /** Operators, equals / submit. */
    SECONDARY,
    /** Functions, variables, brackets, keypad switches and other auxiliary keys. */
    TERTIARY,
    /** Destructive keys such as clear and backspace. */
    DANGER,
}

/**
 * A single calculator key.
 *
 * [primaryAction] is the primary (click) action, [secondaryAction] is the secondary
 * (long-click) action. [color] selects the key's color role.
 */
data class KeySpec(
    val primaryAction: CalculatorAction,
    val secondaryAction: CalculatorAction? = null,
    val color: KeyColorSpec,
)
