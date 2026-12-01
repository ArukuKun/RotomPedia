package com.duoc.rotompedia.ui.theme

import androidx.compose.ui.graphics.Color
import com.duoc.rotompedia.util.RotomForm

/** Approved brand swatches. Readable Material roles are derived from these, not copied by screens. */
data class RotomFormTokens(val primary: Color, val secondary: Color, val accent: Color,
    val lightBackground: Color, val darkFrame: Color)

fun rotomFormTokens(form: RotomForm): RotomFormTokens = when (form) {
    RotomForm.NORMAL -> RotomFormTokens(Color(0xFFB52B30), Color(0xFFDC4B16), Color(0xFF44BCEB), Color(0xFFF3FAFC), Color(0xFF8F292F))
    RotomForm.CALOR -> RotomFormTokens(Color(0xFF951B3C), Color(0xFFCF3558), Color(0xFFF79AAB), Color(0xFFFFF1F4), Color(0xFF751630))
    RotomForm.LAVADO -> RotomFormTokens(Color(0xFF225EAA), Color(0xFF3989D4), Color(0xFF83CFEB), Color(0xFFEFF7FC), Color(0xFF1D477B))
    RotomForm.FRIO -> RotomFormTokens(Color(0xFF2F6FAE), Color(0xFF7FD6F7), Color(0xFFD9F4FF), Color(0xFFF6FCFF), Color(0xFF244C7B))
    RotomForm.VENTILADOR -> RotomFormTokens(Color(0xFF347D98), Color(0xFF68B9D1), Color(0xFFB7E8F1), Color(0xFFF0FAFC), Color(0xFF245568))
    RotomForm.CORTE -> RotomFormTokens(Color(0xFF34734C), Color(0xFF68A74B), Color(0xFFA8D591), Color(0xFFF2F8EF), Color(0xFF235237))
}
