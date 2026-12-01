package com.duoc.rotompedia

import androidx.compose.ui.graphics.Color
import com.duoc.rotompedia.ui.theme.*
import com.duoc.rotompedia.util.RotomForm
import com.duoc.rotompedia.util.TypeEffectiveness
import com.duoc.rotompedia.util.getTipoColor
import com.duoc.rotompedia.util.getTipoHeaderColor
import org.junit.Assert.*
import org.junit.Test

class Rc5PaletteTest {
    @Test fun `quadruple multiplier uses a distinct magenta with readable white ink in both themes`() {
        listOf(false, true).forEach { dark ->
            val critical = effectivenessStyle(4.0, dark)
            assertEquals(Color.White, critical.ink)
            assertNotEquals(effectivenessStyle(2.0, dark).background, critical.background)
            assertTrue(critical.background.red > critical.background.green * 2)
            assertTrue(critical.background.blue > critical.background.green * 2)
            assertTrue(contrastRatio(critical.background, critical.ink) >= 4.5)
        }
    }
    @Test fun `cached presentations preserve AA colors and reuse common multiplier styles`() {
        TypeEffectiveness.ALL_TYPES.forEach { type ->
            assertEquals(readableColor(getTipoColor(type), Color.White, 4.5), getTipoHeaderColor(type))
            assertEquals(getTipoHeaderColor(type), getTipoHeaderColor(type.uppercase(java.util.Locale.ROOT)))
        }
        listOf(false, true).forEach { dark ->
            listOf(0.0, .25, .5, 1.0, 2.0, 4.0).forEach { multiplier ->
                assertSame(effectivenessStyle(multiplier, dark), effectivenessStyle(multiplier, dark))
            }
        }
        assertEquals("×3.0", effectivenessStyle(3.0, false).label)
    }
    @Test fun `twelve themes have AA text button selection and control roles`() {
        RotomForm.entries.forEach { form -> listOf(false, true).forEach { dark ->
            val palette = rotomPalette(form, dark)
            val scheme = palette.colorScheme(dark)
            listOf(palette.reading, palette.raised).forEach { background ->
                listOf(scheme.onSurface, scheme.onSurfaceVariant, scheme.primary, scheme.secondary, scheme.tertiary).forEach { ink ->
                    assertTrue("$form dark=$dark text contrast ${contrastRatio(ink, background)}", contrastRatio(ink, background) >= 4.5)
                }
                assertTrue("$form control border", contrastRatio(scheme.outline, background) >= 3.0)
            }
            listOf(scheme.primary to scheme.onPrimary, scheme.secondary to scheme.onSecondary,
                scheme.tertiary to scheme.onTertiary, scheme.primaryContainer to scheme.onPrimaryContainer,
                palette.frame to palette.onFrame).forEach { (background, ink) ->
                assertTrue("$form dark=$dark filled control", contrastRatio(ink, background) >= 4.5)
            }
        } }
    }

    @Test fun `approved brand swatches remain central and cold differs from fan`() {
        assertEquals(Color(0xFF2F6FAE), rotomFormTokens(RotomForm.FRIO).primary)
        assertEquals(Color(0xFF7FD6F7), rotomFormTokens(RotomForm.FRIO).secondary)
        assertNotEquals(rotomFormTokens(RotomForm.FRIO), rotomFormTokens(RotomForm.VENTILADOR))
        assertEquals(6, RotomForm.entries.map { rotomFormTokens(it).primary }.distinct().size)
        RotomForm.entries.forEach {
            assertEquals(rotomFormTokens(it).primary, it.primaryColor)
            assertEquals(rotomFormTokens(it).accent, it.accentColor)
        }
    }

    @Test fun `dark surfaces are designed neutrals not white cards or inverted light backgrounds`() {
        RotomForm.entries.forEach { form ->
            val dark = rotomPalette(form, true)
            assertEquals(Color(0xFF121C23), dark.reading)
            assertEquals(Color(0xFF202E38), dark.raised)
            assertEquals(Color(0xFFE5F1F5), dark.ink)
            assertEquals(Color(0xFFB2C6CF), dark.muted)
            assertEquals(Color(0xFF354B57), dark.outlineVariant)
            assertNotEquals(Color.White, dark.raised)
        }
        assertEquals(Color(0xFF8F292F), rotomPalette(RotomForm.NORMAL, true).frame)
    }

    @Test fun `type and multiplier presentation has readable inks without altering combat rules`() {
        TypeEffectiveness.ALL_TYPES.forEach { type ->
            assertTrue(type, contrastRatio(getTipoColor(type), RotomColors.inkOn(getTipoColor(type))) >= 4.5)
            val header = getTipoHeaderColor(type)
            assertTrue("$type white table icon and label in both appearances", contrastRatio(Color.White, header) >= 4.5)
        }
        listOf(false, true).forEach { dark -> listOf(0.0, .25, .5, 1.0, 2.0, 4.0).forEach { multiplier ->
            val style = effectivenessStyle(multiplier, dark)
            assertTrue(style.label, contrastRatio(style.ink, style.background) >= 4.5)
        } }
        assertEquals("×1", effectivenessStyle(1.0, false).label)
        assertEquals("×¼", effectivenessStyle(.25, true).label)
        assertEquals(4f, TypeEffectiveness.getDualMultiplier("fire", "grass", "steel"), 0f)
        assertEquals(.25f, TypeEffectiveness.getDualMultiplier("fire", "water", "dragon"), 0f)
    }
}
