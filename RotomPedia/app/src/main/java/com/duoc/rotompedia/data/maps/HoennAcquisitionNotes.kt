package com.duoc.rotompedia.data.maps

data class AcquisitionNote(val title: String, val explanation: String, val sourceUrls: List<String>)

/** Sourced explanations for existing Emerald rows, not new encounters or inferred conditions.
 * Provenance and checked script predicates: docs/evidence/rc5/gift-context-sources.md.
 */
object HoennAcquisitionNotes {
    private val johtoIds = setOf(152, 155, 158)
    private val hoennIds = setOf(252, 255, 258)
    private const val SOURCE = "https://github.com/pret/pokeemerald/blob/18a8c35919243a267d59263fabfcc201a143e3f6/"
    private fun note(title: String, text: String, script: String) = AcquisitionNote(title, text,
        listOf("${SOURCE}data/maps/$script/scripts.inc"))

    private val johto = note("Inicial de Johto · recompensa por la Pokédex",
        "En Esmeralda, vuelve al laboratorio de Abedul en Villa Raíz con la Pokédex Nacional y las 200 especies requeridas de Hoenn registradas como obtenidas " +
            "(no basta con verlas; Jirachi y Deoxys no son necesarios). Como recompensa, eliges SOLO UNO entre Chikorita, Cyndaquil y Totodile, al Nv. 5. " +
            "No son los iniciales del comienzo de la aventura y superar la Liga por sí solo no basta.",
        "LittlerootTown_ProfessorBirchsLab")
    private val hoenn = note("Inicial de Hoenn · elige uno",
        "Al comenzar Esmeralda, elige a Treecko, Torchic o Mudkip de la bolsa de Abedul en la Ruta 101 para rescatarlo. " +
            "Después te permite conservar el Pokémon elegido como agradecimiento. Solo recibes uno de los tres.", "Route101")
    private val castform = note("Regalo del Instituto Meteorológico",
        "Un científico te entrega a Castform como agradecimiento tras expulsar al Equipo Aqua del Instituto Meteorológico de la Ruta 119. " +
            "Es un regalo único, no una aparición aleatoria.", "Route119_WeatherInstitute_2F")
    private val beldum = note("El Beldum de Máximo",
        "Después de entrar en el Hall de la Fama, visita la casa de Máximo en Ciudad Algaria y recoge la Poké Ball que ha dejado sobre la mesa. " +
            "Contiene un Beldum al Nv. 5; no se obtiene simplemente hablando con cualquier NPC.", "MossdeepCity_StevensHouse")
    private val wynaut = note("Huevo de Wynaut",
        "Una anciana de Pueblo Lavacalda te confía un Huevo para que lo lleves contigo y lo hagas eclosionar. " +
            "Necesitas un hueco libre en el equipo. Recibes el Huevo, no un Wynaut salvaje.", "LavaridgeTown")
    private val lileep = note("Restauración del Fósil Raíz",
        "Entrega un Fósil Raíz al científico de Devon S. A. en Ciudad Férrica. Sal y vuelve para recoger a Lileep. " +
            "La fuente lo agrupa como regalo, pero requiere restaurar el fósil correspondiente.", "RustboroCity_DevonCorp_2F")
    private val anorith = note("Restauración del Fósil Garra",
        "Entrega un Fósil Garra al científico de Devon S. A. en Ciudad Férrica. Sal y vuelve para recoger a Anorith. " +
            "La fuente lo agrupa como regalo, pero requiere restaurar el fósil correspondiente.", "RustboroCity_DevonCorp_2F")

    fun forEncounter(row: MapEncounter, method: String): AcquisitionNote? {
        if (row.versionId != 9) return null // No leakage into Ruby/Sapphire or remakes.
        return when {
            method == "gift" && row.areaId == 770 && row.pokemonId in johtoIds -> johto
            method == "gift" && row.areaId == 393 && row.pokemonId in hoennIds -> hoenn
            method == "gift" && row.areaId == 768 && row.pokemonId == 351 -> castform
            method == "gift" && row.areaId == 769 && row.pokemonId == 374 -> beldum
            method == "gift-egg" && row.areaId == 787 && row.pokemonId == 360 -> wynaut
            method == "gift" && row.areaId == 834 && row.pokemonId == 345 -> lileep
            method == "gift" && row.areaId == 834 && row.pokemonId == 347 -> anorith
            else -> null
        }
    }
}

object AtlasEncounterPresentation {
    private val randomFamilies = setOf(AtlasEncounterFamily.WALKING, AtlasEncounterFamily.HEADBUTT,
        AtlasEncounterFamily.ROCK_SMASH, AtlasEncounterFamily.SURF, AtlasEncounterFamily.FISHING)
    /** Slot weights are meaningful for random methods, not gifts, trades or fixed events. */
    fun usesRandomSlots(method: String): Boolean = AtlasEncounterMethods.family(method) in randomFamilies

    fun levelAndChance(row: MapEncounter, method: String): String {
        val levels = if (row.minLevel == row.maxLevel) "${row.minLevel}" else "${row.minLevel}–${row.maxLevel}"
        return (if (method == "gift-egg") "Eclosiona al Nv. $levels" else "Nv. $levels") +
            if (usesRandomSlots(method)) row.chance?.let { " · Peso de slot: $it%" }.orEmpty() else ""
    }
}
