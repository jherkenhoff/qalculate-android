package com.jherkenhoff.qalculate.model

enum class KeyRole {
    NUMBER, OPERATOR, FUNCTION, DESTRUCTIVE, PRIMARY
}

sealed class CalcKey {
    abstract val role: KeyRole

    data class Default (
        val clickAction : CalculatorAction,
        val longClickAction : CalculatorAction? = null,
        override val role: KeyRole = KeyRole.NUMBER
    ) : CalcKey()
    
    data class Selector (
        val actions: List<CalculatorAction>,
        val initialSelectedIndex: Int,
        override val role: KeyRole
    ) : CalcKey()

    data class CornerDrag (
        val centerAction: CalculatorAction,
        val topLeftAction: CalculatorAction? = null,
        val topRightAction: CalculatorAction? = null,
        val bottomLeftAction: CalculatorAction? = null,
        val bottomRightAction: CalculatorAction? = null,
        override val role: KeyRole
    ) : CalcKey()
}