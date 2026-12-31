package com.jherkenhoff.qalculate.model

data class ExpressionItemName (
    val name: String,
    val abbreviation: Boolean = false,
    val suffix: Boolean = false,
    val unicode: Boolean = false,
    val plural: Boolean = false,
    val reference: Boolean = false,
    val avoidInput: Boolean = false,
    val caseSensitive: Boolean = false,
    val completionOnly: Boolean = false
)