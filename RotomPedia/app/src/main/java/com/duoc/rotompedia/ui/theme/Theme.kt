package com.duoc.rotompedia.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.duoc.rotompedia.util.RotomAppearanceManager
import com.duoc.rotompedia.util.RotomThemeManager

@Composable
fun RotompediaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val form by RotomThemeManager.currentForm.collectAsState()
    val appearance by RotomAppearanceManager.mode.collectAsState()
    val dark = appearance.isDark(darkTheme)
    val palette = remember(form, dark) { rotomPalette(form, dark) }
    val scheme = remember(palette, dark) { palette.colorScheme(dark) }
    RotomSystemBars(palette, scheme)

    CompositionLocalProvider(LocalRotomPalette provides palette) {
        MaterialTheme(colorScheme = scheme, typography = Typography, content = content)
    }
}
