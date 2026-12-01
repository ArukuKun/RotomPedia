package com.duoc.rotompedia.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duoc.rotompedia.ui.theme.effectivenessStyle

@Composable
fun EffectivenessBadge(multiplier: Double, modifier: Modifier = Modifier, fontSize: TextUnit = 14.sp) {
    val style = effectivenessStyle(multiplier, MaterialTheme.colorScheme.surface.luminance() < .5f)
    // Hundreds of table cells need a background and a label, not separate Material
    // surfaces/elevation/content providers for every cell.
    val emphasis = if (multiplier >= 4.0) Modifier.border(1.dp, style.ink, RoundedCornerShape(6.dp)) else Modifier
    Box(modifier.background(style.background, RoundedCornerShape(6.dp)).then(emphasis).padding(4.dp),
        contentAlignment = Alignment.Center) {
        Text(style.label, color = style.ink, fontSize = fontSize, fontWeight = FontWeight.Bold)
    }
}
