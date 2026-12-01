package com.duoc.rotompedia.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.duoc.rotompedia.ui.theme.LocalRotomPalette

/** The header is part of the device shell, not a reading surface. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RotomPageTopBar(title: @Composable () -> Unit, navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {}) {
    val palette = MaterialTheme.colorScheme
    val frame = LocalRotomPalette.current.frame
    val onFrame = LocalRotomPalette.current.onFrame
    MaterialTheme(colorScheme = palette.copy(onSurface = onFrame, onSurfaceVariant = onFrame, primary = onFrame)) {
        TopAppBar(title = title, navigationIcon = navigationIcon, actions = {
            actions()
            RotomAppearanceAction()
            MaterialTheme(colorScheme = palette) { RotomFaceAction() }
        },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = frame, titleContentColor = onFrame,
                navigationIconContentColor = onFrame, actionIconContentColor = onFrame))
    }
}
