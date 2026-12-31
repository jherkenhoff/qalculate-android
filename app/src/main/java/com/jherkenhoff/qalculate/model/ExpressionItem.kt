package com.jherkenhoff.qalculate.model

sealed class ExpressionItem {
    abstract val title: String
    abstract val names: List<ExpressionItemName>
    abstract val description: String
    abstract val category: String
}