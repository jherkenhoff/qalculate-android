package com.jherkenhoff.qalculate.model

sealed class MathUnit : ExpressionItem() {
    abstract val system: String
    open val exponent: Int = 1
    abstract val isCurrency: Boolean
}

data class BaseUnit(
    override val title: String,
    override val names: List<ExpressionItemName>,
    override val description: String,
    override val category: String,
    override val system: String,
    override val isCurrency: Boolean
) : MathUnit()

data class AliasUnit(
    override val title: String,
    override val names: List<ExpressionItemName>,
    override val description: String,
    override val category: String,
    override val system: String,
    override val exponent: Int,
    override val isCurrency: Boolean,
    val parentUnit: MathUnit
) : MathUnit()

data class ChildUnit(
    val unit: MathUnit,
    val prefix: Prefix?,
    val exponent: Int?
)

data class CompositeUnit(
    override val title: String,
    override val names: List<ExpressionItemName>,
    override val description: String,
    override val category: String,
    override val system: String,
    override val isCurrency: Boolean,
    val childUnits: List<ChildUnit>
) : MathUnit()