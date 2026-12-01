package com.duoc.rotompedia

import android.graphics.Bitmap
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.duoc.rotompedia.ui.components.RotomNavigationShell
import com.duoc.rotompedia.ui.components.navigateMainDestination
import com.duoc.rotompedia.ui.screens.RotomHomeScreen
import com.duoc.rotompedia.ui.screens.TypeChartScreen
import com.duoc.rotompedia.ui.theme.*
import com.duoc.rotompedia.util.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Production components in a device harness; does not claim account/upgrade acceptance. */
@RunWith(AndroidJUnit4::class)
class Rc5DeviceUiTest {
    @get:Rule val compose = createComposeRule()

    private fun capture(name: String) {
        compose.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val directory = File(instrumentation.targetContext.getExternalFilesDir(null), "rc5-evidence").apply { mkdirs() }
        val bitmap = instrumentation.uiAutomation.takeScreenshot()
        val variant = InstrumentationRegistry.getArguments().getString("evidenceVariant", "portrait")
        File(directory, "$variant-$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }

    @Test fun twelveThemesPersistIndependentlyWithoutResettingNavigation() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        RotomThemeManager.init(context)
        RotomAppearanceManager.init(context)
        val originalForm = RotomThemeManager.currentForm.value
        val originalMode = RotomAppearanceManager.mode.value
        lateinit var nav: NavHostController
        var observedSurface = androidx.compose.ui.graphics.Color.Unspecified
        try {
            compose.setContent { RotompediaTheme {
                observedSurface = MaterialTheme.colorScheme.surface
                nav = rememberNavController()
                RotomNavigationShell(nav) { padding ->
                    NavHost(nav, startDestination = "menu_principal_screen", modifier = Modifier.padding(padding)) {
                        composable("menu_principal_screen") { RotomHomeScreen({ nav.navigateMainDestination(it) }, {}) }
                        composable("type_chart") { TypeChartScreen { nav.popBackStack() } }
                    }
                }
            } }
            RotomForm.entries.forEach { form ->
                listOf(AppearanceMode.LIGHT, AppearanceMode.DARK).forEach { mode ->
                    compose.runOnIdle {
                        RotomThemeManager.setForm(context, form)
                        RotomAppearanceManager.setMode(context, mode)
                    }
                    compose.onNodeWithText("Accesos a tus herramientas").assertIsDisplayed()
                    compose.runOnIdle {
                        assertEquals(rotomPalette(form, mode == AppearanceMode.DARK).reading, observedSurface)
                        RotomThemeManager.init(context)
                        RotomAppearanceManager.init(context)
                        assertEquals(form, RotomThemeManager.currentForm.value)
                        assertEquals(mode, RotomAppearanceManager.mode.value)
                    }
                    capture("${form.name}-${mode.name}-home")
                    compose.onNodeWithContentDescription("Cambiar apariencia").performClick()
                    compose.onNodeWithText(mode.label, substring = false).performScrollTo().assertIsDisplayed()
                    capture("${form.name}-${mode.name}-appearance-dialog")
                    compose.onNodeWithText("Cerrar", substring = false).performClick()
                }
            }
            compose.runOnIdle { nav.navigate("type_chart") }
            compose.onNodeWithTag("type_corner").assertIsDisplayed()
            listOf(RotomForm.FRIO, RotomForm.VENTILADOR).forEach { form ->
                listOf(AppearanceMode.LIGHT, AppearanceMode.DARK).forEach { mode ->
                    compose.runOnIdle {
                        RotomThemeManager.setForm(context, form)
                        RotomAppearanceManager.setMode(context, mode)
                    }
                    compose.onNodeWithTag("type_column_normal").assertIsDisplayed()
                    compose.onNode(hasText("×1") and hasAnyAncestor(hasTestTag("type_cell_0_0")), useUnmergedTree = true)
                        .assertIsDisplayed()
                    compose.runOnIdle { assertEquals("type_chart", nav.currentDestination?.route) }
                    capture("${form.name}-${mode.name}-types")
                }
            }
        } finally {
            compose.runOnIdle {
                RotomThemeManager.setForm(context, originalForm)
                RotomAppearanceManager.setMode(context, originalMode)
            }
        }
    }
}
