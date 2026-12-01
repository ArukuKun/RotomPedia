package com.duoc.rotompedia.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.duoc.rotompedia.data.maps.MapRegionCatalogue

/** Only switches existing regional viewers; never implies new encounter/cartographic coverage. */
@Composable
fun RegionalAtlasHeader(region: String, onRegionSelected: ((String) -> Unit)?, modifier: Modifier = Modifier) {
    val selected = MapRegionCatalogue.regions.firstOrNull { it.slug == region }
    var expanded by remember(region) { mutableStateOf(false) }
    Card(modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("ATLAS REGIONAL", style = MaterialTheme.typography.labelMedium)
            Box(Modifier.fillMaxWidth()) {
                FilledTonalButton(onClick = { expanded = true }, enabled = onRegionSelected != null,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("map_region_selector")
                        .semantics { contentDescription = "Cambiar región" },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        disabledContentColor = MaterialTheme.colorScheme.onSurface)) {
                    Icon(Icons.Default.Map, null, Modifier.size(24.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(selected?.name ?: region, style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    if (onRegionSelected != null) Icon(Icons.Default.ArrowDropDown, null)
                }
                DropdownMenu(expanded, onDismissRequest = { expanded = false },
                    modifier = Modifier.widthIn(min = 260.dp, max = 340.dp).heightIn(max = 380.dp)) {
                    MapRegionCatalogue.regions.forEach { candidate ->
                        DropdownMenuItem(enabled = candidate.available, text = {
                            Column {
                                Text(candidate.name, fontWeight = if (candidate.slug == region) FontWeight.Bold else FontWeight.Normal)
                                Text(when {
                                    !candidate.available -> "En preparación"
                                    candidate.slug == "hoenn" -> "Atlas provisional · encuentros de Esmeralda"
                                    else -> "Referencia histórica · por revisar"
                                }, style = MaterialTheme.typography.labelSmall)
                            }
                        }, trailingIcon = {
                            if (candidate.slug == region) Icon(Icons.Default.Check, "Región actual")
                        }, onClick = {
                            expanded = false
                            if (candidate.slug != region) onRegionSelected?.invoke(candidate.slug)
                        })
                    }
                }
            }
            Text(if (region == "hoenn") "Rutas, ciudades y encuentros de Esmeralda. Elige tu próxima parada."
                else "Explora el mapa anterior y sus ubicaciones. La verificación por edición sigue pendiente.",
                style = MaterialTheme.typography.bodySmall)
        }
    }
}
