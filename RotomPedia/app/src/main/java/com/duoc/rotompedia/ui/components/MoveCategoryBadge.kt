package com.duoc.rotompedia.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.duoc.rotompedia.data.reference.ReferencePresentation
import com.duoc.rotompedia.ui.theme.RotomColors
import com.duoc.rotompedia.util.getTipoColor
import com.duoc.rotompedia.util.traducirTipo

/** Shared by the catalogue, learning rows, editor and full move sheet. */
@Composable
fun MoveTypeBadge(type: String) {
    PokemonTypeBadge(type, compact = false)
}

@Composable
fun MoveCategoryBadge(category: String, compact: Boolean = false) {
    val color = when (category) {
        "physical" -> Color(0xFFAD3528)
        "special" -> Color(0xFF245C9B)
        "status" -> Color(0xFF55515F)
        else -> MaterialTheme.colorScheme.surfaceContainer
    }
    val ink = RotomColors.inkOn(color)
    Surface(color = color, contentColor = ink, shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, ink.copy(alpha = 0.25f))) {
        Row(Modifier.heightIn(min = if (compact) 26.dp else 32.dp)
            .padding(horizontal = if (compact) 6.dp else 8.dp, vertical = if (compact) 3.dp else 6.dp),
            verticalAlignment = Alignment.CenterVertically) {
            MoveCategoryIcon(category, Modifier.size(if (compact) 18.dp else 20.dp), description = null)
            Spacer(Modifier.width(4.dp))
            Text(ReferencePresentation.category(category),
                style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold)
        }
    }
}
