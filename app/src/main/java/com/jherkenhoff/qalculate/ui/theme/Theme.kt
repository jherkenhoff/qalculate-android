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
    val function: KeyColors,   // sin, cos, x², DRG, Σ, d⁄c, D°M′S, ( ) ...
    val control: KeyColors,    // MENU, ◄ ► rocker pad, backspace
    val number: KeyColors,     // 0-9 . +/- EXP
    val operator: KeyColors,   // + - × ÷
    val shift: KeyColors,      // SHIFT
    val clear: KeyColors,      // AC
    val memory: KeyColors,     // X, XY,M, MR, x→M
    val equals: KeyColors,     // = / ✓
    val keypadSwitch: KeyColors,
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
    function = KeyColors(Grey800, Grey50),
    control = KeyColors(Grey700, Grey50),
    number = KeyColors(Grey150, Grey950),   // light digit keys on the dark body, like a Casio
    operator = KeyColors(Grey750, White),
    shift = KeyColors(Pink200, Grey950),
    clear = KeyColors(Red300, Grey950),
    memory = KeyColors(Magenta800, White),
    equals = KeyColors(Magenta500, Grey950),
    keypadSwitch = KeyColors(SyntaxUnit, Grey50),
    shiftLabel = Pink200,
    bevelHighlight = White.copy(alpha = 0.32f),
    bevelShadow = Color.Black.copy(alpha = 0.55f),
    dropShadow = Color.Black.copy(alpha = 0.50f),
    keyOutline = Color.Black.copy(alpha = 0.45f),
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
    function = KeyColors(Grey350, Grey950),
    control = KeyColors(Grey500, Grey950),
    number = KeyColors(White, Grey950),
    operator = KeyColors(Grey400, Grey950),
    shift = KeyColors(Pink200, Grey950),
    clear = KeyColors(Red300, Grey950),
    memory = KeyColors(Magenta800, White),
    equals = KeyColors(Magenta500, Grey950),
    keypadSwitch = KeyColors(SyntaxUnit, Grey50),
    shiftLabel = Magenta900,
    bevelHighlight = White.copy(alpha = 0.90f),
    bevelShadow = Color.Black.copy(alpha = 0.28f),
    dropShadow = Color.Black.copy(alpha = 0.20f),
    keyOutline = Color.Black.copy(alpha = 0.22f),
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

/**
 * Light edge on top, dark edge on the bottom, following the key's rounded shape.
 *
 * Each edge is the key shape minus a copy of itself shifted by the edge width
 * (like a CSS inset shadow), so it forms a crescent that tapers out around the corners
 * instead of a straight band clipped to the shape.
 */
fun Modifier.bevel(
    shape: Shape,
    highlight: Color,
    shadow: Color,
    top: Dp = 2.dp,
    bottom: Dp = 3.dp,
): Modifier = drawWithCache {
    val base = Path().apply {
        addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache))
    }
    fun shifted(dy: Float) = Path().apply { addPath(base, Offset(0f, dy)) }
    val lit = Path.combine(PathOperation.Difference, base, shifted(top.toPx()))
    val dark = Path.combine(PathOperation.Difference, base, shifted(-bottom.toPx()))
    onDrawWithContent {
        drawContent()
        drawPath(dark, shadow)
        drawPath(lit, highlight)
    }
}

/**
 * One calculator key surface: drop shadow, thin outline ring, fill and bevel.
 * The ring is drawn just outside the key's bounds (1dp), so it looks like the key
 * sits in a cutout. Apply before clickable/padding.
 */
@Composable
fun Modifier.keySurface(
    color: Color,
    shape: Shape = RoundedCornerShape(9.dp),
): Modifier {
    val c = CalculatorTheme.colors
    return this
        .shadow(2.dp, shape, clip = false, ambientColor = c.dropShadow, spotColor = c.dropShadow)
        .outlineRing(shape, c.keyOutline)
        .background(color, shape)
        .bevel(shape, c.bevelHighlight, c.bevelShadow)
}

/** Draws a ring of [width] outside [shape]. The key fill drawn afterward covers the inner half. */
private fun Modifier.outlineRing(shape: Shape, color: Color, width: Dp = 1.dp): Modifier = drawBehind {
    // A stroke is centered on the edge, so draw 2x the width: the inner half is hidden by the fill.
    drawOutline(
        outline = shape.createOutline(size, layoutDirection, this),
        color = color,
        style = Stroke(width = width.toPx() * 2),
    )
}