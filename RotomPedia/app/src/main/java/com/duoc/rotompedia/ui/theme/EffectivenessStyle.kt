package com.duoc.rotompedia.ui.theme

import androidx.compose.ui.graphics.Color

data class EffectivenessStyle(val label: String, val background: Color, val ink: Color)

/** Presentation only. Combat multipliers always come from the existing effectiveness engine. */
fun effectivenessStyle(multiplier: Double, dark: Boolean): EffectivenessStyle =
    (if (dark) darkEffectivenessStyles else lightEffectivenessStyles)[multiplier]
        ?: buildEffectivenessStyle(multiplier, dark)

private val lightEffectivenessStyles by lazy {
    listOf(0.0, .25, .5, 1.0, 2.0, 4.0).associateWith { buildEffectivenessStyle(it, false) }
}
private val darkEffectivenessStyles by lazy {
    listOf(0.0, .25, .5, 1.0, 2.0, 4.0).associateWith { buildEffectivenessStyle(it, true) }
}

private fun buildEffectivenessStyle(multiplier: Double, dark: Boolean): EffectivenessStyle {
    val label = when (multiplier) {
        0.0 -> "×0"
        .25 -> "×¼"
        .5 -> "×½"
        1.0 -> "×1"
        2.0 -> "×2"
        4.0 -> "×4"
        else -> "×$multiplier"
    }
    val (background, ink) = if (dark) when {
        multiplier == 0.0 -> 0xFF34454F to 0xFFFFFFFF
        multiplier >= 4.0 -> 0xFFB12B78 to 0xFFFFFFFF
        multiplier > 1.0 -> 0xFF20392D to 0xFFA5D7AD
        multiplier == 1.0 -> 0xFF263640 to 0xFFE5F1F5
        multiplier <= .25 -> 0xFF5A3034 to 0xFFFFD1CC
        else -> 0xFF4A3034 to 0xFFF2C1BD
    } else when {
        multiplier == 0.0 -> 0xFF34454F to 0xFFFFFFFF
        multiplier >= 4.0 -> 0xFFA31E68 to 0xFFFFFFFF
        multiplier > 1.0 -> 0xFFDEF0D8 to 0xFF2E6037
        multiplier == 1.0 -> 0xFFEDF2F6 to 0xFF435763
        multiplier <= .25 -> 0xFFE9B3AE to 0xFF742C2C
        else -> 0xFFF5DDDA to 0xFF7D3333
    }
    return EffectivenessStyle(label, Color(background), Color(ink))
}
