package com.jherkenhoff.qalculate.model

import androidx.compose.ui.graphics.vector.ImageVector

data class KeypadKeySpec(
    val key: Key,
    val columnSpan: Int = 1,
)

/**
 * A group of [rows] rendered as one block with a uniform key height.
 *
 * All keys in a section are given the same height: the section's total height
 * is divided equally among its rows. [weight] controls the section's height
 * relative to the other sections of the keypad.
 */
data class KeypadSection(
    val rows: List<List<KeypadKeySpec>>,
    val weight: Float = 1f,
)

data class KeypadDefinition(
    val name: String,
    val icon: ImageVector,
    val sections: List<KeypadSection>,
    val imeEnabled: Boolean,
)
