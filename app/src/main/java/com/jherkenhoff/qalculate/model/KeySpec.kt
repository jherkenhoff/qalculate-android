package com.jherkenhoff.qalculate.model

import androidx.compose.ui.graphics.vector.ImageVector

data class KeySpec(
    val primaryAction: CalculatorAction,
    val primaryLabel: Label,
    val secondaryAction: CalculatorAction? = null,
    val secondaryLabel: Label? = null,
    val color: KeyColor,
) {
    sealed interface Label {
        data class Text(val text: String) : Label
        data class Icon(val icon: ImageVector, val description: String) : Label
    }

    enum class KeyColor { PRIMARY, SECONDARY, TERTIARY, DANGER }
}
