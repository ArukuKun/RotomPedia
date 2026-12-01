package com.duoc.rotompedia

import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.duoc.rotompedia.di.AppContainer
import com.duoc.rotompedia.util.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.security.MessageDigest

/** Read-only production navigation. Never creates, edits or deletes account/team data. */
@RunWith(AndroidJUnit4::class)
class Rc5AppAppearanceTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private fun tab(label: String) = compose.onNode(hasText(label) and hasAnyAncestor(hasTestTag("rotom_global_nav")))

    private fun personalDataDigest(): List<String> = runBlocking(Dispatchers.IO) {
        val db = AppContainer.get(context).database.openHelper.readableDatabase
        listOf("usuarios", "equipos", "miembros_equipo", "favoritos").map { table ->
            val rows = mutableListOf<String>()
            db.query("SELECT * FROM `$table`").use { cursor ->
                while (cursor.moveToNext()) rows += (0 until cursor.columnCount).joinToString("|") {
                    if (cursor.isNull(it)) "<null>" else cursor.getString(it)
                }
            }
            MessageDigest.getInstance("SHA-256").digest(rows.sorted().joinToString("\n").toByteArray())
                .joinToString("") { "%02x".format(it) }
        }
    }

    private fun capture(name: String) {
        compose.waitForIdle()
        val directory = File(context.getExternalFilesDir(null), "rc5-evidence").apply { mkdirs() }
        val bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        val variant = InstrumentationRegistry.getArguments().getString("evidenceVariant", "portrait")
        File(directory, "$variant-$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }

    @Test fun appearanceRecreationAndReadOnlyRoutesPreservePersonalData() {
        val container = AppContainer.get(context)
        compose.waitUntil(20_000) { container.sessions.session.value.restored }
        assertNotNull("Requires an existing remembered account; never changes its session", container.sessions.session.value.username)
        val username = container.sessions.session.value.username
        val before = personalDataDigest()
        val originalForm = RotomThemeManager.currentForm.value
        val originalMode = RotomAppearanceManager.mode.value
        try {
            tab("Inicio").performClick()
            compose.onNodeWithTag("rotom_home_destinations").performScrollToNode(hasText("Tabla de tipos"))
            compose.onNodeWithText("Tabla de tipos", substring = false).performClick()
            listOf(AppearanceMode.DARK, AppearanceMode.LIGHT).forEach { mode ->
                compose.onNodeWithContentDescription("Cambiar apariencia").performClick()
                compose.onNodeWithText(mode.label, substring = false).performClick()
                compose.onNodeWithText("Cerrar", substring = false).performClick()
                compose.onNodeWithTag("type_corner").assertIsDisplayed()
                compose.runOnIdle { RotomThemeManager.setForm(context, RotomForm.FRIO) }
                compose.activityRule.scenario.recreate()
                compose.onNodeWithTag("type_corner").assertIsDisplayed()
                compose.runOnIdle {
                    assertEquals(mode, RotomAppearanceManager.mode.value)
                    assertEquals(RotomForm.FRIO, RotomThemeManager.currentForm.value)
                    assertEquals(username, container.sessions.session.value.username)
                }
                capture("app-${mode.name}-types-recreated")
                tab("Pokédex").performClick()
                compose.onNodeWithContentDescription("Cambiar apariencia").assertHasClickAction()
                compose.onNodeWithContentDescription("Filtrar Pokémon").performClick()
                compose.onNodeWithText("Tipo", substring = false).performScrollTo().performClick()
                compose.onNode(hasText("Fuego", substring = false) and isSelectable()).performScrollTo().performClick()
                capture("app-${mode.name}-filter-draft")
                pressBack()
                compose.onNodeWithText("Filtros de Pokémon").assertDoesNotExist()
                tab("Equipos").performClick()
                compose.onNodeWithContentDescription("Cambiar apariencia").assertHasClickAction()
                capture("app-${mode.name}-teams-readonly")
                tab("Inicio").performClick()
                compose.onNodeWithText("Accesos a tus herramientas").assertIsDisplayed()
                compose.onNodeWithTag("rotom_home_destinations").performScrollToNode(hasText("Tabla de tipos"))
                compose.onNodeWithText("Tabla de tipos", substring = false).performClick()
            }
            assertEquals("Accounts, teams, member values and favorites must remain byte-for-byte equivalent", before, personalDataDigest())
            File(context.getExternalFilesDir(null), "rc5-evidence/personal-data-preserved.txt")
                .writeText("usuarios/equipos/miembros_equipo/favoritos: before == after (SHA-256 per table); session unchanged.\nNo personal records are included in this evidence.\n")
        } finally {
            compose.runOnIdle {
                RotomThemeManager.setForm(context, originalForm)
                RotomAppearanceManager.setMode(context, originalMode)
            }
        }
    }
}
