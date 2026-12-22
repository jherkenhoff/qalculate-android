package com.jherkenhoff.qalculate.ui.theme

import androidx.compose.ui.graphics.Color

// Palette derived from the Qalculate! icon (magenta gradient #D4279F -> #FA3DA3 plus greys).

// Magenta / pink
val Magenta500 = Color(0xFFFA3DA3)      // icon gradient (light end) - equals key, primary
val Magenta600 = Color(0xFFD4279F)      // icon gradient (dark end)
val Magenta700 = Color(0xFFB01F86)      // result text on light display
val Magenta800 = Color(0xFFA31D7C)      // memory / conversion keys
val Magenta900 = Color(0xFF8A1668)      // shift labels on the light theme
val Pink200 = Color(0xFFFFC2E3)         // shift key, shift labels on the dark theme
val Pink100 = Color(0xFFFFE3F3)

// Greys (icon greys: #4D4D4D, #CDCDCD, #F2F2F2)
val Grey950 = Color(0xFF1A1A1A)
val Grey900 = Color(0xFF262626)
val Grey850 = Color(0xFF2E2E2E)
val Grey800 = Color(0xFF4D4D4D)
val Grey750 = Color(0xFF5A5A5A)
val Grey700 = Color(0xFF666666)
val Grey500 = Color(0xFF8F8F8F)
val Grey400 = Color(0xFFA6A6A6)
val Grey350 = Color(0xFFBFBFBF)
val Grey300 = Color(0xFFCDCDCD)
val Grey250 = Color(0xFFD9D9D9)
val Grey150 = Color(0xFFE8E8E8)
val Grey100 = Color(0xFFF5F5F5)
val Grey50 = Color(0xFFF2F2F2)
val White = Color(0xFFFFFFFF)

// Destructive accent (AC)
val Red300 = Color(0xFFF4978E)

// Expression syntax colors (parsed expression and result). Chosen for >= 4.5:1 on the display panel.
val SyntaxNumber = Color(0xFF1B1B1B)    // ink
val SyntaxOperator = Color(0xFF6B6B6B)  // neutral grey, recedes behind the values
val SyntaxUnit = Color(0xFF0B6E8A)      // teal
val SyntaxConstant = Color(0xFF6A3FB5)  // violet