package com.duoc.rotompedia.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat

private fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.takeUnless { it === this }?.activity()
    else -> null
}

/** Apply the same semantic roles to the current activity or full-screen dialog window. */
@Composable
internal fun RotomSystemBars(palette: RotomPalette, scheme: ColorScheme) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        val window = (view.parent as? DialogWindowProvider)?.window ?: view.context.activity()?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            @Suppress("DEPRECATION")
            window.statusBarColor = palette.frame.toArgb()
            // Android 7.1 has no dark navigation glyphs; keep its system strip readable.
            @Suppress("DEPRECATION")
            window.navigationBarColor = (if (Build.VERSION.SDK_INT < 26) Color.Black else scheme.surfaceContainer).toArgb()
            controller.isAppearanceLightStatusBars = palette.onFrame.luminance() < .5f
            controller.isAppearanceLightNavigationBars = RotomColors.inkOn(scheme.surfaceContainer).luminance() < .5f
            if (Build.VERSION.SDK_INT >= 29) window.isNavigationBarContrastEnforced = false
        }
    }
}
