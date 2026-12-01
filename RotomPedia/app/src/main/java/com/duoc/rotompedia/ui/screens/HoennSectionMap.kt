package com.duoc.rotompedia.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import com.duoc.rotompedia.R
import com.duoc.rotompedia.ui.maps.HoennAtlasProjection
import kotlin.math.roundToInt
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Dp
import com.duoc.rotompedia.data.maps.*
import com.duoc.rotompedia.ui.maps.MapPoint
import com.duoc.rotompedia.ui.maps.MapViewport

/** Licensed community atlas, with approximate section hit areas projected separately from art.
 * Original section geometry and exact pilot IDs remain intact; overlaps require explicit choice.
 */
@Composable
fun HoennSectionMap(locations: List<MapLocation>, selectedLocationId: Int?,
    onLocationClick: (MapLocation) -> Unit, modifier: Modifier = Modifier,
    matchingLocationIds: Set<Int>? = null, mapHeight: Dp = 214.dp, focusRequest: Int = 0,
    fillViewport: Boolean = false) {
    val linked = remember(locations) { HoennSections.linked(locations) }
    val markers = remember(linked) { linked.distinctBy { it.second.id } }
    val orderedMarkers = remember(markers, selectedLocationId) {
        markers.sortedBy { if (it.second.id == selectedLocationId) 0 else 1 }
    }
    val labelPaint = remember { android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
    } }
    val density = LocalDensity.current
    val touchRadius = with(density) { 16.dp.toPx() }
    var overlappingLocations by remember { mutableStateOf<List<MapLocation>>(emptyList()) }
    val bitmap = ImageBitmap.imageResource(R.drawable.hoenn_atlas_cc0)
    var size by remember { mutableStateOf(IntSize.Zero) }
    var zoom by rememberSaveable { mutableFloatStateOf(1f) }
    var panX by rememberSaveable { mutableFloatStateOf(0f) }
    var panY by rememberSaveable { mutableFloatStateOf(0f) }
    var initialFramingApplied by rememberSaveable { mutableStateOf(false) }
    fun currentViewport(): MapViewport? = if (size.width > 0 && size.height > 0) {
        MapViewport.create(size.width.toFloat(), size.height.toFloat(),
            HoennAtlasProjection.WIDTH, HoennAtlasProjection.HEIGHT, zoom, panX, panY)
    } else null
    fun adopt(next: MapViewport) { zoom = next.zoom; panX = next.panX; panY = next.panY }
    fun focusSelection() {
        val section = linked.firstOrNull { it.second.id == selectedLocationId }?.first ?: return
        val bounds = HoennAtlasProjection.bounds(section)
        currentViewport()?.let { adopt(it.focusOn(bounds)) }
    }
    LaunchedEffect(selectedLocationId, linked, size, focusRequest) {
        if (selectedLocationId != null && size.width > 0 && size.height > 0) focusSelection()
    }
    val transform = rememberTransformableState { zoomDelta, drag, _ ->
        currentViewport()?.let { current ->
            val next = current.zoomAt(zoomDelta, MapPoint(size.width / 2f, size.height / 2f))
                .panBy(drag.x, drag.y)
            adopt(next)
        }
    }
    val surface = MaterialTheme.colorScheme.surfaceVariant
    val primary = MaterialTheme.colorScheme.primary
    val markerInk = MaterialTheme.colorScheme.onPrimary
    val labelBackground = MaterialTheme.colorScheme.surfaceContainer
    val labelInk = MaterialTheme.colorScheme.onSurface
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Atlas de Hoenn · cartografía provisional", style = MaterialTheme.typography.labelMedium)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End) {
                IconButton(onClick = {
                    currentViewport()?.let { adopt(it.zoomAt(1.5f,
                        MapPoint(size.width / 2f, size.height / 2f))) }
                }) { Icon(Icons.Default.Add, "Acercar") }
                IconButton(onClick = {
                    currentViewport()?.let { adopt(it.zoomAt(1f / 1.5f,
                        MapPoint(size.width / 2f, size.height / 2f))) }
                }) { Icon(Icons.Default.Remove, "Alejar") }
                if (selectedLocationId != null) {
                    TextButton(onClick = { focusSelection() }) { Text("Centrar zona") }
                }
                IconButton(onClick = { zoom = 1f; panX = 0f; panY = 0f }) {
                    Icon(Icons.Default.Refresh, "Restablecer vista")
                }
        }
        Canvas(Modifier.fillMaxWidth().height(mapHeight)
            .background(surface, RoundedCornerShape(12.dp))
            .clipToBounds().testTag("hoenn_atlas")
            .semantics {
                contentDescription = "Atlas de Hoenn. Marcadores aproximados siempre visibles. Pellizca para ampliar y ver nombres; arrastra para recorrer. También puedes elegir una zona desde Buscar zonas."
                stateDescription = if (zoom >= 1.8f) "Mapa ampliado con nombres de zonas" else "Vista general con marcadores"
            }
             .onSizeChanged { newSize ->
                 size = newSize
                if (fillViewport && !initialFramingApplied && newSize.width > 0 && newSize.height > 0) {
                    val xFit = newSize.width / HoennAtlasProjection.WIDTH
                    val yFit = newSize.height / HoennAtlasProjection.HEIGHT
                    zoom = (maxOf(xFit, yFit) / minOf(xFit, yFit)).coerceIn(1f, 5f)
                    initialFramingApplied = true
                }
                // A rotation or width change may reduce the permitted pan offset.
                if (newSize.width > 0 && newSize.height > 0) {
                    val corrected = currentViewport()
                    if (corrected != null) adopt(corrected)
                }
            }
            .pointerInput(linked, size, touchRadius) {
                detectTapGestures { tap ->
                    currentViewport()?.let { viewport ->
                        val nearMarkers = markers.filter { (section, _) ->
                            val point = viewport.toScreen(HoennAtlasProjection.fromGrid(
                                section.x + section.width / 2f, section.y + section.height / 2f))
                            val dx = point.x - tap.x; val dy = point.y - tap.y
                            dx * dx + dy * dy <= touchRadius * touchRadius
                        }.map { it.second }
                        val choices = nearMarkers.ifEmpty {
                            HoennAtlasProjection.hits(viewport, MapPoint(tap.x, tap.y), linked)
                        }
                        when (choices.size) {
                            0 -> Unit
                            1 -> onLocationClick(choices.first())
                            else -> overlappingLocations = choices
                        }
                    }
                }
            }
            .transformable(transform)) {
            val viewport = currentViewport() ?: return@Canvas
            val origin = viewport.toScreen(MapPoint(0f, 0f))
            clipRect {
                drawImage(bitmap, dstOffset = IntOffset(origin.x.roundToInt(), origin.y.roundToInt()),
                    dstSize = IntSize(viewport.renderedWidth.roundToInt().coerceAtLeast(1),
                        viewport.renderedHeight.roundToInt().coerceAtLeast(1)))
                // Same existing approximate section anchors for drawing AND hit testing.
                // Names are level-of-detail labels, never invented map coordinates.
                val occupied = mutableListOf<Rect>()
                labelPaint.textSize = with(density) { 11.sp.toPx() }
                labelPaint.color = android.graphics.Color.argb(255,
                    (labelInk.red * 255).toInt(), (labelInk.green * 255).toInt(), (labelInk.blue * 255).toInt())
                orderedMarkers.forEach { (section, location) ->
                        val center = HoennAtlasProjection.fromGrid(section.x + section.width / 2f,
                            section.y + section.height / 2f)
                        val point = viewport.toScreen(center)
                        if (point.x !in 0f..size.width.toFloat() || point.y !in 0f..size.height.toFloat()) return@forEach
                        val active = location.id == selectedLocationId
                        val radius = if (active) 6.dp.toPx() else 3.dp.toPx()
                        val alpha = if (matchingLocationIds != null && location.id !in matchingLocationIds && !active) .45f else 1f
                        drawCircle(primary.copy(alpha = alpha), radius, Offset(point.x, point.y))
                        drawCircle(markerInk.copy(alpha = alpha), radius, Offset(point.x, point.y), style = Stroke(1.3.dp.toPx()))
                        if (zoom >= 1.8f || active) {
                            val name = location.names["es"] ?: location.names["en"] ?: location.slug
                            val padding = 4.dp.toPx()
                            val width = labelPaint.measureText(name) + padding * 2
                            if (width > size.width) return@forEach
                            val left = (point.x - width / 2).coerceIn(0f, size.width - width)
                            val top = point.y + radius + 3.dp.toPx()
                            val box = Rect(left, top, left + width, top + labelPaint.textSize + padding * 2)
                            if (box.bottom <= size.height && occupied.none { it.overlaps(box) }) {
                                occupied += box
                                drawRoundRect(labelBackground, Offset(box.left, box.top), box.size,
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()))
                                drawContext.canvas.nativeCanvas.drawText(name, left + padding,
                                    top + padding - labelPaint.fontMetrics.ascent, labelPaint)
                            }
                        }
                }
            }
        }
        Text("Mapa recreado por Ztash · CC0. Selección aproximada por sectores; " +
            "usa Buscar zonas para elegir una ubicación exacta. No es la cartografía final.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (overlappingLocations.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { overlappingLocations = emptyList() },
            title = { Text("Hay varias zonas aquí") },
            text = {
                Column(Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState())) {
                    Text("Selecciona qué ruta o lugar quieres consultar.",
                        style = MaterialTheme.typography.bodySmall)
                    overlappingLocations.forEach { location ->
                        TextButton(onClick = {
                            overlappingLocations = emptyList()
                            onLocationClick(location)
                        }) {
                            Text(location.names["es"] ?: location.names["en"] ?: location.slug)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { overlappingLocations = emptyList() }) { Text("Cancelar") }
            }
        )
    }
}
