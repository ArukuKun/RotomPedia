package com.duoc.rotompedia.util

import androidx.compose.ui.graphics.Color
import com.duoc.rotompedia.ui.theme.readableColor
import java.util.Locale

/** White type names and symbols share an AA background everywhere, in both themes. */
fun getTipoHeaderColor(tipo: String): Color = typeHeaderColors[tipo.lowercase(Locale.ROOT)] ?: fallbackHeaderColor

// There are only eighteen presentations. Contrast adjustment must not run for every
// badge on every composition/scroll; preserve the exact derived colors once per process.
private val typeHeaderColors by lazy {
    TypeEffectiveness.ALL_TYPES.associateWith { readableColor(getTipoColor(it), Color.White, minimum = 4.5) }
}
private val fallbackHeaderColor by lazy { readableColor(Color.Gray, Color.White, minimum = 4.5) }

fun getTipoColor(tipo: String): Color {
    //Usamos el nombre en INGLES para la logica de colores
    //ya que el nombre traducido se puede cambiar
    return when (tipo.lowercase(Locale.ROOT)) {
    "grass" -> Color(0xFF5A9145)
    "fire" -> Color(0xFFD65B37)
    "water" -> Color(0xFF3D86BA)
    "bug" -> Color(0xFF8B9B3A)
    "normal" -> Color(0xFF8D8D80)
    "poison" -> Color(0xFF9465AA)
    "electric" -> Color(0xFFC8A82A)
    "ground" -> Color(0xFFA47D4D)
    "fairy" -> Color(0xFFC98DB5)
    "fighting" -> Color(0xFFBE7440)
    "psychic" -> Color(0xFFD57B96)
    "rock" -> Color(0xFF92866A)
    "ghost" -> Color(0xFF746B9F)
    "ice" -> Color(0xFF55B8BB)
    "dragon" -> Color(0xFF526EAB)
    "dark" -> Color(0xFF57545B)
    "steel" -> Color(0xFF6F909B)
    "flying" -> Color(0xFF7CA0B8)
    else -> Color.Gray
    }
}
