package com.duoc.rotompedia.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Explore
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.duoc.rotompedia.ui.theme.*
import com.duoc.rotompedia.util.RotomThemeManager
import com.duoc.rotompedia.data.index.IndexEnvelope
import com.duoc.rotompedia.data.index.IndexPayload
import com.duoc.rotompedia.data.index.IndexValidator
import com.duoc.rotompedia.data.maps.*
import com.duoc.rotompedia.di.AppContainer
import com.duoc.rotompedia.ui.components.RotomCard
import com.duoc.rotompedia.ui.components.RotomScaffold
import com.duoc.rotompedia.ui.components.RotomAppearanceAction
import com.duoc.rotompedia.ui.components.RegionalAtlasHeader
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * First data-backed map entry: Hoenn / Emerald only. The old background image is explicitly
 * illustrative and has NO interactive positions until cartographic rights and mappings are audited.
 * Source encounters are authoritative for this edition; objects and unlisted games are NOT inferred.
 */
@Suppress("ProduceStateDoesNotAssignValue") // AGP 8.12.3 false positive: issuetracker 349411310; both producers assign value.
@Composable
fun VerifiedHoennMapScreen(onNavigateBack: () -> Unit, onPokemonClick: (Int) -> Unit,
    onRegionSelected: ((String) -> Unit)? = null) {
    val context = LocalContext.current
    val container = remember(context) { AppContainer.get(context) }
    var reload by remember { mutableIntStateOf(0) }
    var loadFailed by remember { mutableStateOf(false) }
    val catalogue by produceState<LocationCatalogue?>(null, reload) {
        value = try { container.hoennPilot.catalogue() }
        catch (e: Exception) { if (e is CancellationException) throw e; loadFailed = true; null }
    }
    val labels by produceState<Map<Int, LocationPokemonLabel>>(emptyMap()) {
        value = try {
            withContext(Dispatchers.IO) {
                val json = context.assets.open("pokemon-index.json").bufferedReader().use { it.readText() }
                val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
                val envelope = requireNotNull(moshi.adapter(IndexEnvelope::class.java).fromJson(json))
                val payload = requireNotNull(moshi.adapter(IndexPayload::class.java).fromJson(envelope.payloadJson))
                IndexValidator.validate(envelope, payload)
                LocationPokemonNames.fromNationalIndex(payload)
            }
        } catch (e: Exception) { if (e is CancellationException) throw e; emptyMap() }
    }
    var query by rememberSaveable { mutableStateOf("") }
    var withEncounters by rememberSaveable { mutableStateOf(true) }
    var categoryName by rememberSaveable { mutableStateOf(HoennEncounterCategory.ALL.name) }
    var showExplorer by rememberSaveable { mutableStateOf(false) }
    var mapFullscreen by rememberSaveable { mutableStateOf(false) }
    var selectedLocationId by rememberSaveable { mutableStateOf<Int?>(null) }
    var selectedAreaId by rememberSaveable { mutableStateOf<Int?>(null) }
    var focusedLocationId by rememberSaveable { mutableStateOf<Int?>(null) }
    var focusRequest by rememberSaveable { mutableIntStateOf(0) }
    var selectedQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategoryName by rememberSaveable { mutableStateOf(HoennEncounterCategory.ALL.name) }

    RotomScaffold("Mapa de Hoenn", onNavigateBack) {
        val current = catalogue
        if (current == null) {
            Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                if (!loadFailed) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(12.dp))
                    Text("Verificando los encuentros de Esmeralda…")
                } else {
                    Text("No se pudo abrir el catálogo de Esmeralda. Los datos no se mostrarán sin validar.")
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { loadFailed = false; reload++ }) { Text("Reintentar") }
                }
            }
        } else {
            val pilot = current.pilot
            val locations = remember(pilot) { pilot.locations.associateBy { it.id } }
            val methods = remember(pilot) { pilot.methods.associateBy { it.id } }
            val conditions = remember(pilot) { pilot.conditions.associateBy { it.id } }
            val encounterAreaCount = remember(pilot) { pilot.encounters.map { it.areaId }.distinct().size }
            val encounterVarietyCount = remember(pilot) { pilot.encounters.map { it.pokemonId }.distinct().size }
            val search = remember(current, labels) { HoennAreaSearch(current, labels) }
            val category = HoennEncounterCategory.entries.firstOrNull { it.name == categoryName }
                ?: HoennEncounterCategory.ALL
            val filtered = remember(search, query, withEncounters, category) {
                search.filter(query, category, withEncounters)
            }
            val supportedCategories = remember(pilot) {
                val sourcedMethods = pilot.encounters.map { it.methodId }.toSet()
                HoennEncounterCategory.entries.filter { categoryOption ->
                    categoryOption == HoennEncounterCategory.ALL || pilot.methods.any { method ->
                        method.id in sourcedMethods && categoryOption.includes(method.slug)
                    }
                }
            }
            LazyColumn(Modifier.fillMaxSize().padding(horizontal = 10.dp).testTag("hoenn_explorer"),
                contentPadding = PaddingValues(bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item(key = "map_and_filters") { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RegionalAtlasHeader("hoenn", onRegionSelected, Modifier.padding(top = 12.dp))
                RotomCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                        AtlasCount(current.pilot.areas.size, "zonas declaradas")
                        AtlasCount(encounterAreaCount, "con encuentros")
                        AtlasCount(encounterVarietyCount, "variedades")
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                     Button(onClick = { showExplorer = true }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Search, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Buscar zonas")
                    }
                    OutlinedButton(onClick = { mapFullscreen = true }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.OpenInFull, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ampliar mapa")
                    }
                }
                val highlightedLocationId = focusedLocationId ?: selectedLocationId
                    ?: selectedAreaId?.let { id -> pilot.areas.firstOrNull { it.id == id }?.locationId }
                val matchingLocationIds: Set<Int>? = null
                val selectMapLocation: (MapLocation) -> Unit = { location ->
                    mapFullscreen = false
                    focusedLocationId = location.id
                    focusRequest++
                    selectedQuery = ""
                    selectedCategoryName = HoennEncounterCategory.ALL.name
                    selectedAreaId = null
                    val matchingAreas = pilot.areas.filter { it.locationId == location.id }
                    if (matchingAreas.size == 1) {
                        selectedLocationId = null
                        selectedAreaId = matchingAreas.first().id
                    } else {
                        selectedLocationId = location.id
                    }
                }
                RotomCard(Modifier.fillMaxWidth()) {
                    HoennSectionMap(pilot.locations, highlightedLocationId, selectMapLocation,
                        Modifier.fillMaxWidth().padding(10.dp), matchingLocationIds, 280.dp, focusRequest)
                }
                if (mapFullscreen) {
                    Dialog(onDismissRequest = { mapFullscreen = false },
                        properties = DialogProperties(usePlatformDefaultWidth = false)) {
                        val form by RotomThemeManager.currentForm.collectAsState()
                        val palette = remember(form) { rotomPalette(form, true) }
                        val scheme = remember(palette) { palette.colorScheme(true) }
                        CompositionLocalProvider(LocalRotomPalette provides palette) {
                        MaterialTheme(colorScheme = scheme) {
                        RotomSystemBars(palette, scheme)
                        Surface(Modifier.fillMaxSize(), color = scheme.background) {
                            BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(12.dp)) {
                                val availableHeight = (maxHeight - 220.dp).coerceAtLeast(100.dp)
                                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically) {
                                         Text("Región de Hoenn", style = MaterialTheme.typography.titleLarge)
                                         TextButton(onClick = { mapFullscreen = false }) { Text("Cerrar") }
                                    }
                                    HoennSectionMap(pilot.locations, highlightedLocationId, selectMapLocation,
                                        Modifier.fillMaxWidth(), matchingLocationIds, availableHeight, focusRequest, fillViewport = true)
                                    OutlinedButton(onClick = { mapFullscreen = false; showExplorer = true }) {
                                        Icon(Icons.Default.Search, null, Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Buscar zonas")
                                    }
                                }
                            }
                        }
                        }
                        }
                    }
                }
                    RotomCard(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Default.Explore, null, tint = MaterialTheme.colorScheme.primary)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Tu próxima parada", style = MaterialTheme.typography.titleSmall)
                                Text("Toca una ruta, ciudad o cueva para consultar sus encuentros por edición. " +
                                    "Usa Buscar zonas para elegir una ubicación exacta; los datos de objetos siguen pendientes.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                } }
            }
            if (showExplorer) HoennSearchSheet(query, { query = it }, filtered, locations,
                supportedCategories, category, { categoryName = it.name }, withEncounters, { withEncounters = it },
                pilot.areas.size,
                onClear = { query = ""; categoryName = HoennEncounterCategory.ALL.name; withEncounters = true },
                onDismiss = { showExplorer = false }, onSelect = { area ->
                    focusedLocationId = area.locationId
                    focusRequest++
                    selectedQuery = query
                    selectedCategoryName = category.name
                    selectedLocationId = null
                    selectedAreaId = area.id
                    showExplorer = false
                })
            selectedLocationId?.let { id ->
                pilot.locations.firstOrNull { it.id == id }?.let { location ->
                    HoennLocationAreasSheet(location,
                        pilot.areas.filter { it.locationId == id },
                        current, onDismiss = { selectedLocationId = null },
                        onAreaClick = { selectedLocationId = null; selectedAreaId = it })
                }
            }
            selectedAreaId?.let { id ->
                pilot.areas.firstOrNull { it.id == id }?.let { area ->
                    HoennAreaSheet(area, locations[area.locationId], current.area(id, pilot.versionId),
                        search.encountersForArea(id, selectedQuery,
                            HoennEncounterCategory.valueOf(selectedCategoryName)),
                        methods, conditions, labels,
                        HoennEncounterCategory.valueOf(selectedCategoryName),
                        selectedQuery, onDismiss = { selectedAreaId = null },
                        onPokemonClick = { selectedAreaId = null; onPokemonClick(it) })
                }
            }
        }
    }
}

@Composable
private fun RowScope.AtlasCount(value: Int, label: String) {
    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HoennSearchSheet(query: String, onQueryChange: (String) -> Unit,
    results: List<HoennAreaResult>, locations: Map<Int, MapLocation>,
    categories: List<HoennEncounterCategory>, category: HoennEncounterCategory,
    onCategoryChange: (HoennEncounterCategory) -> Unit, withEncounters: Boolean,
    onWithEncountersChange: (Boolean) -> Unit, areaCount: Int, onClear: () -> Unit,
    onDismiss: () -> Unit, onSelect: (MapArea) -> Unit) {
    val positionedIds = remember(locations) {
        HoennSections.linked(locations.values.toList()).map { it.second.id }.toSet()
    }
    ModalBottomSheet(onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(.9f).imePadding().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Buscar zonas", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                TextButton(onClick = onDismiss) { Text("Cerrar") }
            }
            LazyColumn(Modifier.fillMaxWidth().weight(1f).testTag("hoenn_area_search"),
                contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item(key = "search_controls") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Elige una zona para centrar el mapa y abrir su ficha. Las posiciones son aproximadas.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(query, onValueChange = onQueryChange, modifier = Modifier.fillMaxWidth(),
                label = { Text("Buscar zona o Pokémon") }, singleLine = true)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories, key = { it.name }) { option ->
                    FilterChip(selected = category == option, onClick = { onCategoryChange(option) },
                        label = { Text(option.title) })
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = withEncounters, onCheckedChange = onWithEncountersChange)
                Text("Solo zonas con registros", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                TextButton(onClick = onClear) { Text("Limpiar") }
            }
            Text("${results.size} de $areaCount áreas declaradas", style = MaterialTheme.typography.labelMedium)
            }
            }
                if (results.isEmpty()) item { Text("Sin resultados verificados con estos filtros.") }
                items(results, key = { it.area.id }) { result ->
                    RotomCard(Modifier.fillMaxWidth(), onClick = { onSelect(result.area) }) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(areaDisplay(result.area, locations[result.area.locationId]),
                                fontWeight = FontWeight.SemiBold)
                            Text(if (result.recordCount > 0) "${result.varietyCount} variedades · ${result.recordCount} registros"
                                else "Sin registros en la fuente para Esmeralda (no significa área sin Pokémon)",
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (result.area.locationId !in positionedIds) Text("Ficha disponible · posición en preparación",
                                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

private fun areaDisplay(area: MapArea, location: MapLocation?): String {
    val base = location?.names?.get("es") ?: location?.names?.get("en") ?: location?.slug.orEmpty()
    val detail = area.names["es"] ?: area.names["en"] ?: area.identifier
    return if (detail.isBlank() || detail.equals(base, true) || detail.equals(location?.names?.get("en"), true)) base
    else "$base · $detail"
}

private fun methodDisplay(method: MapEncounterMethod?): String = AtlasEncounterMethods.displayName(
    method?.slug.orEmpty(), method?.names?.get("es") ?: method?.names?.get("en")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HoennAreaSheet(area: MapArea, location: MapLocation?, data: AreaEncounters,
    filtered: List<MapEncounter>, methods: Map<Int, MapEncounterMethod>,
    conditions: Map<Int, MapEncounterCondition>, labels: Map<Int, LocationPokemonLabel>,
    category: HoennEncounterCategory, query: String,
    onDismiss: () -> Unit, onPokemonClick: (Int) -> Unit) {
    // The edition is a property of encounter data, not of the Hoenn map itself.
    var selectedTab by rememberSaveable(area.id) { mutableIntStateOf(0) }
    var selectedVersion by rememberSaveable(area.id) { mutableIntStateOf(data.versionId) }
    var selectedMethod by rememberSaveable(area.id, selectedVersion) { mutableStateOf<Int?>(null) }
    val editionRows = remember(filtered, selectedVersion) { filtered.filter { it.versionId == selectedVersion } }
    val availableMethods = remember(editionRows, methods) { AtlasEncounterSelection.methods(editionRows, methods) }
    val visibleRows = remember(editionRows, selectedMethod) {
        editionRows.filter { selectedMethod == null || it.methodId == selectedMethod }
    }
    val families = remember(visibleRows, methods) {
        AtlasEncounterFamily.entries.mapNotNull { family ->
            val byMethod = visibleRows.filter { row ->
                AtlasEncounterMethods.family(methods[row.methodId]?.slug.orEmpty()) == family
            }.groupBy { it.methodId }.toSortedMap()
            if (byMethod.isEmpty()) null else family to byMethod
        }
    }
    ModalBottomSheet(onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        LazyColumn(Modifier.fillMaxWidth().padding(horizontal = 18.dp).testTag("atlas_encounters"),
            contentPadding = PaddingValues(bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item(key = "atlas_header") {
                Text(areaDisplay(area, location), style = MaterialTheme.typography.titleLarge)
                Text("Región de Hoenn · encuentros según edición", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
                AtlasEditionSelector(AtlasEditions.hoenn, selectedVersion, onSelect = { selectedVersion = it })
                Spacer(Modifier.height(8.dp))
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 },
                        text = { Text("Pokémon") })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 },
                        text = { Text("Objetos / NPC") })
                }
                Spacer(Modifier.height(12.dp))
                if (selectedTab == 0) {
                    Text("${visibleRows.size} registros · ${category.title}",
                        style = MaterialTheme.typography.bodySmall)
                    if (availableMethods.isNotEmpty()) LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item { FilterChip(selected = selectedMethod == null, onClick = { selectedMethod = null }, label = { Text("Todos") }) }
                        items(availableMethods, key = { it.id }) { method ->
                            FilterChip(selected = selectedMethod == method.id, onClick = { selectedMethod = method.id },
                                label = { Text(methodDisplay(method)) })
                        }
                    }
                    if (query.isNotBlank()) Text("Filtro de búsqueda: ${query.trim()}",
                        style = MaterialTheme.typography.labelSmall)
                    Text(if (visibleRows.any { AtlasEncounterPresentation.usesRandomSlots(methods[it.methodId]?.slug.orEmpty()) })
                        "Cada método tiene sus propios encuentros. Los porcentajes aleatorios son pesos de slot, no una tasa de captura."
                        else if (visibleRows.any { AtlasEncounterMethods.family(methods[it.methodId]?.slug.orEmpty()) == AtlasEncounterFamily.GIFT })
                            "Los regalos, huevos e intercambios requieren condiciones concretas; no son apariciones aleatorias."
                        else "Consulta las condiciones de este encuentro; un registro no garantiza que esté disponible durante toda la aventura.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (selectedTab == 0) {
                if (visibleRows.isEmpty()) item(key = "atlas_empty_encounters") {
                    Text(if (selectedVersion != data.versionId || data.coverage != AreaCoverage.AVAILABLE)
                        "No hay registros de encuentros verificados para esta zona y edición. " +
                            "Eso no demuestra que no existan Pokémon aquí."
                        else "No hay resultados con los filtros activos. Prueba otra búsqueda o método.",
                        style = MaterialTheme.typography.bodySmall)
                }
                families.forEach { (family, byMethod) ->
                    item(key = "family_${family.name}") {
                        Spacer(Modifier.height(4.dp))
                        Text(family.title, style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary)
                    }
                    byMethod.forEach { (methodId, encounters) ->
                        val methodSlug = methods[methodId]?.slug.orEmpty()
                        val acquisitionNotes = encounters.mapNotNull { HoennAcquisitionNotes.forEncounter(it, methodSlug) }.distinct()
                        item(key = "method_$methodId") {
                            Text(methodDisplay(methods[methodId]), fontWeight = FontWeight.SemiBold)
                            data.methodRates.firstOrNull { it.methodId == methodId && AtlasEncounterPresentation.usesRandomSlots(methodSlug) }?.let { rate ->
                                Text("Frecuencia de activación del método: ${rate.rate}%",
                                     style = MaterialTheme.typography.labelSmall)
                            }
                            if (family == AtlasEncounterFamily.GIFT) {
                                acquisitionNotes.forEach { note ->
                                    AcquisitionNoteCard(note)
                                }
                                if (acquisitionNotes.isEmpty()) Text("El requisito concreto de esta entrega o intercambio todavía no está documentado.",
                                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        items(encounters, key = { it.id }) { encounter ->
                            val pokemon = labels[encounter.pokemonId]
                            RotomCard(onClick = { onPokemonClick(encounter.pokemonId) },
                                modifier = Modifier.fillMaxWidth()) {
                                Row(Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    PokemonImage(encounter.pokemonId, pokemon?.name, Modifier.size(56.dp))
                                    Column(Modifier.weight(1f)) {
                                    Text(pokemon?.let {
                                        "#${it.nationalNumber.toString().padStart(3, '0')} · ${it.name}"
                                    } ?: "Variedad de ID interno ${encounter.pokemonId}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold)
                                     Text(AtlasEncounterPresentation.levelAndChance(encounter, methodSlug),
                                        style = MaterialTheme.typography.bodySmall)
                                    encounter.conditionIds.forEach { id ->
                                        conditions[id]?.let { condition ->
                                            val value = condition.names["es"] ?: condition.names["en"] ?: condition.slug
                                            Text("Condición: $value",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                item(key = "atlas_no_items") {
                    Text("Objetos y regalos de NPC", style = MaterialTheme.typography.titleMedium)
                    Text("Todavía no hay una fuente auditada de objetos para esta zona " +
                        "y edición. No significa que la zona no tenga objetos.",
                        style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("Cuando se incorporen datos verificables, separaremos objetos " +
                        "recogidos, ocultos, regalos de NPC, recompensas y eventos, " +
                        "cada uno con su edición y forma de obtención.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
internal fun AcquisitionNoteCard(note: AcquisitionNote) {
    var expanded by rememberSaveable(note.title, note.explanation) { mutableStateOf(false) }
    Surface(color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(note.title, style = MaterialTheme.typography.titleSmall)
            if (expanded) Text(note.explanation, style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = { expanded = !expanded }) {
                Text(if (expanded) "Ver menos información" else "Ver más información")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HoennLocationAreasSheet(location: MapLocation, areas: List<MapArea>,
    catalogue: LocationCatalogue, onDismiss: () -> Unit, onAreaClick: (Int) -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
            Text(location.names["es"] ?: location.names["en"] ?: location.slug,
                style = MaterialTheme.typography.titleLarge)
            Text("Subáreas del mapa de Hoenn · sus datos dependen de la edición.",
                style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(12.dp))
        }
        LazyColumn(contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (areas.isEmpty()) item {
                Text("No hay subáreas que coincidan con los filtros actuales en esta ubicación. " +
                    "Puedes limpiar la búsqueda para revisar su cobertura.")
            }
            items(areas, key = { it.id }) { area ->
                val encounter = catalogue.area(area.id, catalogue.pilot.versionId)
                RotomCard(onClick = { onAreaClick(area.id) }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(areaDisplay(area, location), fontWeight = FontWeight.SemiBold)
                        Text(if (encounter.coverage == AreaCoverage.AVAILABLE)
                            "${encounter.encounters.size} registros verificados"
                            else "Sin registros disponibles en la fuente",
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
