package com.duoc.rotompedia.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duoc.rotompedia.util.getTipoHeaderColor
import com.duoc.rotompedia.util.traducirTipo

/** Material icons (Apache-2.0) plus original ghost/dragon geometry, never game artwork. */
private fun typeVector(type: String): ImageVector = originalTypeSymbols[type] ?: when (type) {
    "normal" -> Icons.Default.RadioButtonUnchecked
    "fire" -> Icons.Default.LocalFireDepartment
    "water" -> Icons.Default.WaterDrop
    "electric" -> Icons.Default.Bolt
    "grass" -> Icons.Default.Grass
    "ice" -> Icons.Default.AcUnit
    "fighting" -> Icons.Default.SportsMma
    "poison" -> Icons.Default.Science
    "ground" -> Icons.Default.Layers
    "flying" -> Icons.Default.Air
    "psychic" -> Icons.Default.Visibility
    "bug" -> Icons.Default.PestControl
    "rock" -> Icons.Default.Landscape
    "dark" -> Icons.Default.DarkMode
    "steel" -> Icons.Default.Hexagon
    "fairy" -> Icons.Default.AutoAwesome
    else -> Icons.Default.HelpOutline
}

@Composable
fun PokemonTypeIcon(type: String, modifier: Modifier = Modifier, tint: Color = Color.White,
    description: String? = null, cutoutColor: Color = getTipoHeaderColor(type)) {
    val slug = type.lowercase()
    if (slug != "ghost" && slug != "dragon") Icon(typeVector(slug), description, modifier, tint)
    else Canvas(modifier.semantics { if (description != null) contentDescription = description }) {
        val w = size.width; val h = size.height
        val silhouette = Path().apply {
            if (slug == "ghost") {
                moveTo(.16f * w, .88f * h)
                lineTo(.16f * w, .42f * h)
                cubicTo(.16f * w, -.04f * h, .84f * w, -.04f * h, .84f * w, .42f * h)
                lineTo(.84f * w, .88f * h); lineTo(.67f * w, .73f * h)
                lineTo(.5f * w, .9f * h); lineTo(.33f * w, .73f * h)
            } else {
                moveTo(.12f * w, .9f * h); lineTo(.35f * w, .55f * h)
                lineTo(.22f * w, .2f * h); lineTo(.49f * w, .32f * h)
                lineTo(.72f * w, .04f * h); lineTo(.76f * w, .43f * h)
                lineTo(.94f * w, .56f * h); lineTo(.78f * w, .74f * h)
                lineTo(.49f * w, .68f * h); lineTo(.42f * w, .9f * h)
            }
            close()
        }
        drawPath(silhouette, tint)
        val background = cutoutColor
        if (slug == "ghost") {
            drawCircle(background, w * .065f, Offset(w * .37f, h * .42f))
            drawCircle(background, w * .065f, Offset(w * .63f, h * .42f))
        } else drawCircle(background, w * .055f, Offset(w * .65f, h * .51f))
    }
}

@Composable
fun PokemonTypeBadge(type: String, modifier: Modifier = Modifier, compact: Boolean = true,
    vertical: Boolean = false, label: String = traducirTipo(type), prominentIcon: Boolean = false,
    iconOnly: Boolean = false) {
    val color = getTipoHeaderColor(type)
    val badgeModifier = if (iconOnly) modifier.semantics { contentDescription = label } else modifier
    Surface(badgeModifier, color = color, contentColor = Color.White,
        shape = RoundedCornerShape(6.dp)) {
        if (iconOnly) Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) {
            PokemonTypeIcon(type, Modifier.size(24.dp), tint = Color.White, cutoutColor = color)
        } else if (vertical) Column(Modifier.padding(3.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {
            if (prominentIcon) {
                PokemonTypeIcon(type, Modifier.size(32.dp), tint = Color.White, cutoutColor = color)
                Spacer(Modifier.height(2.dp))
            } else PokemonTypeIcon(type, Modifier.size(20.dp))
            Text(label, fontSize = if (prominentIcon) 10.sp else 11.sp,
                lineHeight = if (prominentIcon) 11.sp else 13.sp,
                maxLines = if (prominentIcon) 1 else Int.MAX_VALUE,
                overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        } else Row(Modifier.heightIn(min = if (compact) 26.dp else 32.dp)
            .padding(horizontal = if (compact) 6.dp else 10.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            PokemonTypeIcon(type, Modifier.size(if (compact) 16.dp else 20.dp))
            Text(label, fontSize = if (compact) 11.sp else 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}
