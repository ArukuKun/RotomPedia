package com.duoc.rotompedia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duoc.rotompedia.data.TIPO_NAMES_EN
import com.duoc.rotompedia.data.TYPE_CHART_MATRIX
import com.duoc.rotompedia.ui.components.RotomPageScaffold as Scaffold
import com.duoc.rotompedia.ui.components.RotomPageTopBar as TopAppBar
import com.duoc.rotompedia.util.getTipoColor
import com.duoc.rotompedia.util.traducirTipo
import com.duoc.rotompedia.ui.components.PokemonTypeBadge
import com.duoc.rotompedia.ui.components.EffectivenessBadge

@Composable
fun TypeChartScreen(onNavigateBack: () -> Unit) {
    Scaffold(topBar = {
        TopAppBar(title = { Text("Tabla de Tipos", maxLines = 1, overflow = TextOverflow.Ellipsis) }, navigationIcon = {
            IconButton(onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") }
        })
    }) { padding -> TypeChartContent(Modifier.padding(padding).fillMaxSize().padding(8.dp)) }
}

/** Four panes, two shared offsets: neither heading can scroll out of its own axis. */
@Composable
internal fun TypeChartContent(modifier: Modifier = Modifier) {
    val horizontal = rememberScrollState()
    val vertical = rememberScrollState()
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    val width = (56 * fontScale).dp
    BoxWithConstraints(modifier) {
    // Keep a complete data row visible in landscape with large fonts. Width still
    // scales for names, while the icon/name stack only needs its actual height.
    val height = (if (maxHeight < 360.dp) 40 + 11 * fontScale else 56 * fontScale).dp
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(2.0, 1.0, .5, 0.0).forEach { EffectivenessBadge(it) }
        }
        Row(Modifier.fillMaxWidth().height(height)) {
            Box(Modifier.size(width, height).testTag("type_corner")) {
            Column(Modifier.fillMaxSize().padding(1.dp)
                .clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.surfaceVariant)
                .semantics { contentDescription = "Defensa: columnas hacia la derecha. Ataque: filas hacia abajo." },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                Text("DEF →", fontSize = 10.sp, lineHeight = 14.sp, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false)
                Text("ATQ ↓", fontSize = 10.sp, lineHeight = 14.sp, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false)
            }
            }
            Row(Modifier.weight(1f).horizontalScroll(horizontal).testTag("type_columns")) {
                TIPO_NAMES_EN.forEach { type ->
                    HeaderCell(traducirTipo(type), typeColor = getTipoColor(type), modifier = Modifier.testTag("type_column_$type"), width = width, height = height, type = type)
                }
            }
        }
        Row(Modifier.fillMaxWidth().weight(1f)) {
            Column(Modifier.width(width).fillMaxHeight().verticalScroll(vertical).testTag("type_rows")) {
                TIPO_NAMES_EN.forEach { type ->
                    HeaderCell(traducirTipo(type), typeColor = getTipoColor(type), isColumnHeader = true,
                        modifier = Modifier.testTag("type_row_$type"), width = width, height = height, type = type)
                }
            }
            Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(vertical).horizontalScroll(horizontal).testTag("type_matrix")) {
                TIPO_NAMES_EN.forEachIndexed { row, _ ->
                    Row {
                        TYPE_CHART_MATRIX[row].forEachIndexed { column, value ->
                            EffectivenessCell(value, Modifier.testTag("type_cell_${row}_$column"), width, height)
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
fun HeaderCell(text: String, modifier: Modifier = Modifier, typeColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    isColumnHeader: Boolean = false, width: Dp = 56.dp, height: Dp = 56.dp, type: String? = null) {
    if (type != null) {
        PokemonTypeBadge(type, modifier.size(width, height).padding(1.dp), vertical = true, prominentIcon = true)
        return
    }
    val corner = isColumnHeader && text.contains("\n")
    Box(modifier.size(width, height).padding(1.dp).clip(RoundedCornerShape(8.dp)).background(typeColor).padding(4.dp),
        contentAlignment = Alignment.Center) {
        Text(text, fontSize = if (corner) 11.sp else 13.sp, fontWeight = FontWeight.Bold,
            color = if (typeColor == MaterialTheme.colorScheme.surfaceVariant) MaterialTheme.colorScheme.onSurface
                else if (typeColor.luminance() > 0.179f) Color.Black else Color.White,
            textAlign = TextAlign.Center)
    }
}

@Composable
fun EffectivenessCell(value: String, modifier: Modifier = Modifier, width: Dp = 56.dp, height: Dp = 56.dp) {
    EffectivenessBadge(value.toDoubleOrNull() ?: 1.0, modifier.size(width, height).padding(1.dp), fontSize = 16.sp)
}
