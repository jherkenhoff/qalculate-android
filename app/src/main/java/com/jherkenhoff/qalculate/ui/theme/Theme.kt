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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** A key's fill and the color of its main label. */
@Immutable
data class KeyColors(val container: Color, val content: Color)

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
    val displayChip: Color,
    val onDisplayChip: Color,
    // Keys
    val function: KeyColors,   // sin, cos, x², DRG, Σ ...
    val control: KeyColors,    // MENU, cursor arrows, backspace
    val number: KeyColors,     // 0-9 . +/- EXP
    val operator: KeyColors,   // + - × ÷ ( )
    val shift: KeyColors,      // SHIFT
    val clear: KeyColors,      // AC
    val memory: KeyColors,     // D°M'S, d/c, X, XY,M, MR, x→M
    val equals: KeyColors,     // = / ✓
    // Secondary (shift) function labels printed above the keys
    val shiftLabel: Color,
    // 3D bevel
    val bevelHighlight: Color, // light edge on top
    val bevelShadow: Color,    // dark edge on the bottom
    val dropShadow: Color,
)

val DarkCalculatorColors = CalculatorColors(
    panel = Grey850,
    display = Grey50,
    displayOutline = Color.Transparent,
    onDisplay = Color(0xFF1B1B1B),
    displayResult = Magenta700,
    displayChip = Grey300,
    onDisplayChip = Grey950,
    function = KeyColors(Grey800, Grey50),
    control = KeyColors(Grey700, Grey50),
    number = KeyColors(Grey900, White),
    operator = KeyColors(Grey750, White),
    shift = KeyColors(Pink200, Grey950),
    clear = KeyColors(Grey50, Grey950),
    memory = KeyColors(Magenta800, White),
    equals = KeyColors(Magenta500, Grey950),
    shiftLabel = Pink200,
    bevelHighlight = White.copy(alpha = 0.32f),
    bevelShadow = Color.Black.copy(alpha = 0.55f),
    dropShadow = Color.Black.copy(alpha = 0.50f),
)

val LightCalculatorColors = CalculatorColors(
    panel = Grey250,
    display = White,
    displayOutline = Grey300,
    onDisplay = Color(0xFF1B1B1B),
    displayResult = Magenta700,
    displayChip = Grey300,
    onDisplayChip = Grey950,
    function = KeyColors(Grey100, Grey950),
    control = KeyColors(Grey300, Grey950),
    number = KeyColors(White, Grey950),
    operator = KeyColors(Grey300, Grey950),
    shift = KeyColors(Pink200, Grey950),
    clear = KeyColors(Grey800, White),
    memory = KeyColors(Magenta800, White),
    equals = KeyColors(Magenta500, Grey950),
    shiftLabel = Magenta900,
    bevelHighlight = White.copy(alpha = 0.90f),
    bevelShadow = Color.Black.copy(alpha = 0.28f),
    dropShadow = Color.Black.copy(alpha = 0.25f),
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


/** Light edge on top, dark edge on the bottom, drawn inside [shape]. */
fun Modifier.bevel(
    shape: Shape,
    highlight: Color,
    shadow: Color,
    top: Dp = 2.dp,
    bottom: Dp = 3.dp,
): Modifier = drawWithContent {
    drawContent()
    val path = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithContent)) }
    clipPath(path) {
        drawRect(highlight, Offset.Zero, Size(size.width, top.toPx()))
        drawRect(shadow, Offset(0f, size.height - bottom.toPx()), Size(size.width, bottom.toPx()))
    }
}

/** Fill + drop shadow + bevel for one calculator key. Apply before clickable/padding. */
@Composable
fun Modifier.keySurface(
    color: Color,
    shape: Shape = RoundedCornerShape(9.dp),
): Modifier {
    val c = CalculatorTheme.colors
    return this
        .shadow(2.dp, shape, ambientColor = c.dropShadow, spotColor = c.dropShadow)
        .background(color, shape)
        .bevel(shape, c.bevelHighlight, c.bevelShadow)
}