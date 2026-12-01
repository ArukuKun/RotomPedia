package com.duoc.rotompedia

import com.duoc.rotompedia.data.maps.*
import org.junit.Assert.*
import org.junit.Test

class HoennAcquisitionNotesTest {
    private fun row(id: Int, area: Int = 770, version: Int = 9) =
        MapEncounter(1, area, version, id, 18, 1, null, 100, 5, 5, emptyList())

    @Test fun `Johto choice is a caught Hoenn dex reward in Emerald not an unconditional league gift`() {
        listOf(152, 155, 158).forEach { id ->
            val note = requireNotNull(HoennAcquisitionNotes.forEncounter(row(id), "gift"))
            assertTrue(note.explanation.contains("200"))
            assertTrue(note.explanation.contains("Pokédex Nacional"))
            assertTrue(note.explanation.contains("SOLO UNO"))
            assertTrue(note.explanation.contains("Jirachi y Deoxys"))
            assertTrue(note.explanation.contains("superar la Liga por sí solo no basta"))
        }
        listOf(6, 7, 26, 27).forEach { version ->
            assertNull(HoennAcquisitionNotes.forEncounter(row(152, version = version), "gift"))
        }
        assertNull(HoennAcquisitionNotes.forEncounter(row(252), "gift"))
        assertNull(HoennAcquisitionNotes.forEncounter(row(152, area = 393), "gift"))
        assertNull(HoennAcquisitionNotes.forEncounter(row(152), "walk"))
    }

    @Test fun `all eleven existing gift and egg rows have precise sourced context`() {
        val cases = listOf(252 to 393, 255 to 393, 258 to 393, 351 to 768, 374 to 769,
            152 to 770, 155 to 770, 158 to 770, 360 to 787, 345 to 834, 347 to 834)
        cases.forEach { (id, area) ->
            val note = requireNotNull(HoennAcquisitionNotes.forEncounter(row(id, area), if (id == 360) "gift-egg" else "gift"))
            assertTrue(note.sourceUrls.isNotEmpty())
            assertTrue(note.sourceUrls.all { it.startsWith("https://github.com/pret/pokeemerald/blob/18a8c35919243a267d59263fabfcc201a143e3f6/") })
        }
        assertNull(HoennAcquisitionNotes.forEncounter(row(273, 834), "npc-trade")) // Do not invent trade requirements.
        assertNull(HoennAcquisitionNotes.forEncounter(row(1), "gift"))
    }

    @Test fun `gift trade egg and fixed records never present a slot weight as an appearance chance`() {
        listOf("gift", "gift-egg", "npc-trade", "static", "unknown").forEach { method ->
            assertFalse(AtlasEncounterPresentation.levelAndChance(row(152), method).contains("100%"))
        }
        assertEquals("Eclosiona al Nv. 5", AtlasEncounterPresentation.levelAndChance(row(360, 787), "gift-egg"))
        assertEquals("Nv. 5 · Peso de slot: 100%", AtlasEncounterPresentation.levelAndChance(row(1), "walk"))
        assertEquals("Nv. 5–10 · Peso de slot: 25%",
            AtlasEncounterPresentation.levelAndChance(row(1).copy(maxLevel = 10, chance = 25), "surf"))
    }
}
