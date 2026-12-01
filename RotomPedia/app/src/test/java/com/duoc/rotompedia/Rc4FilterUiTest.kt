package com.duoc.rotompedia

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.duoc.rotompedia.data.explorer.ExplorerFilter
import com.duoc.rotompedia.ui.screens.ExplorerFilterDialog
import com.duoc.rotompedia.ui.theme.RotompediaTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = android.app.Application::class)
class Rc4FilterUiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `draft confirmation does not apply cancellation discards and reset only changes draft`() {
        var applied by mutableStateOf(ExplorerFilter(query = "Pikachu", type = "electric"))
        var open by mutableStateOf(true)
        var applyCount = 0
        compose.setContent { RotompediaTheme {
            Button(onClick = { open = true }) { Text("Abrir") }
            if (open) ExplorerFilterDialog(applied, true, emptyList(), true,
                onDismiss = { open = false }, onApply = { applied = it; applyCount++; open = false })
        } }
        compose.onNodeWithText("Tipo", substring = false).performScrollTo().performClick()
        compose.onNodeWithText("Fuego", substring = false).performScrollTo().performClick()
        compose.onNodeWithText("Confirmar selección").performClick()
        compose.runOnIdle { assertEquals("electric", applied.type); assertEquals(0, applyCount) }
        compose.onNodeWithText("Cancelar").performClick()
        compose.onNodeWithText("Abrir").performClick()
        compose.onNodeWithText("Eléctrico", substring = false).assertExists()
        compose.onNodeWithText("Restablecer").performClick()
        compose.runOnIdle { assertEquals("Pikachu", applied.query); assertEquals("electric", applied.type) }
        compose.onNodeWithText("Aplicar y cerrar").performClick()
        compose.runOnIdle { assertEquals(ExplorerFilter(), applied); assertEquals(1, applyCount); assertFalse(open) }
    }

    @Test fun `type choices use full width list rows and last option remains selectable before applying`() {
        var applied = ExplorerFilter()
        compose.setContent { RotompediaTheme {
            ExplorerFilterDialog(applied, false, emptyList(), true, {}, { applied = it })
        } }
        compose.onNodeWithText("Tipo", substring = false).performScrollTo().performClick()
        val fire = compose.onNode(hasText("Fuego", substring = false) and isSelectable())
        val water = compose.onNode(hasText("Agua", substring = false) and isSelectable())
        fire.performScrollTo()
        val first = fire.getUnclippedBoundsInRoot()
        val second = water.getUnclippedBoundsInRoot()
        assertEquals(first.left, second.left)
        assertEquals(first.right, second.right)
        assertTrue(second.top >= first.bottom)
        compose.onNode(hasText("Hada", substring = false) and isSelectable()).performScrollTo().performClick()
        compose.runOnIdle { assertNull(applied.type) }
        compose.onNodeWithText("Confirmar selección").performClick()
        compose.onNodeWithText("Aplicar y cerrar").performClick()
        compose.runOnIdle { assertEquals("fairy", applied.type) }
    }

    @Test fun `icon only type badge keeps accessible name without a visible text label`() {
        compose.setContent { RotompediaTheme {
            com.duoc.rotompedia.ui.components.PokemonTypeBadge("grass", iconOnly = true)
        } }
        compose.onNodeWithText("Planta", substring = false).assertDoesNotExist()
        compose.onNodeWithContentDescription("Planta").assertIsDisplayed()
    }

    @Test fun `section back returns to filter menu without dismissing or applying the draft`() {
        var applied = ExplorerFilter(type = "electric")
        var dismissed = false
        var applyCount = 0
        compose.setContent { RotompediaTheme {
            ExplorerFilterDialog(applied, true, emptyList(), true,
                { dismissed = true }, { applied = it; applyCount++ })
        } }
        compose.onNodeWithText("Tipo", substring = false).performScrollTo().performClick()
        compose.onNode(hasText("Fuego", substring = false) and isSelectable()).performScrollTo().performClick()
        compose.onNodeWithContentDescription("Volver a las secciones de filtros").performClick()
        compose.onNodeWithText("Filtros de Pokémon").assertIsDisplayed()
        compose.runOnIdle { assertFalse(dismissed); assertEquals(0, applyCount); assertEquals("electric", applied.type) }
        compose.onNodeWithText("Categoría", substring = false).performScrollTo().performClick()
        compose.onNodeWithText("Confirmar selección").assertHasClickAction().performClick()
        compose.onNodeWithText("Tipo", substring = false).performScrollTo().performClick()
        compose.onNode(hasText("Fuego", substring = false) and isSelectable()).performScrollTo().assertIsSelected()
        compose.onNodeWithText("Confirmar selección").performClick()
        compose.onNodeWithText("Aplicar y cerrar").performClick()
        compose.runOnIdle { assertEquals(1, applyCount); assertEquals("fire", applied.type); assertFalse(dismissed) }
    }
}
