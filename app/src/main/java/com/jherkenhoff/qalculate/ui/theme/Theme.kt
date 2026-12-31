package com.jherkenhoff.qalculate.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** A key's fill and the color of its main label. */
@Immutable
data class KeyColors(val container: Color, val content: Color)

/** Colors for the token types in the parsed expression and the result. */
@Immutable
data class SyntaxColors(
    val number: Color,
    val operator: Color,   // + - × / ( ) and the = / ≈ sign
    val unit: Color,       // km, m, h, min ...
    val constant: Color,   // π, e, c ...
)

/** Calculator-specific colors that don't fit Material's ColorScheme roles. */
@Immutable
data class CalculatorColors(
    // Keypad area behind the keys
    val panel: Color,
    // Display
    val display: Color,
    val displayOutline: Color,
    val onDisplay: Color,
    val displayResult: Color,
    val onDisplayMuted: Color,  // parsed expression, RAD / ENG text buttons
    val displayDivider: Color,  // hairline between input and parsed expression
    val syntax: SyntaxColors,   // token colors on the display panel
    // Keys
    val keyPrimary: KeyColors,    // KeyColorSpec.PRIMARY: digits, decimal point, constants
    val keySecondary: KeyColors,  // KeyColorSpec.SECONDARY: + - × ÷ and = / ✓
    val keyTertiary: KeyColors,   // KeyColorSpec.TERTIARY: functions, variables, brackets, keypad switches
    val keyDanger: KeyColors,     // KeyColorSpec.DANGER: AC, backspace

    val secondaryLabelDefault: KeyColors,
    val secondaryLabelMenu: KeyColors,
    // Secondary (shift) function labels printed above the keys
    val shiftLabel: Color,
    // 3D bevel
    val bevelHighlight: Color, // light edge on top
    val bevelShadow: Color,    // dark edge on the bottom
    val dropShadow: Color,
    val keyOutline: Color,     // thin ring around each key, like a cutout in the housing
)

// The display panel is light in both themes, so both themes share these colors.
private val DisplaySyntaxColors = SyntaxColors(
    number = SyntaxNumber,
    operator = SyntaxOperator,
    unit = SyntaxUnit,
    constant = SyntaxConstant,
)

val DarkCalculatorColors = CalculatorColors(
    panel = Grey850,
    display = Grey50,
    displayOutline = Color.Transparent,
    onDisplay = Color(0xFF1B1B1B),
    displayResult = Magenta700,
    onDisplayMuted = Grey750,
    displayDivider = Color.Black.copy(alpha = 0.12f),
    syntax = DisplaySyntaxColors,
    keyTertiary = KeyColors(SyntaxConstant, Grey50),
    keyPrimary = KeyColors(Grey150, Grey950),   // light digit keys on the dark body, like a Casio
    keySecondary = KeyColors(Grey750, White),
    keyDanger = KeyColors(Red300, Grey950),
    shiftLabel = Pink200,
    bevelHighlight = White.copy(alpha = 0.32f),
    bevelShadow = Color.Black.copy(alpha = 0.55f),
    dropShadow = Color.Black.copy(alpha = 0.50f),
    keyOutline = Color.Black.copy(alpha = 0.45f),
    secondaryLabelDefault = KeyColors(Color.Transparent, Red300),
    secondaryLabelMenu = KeyColors(Grey500, Grey950),
)

val LightCalculatorColors = CalculatorColors(
    panel = Grey250,
    display = White,
    displayOutline = Grey300,
    onDisplay = Color(0xFF1B1B1B),
    displayResult = Magenta700,
    onDisplayMuted = Grey750,
    displayDivider = Color.Black.copy(alpha = 0.12f),
    syntax = DisplaySyntaxColors,
    keyTertiary = KeyColors(SyntaxConstant, Grey50),
    keyPrimary = KeyColors(White, Grey950),
    keySecondary = KeyColors(Grey400, Grey950),
    keyDanger = KeyColors(Red300, Grey950),
    shiftLabel = Magenta900,
    bevelHighlight = White.copy(alpha = 0.90f),
    bevelShadow = Color.Black.copy(alpha = 0.28f),
    dropShadow = Color.Black.copy(alpha = 0.20f),
    keyOutline = Color.Black.copy(alpha = 0.22f),
    secondaryLabelDefault = KeyColors(Color.Transparent, Red300),
    secondaryLabelMenu = KeyColors(Grey500, Grey950),
)

private val DarkColorScheme = darkColorScheme(
    primary = Magenta500,
    onPrimary = Grey950,
    primaryContainer = Magenta800,
    onPrimaryContainer = Pink100,
    secondary = Pink200,
    onSecondary = Grey950,
    background = Grey850,
    onBackground = Grey50,
    surface = Grey850,
    onSurface = Grey50,
    surfaceVariant = Grey800,
    onSurfaceVariant = Grey300,
    outline = Grey700,
)

private val LightColorScheme = lightColorScheme(
    primary = Magenta700,
    onPrimary = White,
    primaryContainer = Pink200,
    onPrimaryContainer = Grey950,
    secondary = Grey800,
    onSecondary = White,
    background = Grey250,
    onBackground = Grey950,
    surface = White,
    onSurface = Grey950,
    surfaceVariant = Grey300,
    onSurfaceVariant = Grey800,
    outline = Grey700,
)


val LocalCalculatorColors = staticCompositionLocalOf { DarkCalculatorColors }

object CalculatorTheme {
    val colors: CalculatorColors
        @Composable
        @ReadOnlyComposable
        get() = LocalCalculatorColors.current
}

@Composable
fun QalculateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalCalculatorColors provides if (darkTheme) DarkCalculatorColors else LightCalculatorColors,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            content = content,
        )
    }
}
