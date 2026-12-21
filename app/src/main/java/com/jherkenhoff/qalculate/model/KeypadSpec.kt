package com.jherkenhoff.qalculate.model

import androidx.compose.ui.graphics.vector.ImageVector

/**
 * A group of [rows] rendered as one block with a uniform key height.
 *
 * All keys in a section are given the same height: the section's total height
 * is divided equally among its rows. [weight] controls the section's height
 * relative to the other sections of the keypad.
 */
data class KeypadSection(
    val rows: List<List<KeySpec>>,
    val weight: Float = 1f,
)

data class KeypadSpec(
    val name: String,
    val icon: ImageVector,
    val sections: List<KeypadSection>,
    val imeEnabled: Boolean,
)
