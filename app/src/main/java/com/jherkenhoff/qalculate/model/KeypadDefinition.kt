package com.jherkenhoff.qalculate.model

import androidx.compose.ui.graphics.vector.ImageVector

data class KeypadKeySpec(
    val key: CalcKey,
    val columnSpan: Int = 1,
)

data class KeypadDefinition(
    val name: String,
    val icon: ImageVector,
    val rows: List<List<KeypadKeySpec>>,
    val imeEnabled: Boolean,
)
