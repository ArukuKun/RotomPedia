package com.duoc.rotompedia.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.duoc.rotompedia.util.RotomForm

data class RotomPalette(
    val frame: Color,
    val accent: Color,
    val reading: Color,
    val raised: Color,
    val ink: Color,
    val muted: Color,
    val outline: Color,
    val backgroundScrim: Color,
    val secondary: Color,
    val tertiary: Color,
    val selection: Color,
    val onSelection: Color,
    val outlineVariant: Color
) {
    val onFrame: Color get() = RotomColors.inkOn(frame)
    fun colorScheme(dark: Boolean): ColorScheme {
        val base = if (dark) darkColorScheme() else lightColorScheme()
        return base.copy(
            primary = accent, onPrimary = RotomColors.inkOn(accent),
            primaryContainer = selection, onPrimaryContainer = onSelection,
            secondary = secondary, onSecondary = RotomColors.inkOn(secondary),
            secondaryContainer = raised, onSecondaryContainer = ink,
            tertiary = tertiary, onTertiary = RotomColors.inkOn(tertiary),
            tertiaryContainer = raised, onTertiaryContainer = ink,
            background = reading, onBackground = ink, surface = reading, onSurface = ink,
            surfaceVariant = raised, onSurfaceVariant = muted,
            surfaceContainer = raised, surfaceContainerLow = raised, surfaceContainerHigh = raised,
            surfaceContainerHighest = raised, surfaceContainerLowest = reading,
            surfaceBright = raised, surfaceDim = reading,
            outline = outline, outlineVariant = outlineVariant, surfaceTint = Color.Transparent
        )
    }
}

/** Semantic roles, not Pokémon type colors. Each form retains the same layout. */
fun rotomPalette(form: RotomForm, dark: Boolean): RotomPalette {
    val colors = rotomFormTokens(form)
    val reading = if (dark) Color(0xFF121C23) else colors.lightBackground
    val raised = if (dark) Color(0xFF202E38) else Color.White
    val primary = readableColor(if (dark) colors.accent else colors.primary, reading)
    val selected = lerp(raised, primary, if (dark) .16f else .10f)
    return RotomPalette(
        frame = if (dark) colors.darkFrame else colors.primary, accent = primary,
        reading = reading, raised = raised,
        ink = Color(if (dark) 0xFFE5F1F5 else 0xFF18333F),
        muted = Color(if (dark) 0xFFB2C6CF else 0xFF405A66),
        outline = Color(if (dark) 0xFF77919B else 0xFF59727D),
        backgroundScrim = reading.copy(alpha = if (dark) .90f else .35f),
        secondary = readableColor(if (dark) colors.accent else colors.secondary, reading),
        tertiary = readableColor(colors.accent, reading),
        selection = selected, onSelection = readableColor(primary, selected),
        outlineVariant = if (dark) Color(0xFF354B57) else lerp(raised, colors.primary, .22f)
    )
}

/** WCAG sRGB contrast; pale brand accents remain swatches, never unreadable text. */
fun contrastRatio(first: Color, second: Color): Double {
    val a = first.luminance().toDouble()
    val b = second.luminance().toDouble()
    return (maxOf(a, b) + .05) / (minOf(a, b) + .05)
}

internal fun readableColor(color: Color, background: Color, minimum: Double = 4.5): Color {
    if (contrastRatio(color, background) >= minimum) return color
    val target = RotomColors.inkOn(background)
    return (1..100).asSequence().map { lerp(color, target, it / 100f) }
        .firstOrNull { contrastRatio(it, background) >= minimum } ?: target
}

val LocalRotomPalette = staticCompositionLocalOf { rotomPalette(RotomForm.NORMAL, true) }

object RotomDimensions {
    val ScreenGutter = 12.dp
    val PanelCorner = 16.dp
    val CardCorner = 14.dp
    val TouchTarget = 48.dp
    // Face bottom in the existing 827×1477 illustration, with a little breathing room.
    const val FaceAspect = 330f / 827f
}
