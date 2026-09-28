package com.oleshchuk.teamties.core.theme.components

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private var lightIconsRequests = 0

@Composable
fun LightStatusBarIcons() {
    val view = LocalView.current
    if (view.isInEditMode) return
    val isDarkTheme = isSystemInDarkTheme()
    DisposableEffect(view, isDarkTheme) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        lightIconsRequests++
        controller?.isAppearanceLightStatusBars = false
        onDispose {
            lightIconsRequests--
            if (lightIconsRequests == 0) {
                controller?.isAppearanceLightStatusBars = !isDarkTheme
            }
        }
    }
}
