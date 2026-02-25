package com.example.gastromatch.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val GastroColorScheme = darkColorScheme(
    primary = GastroPrimary,
    secondary = GastroSecondary,
    tertiary = GastroAccent,
    background = GastroDark,
    surface = GastroDarkSurface,
    surfaceVariant = GastroDarkCard,
    onPrimary = GastroOnDark,
    onSecondary = GastroOnDark,
    onTertiary = GastroDark,
    onBackground = GastroOnDark,
    onSurface = GastroOnDark,
    onSurfaceVariant = GastroOnDark
)

@Composable
fun GastroMatchTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = GastroDark.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = GastroColorScheme,
        typography = Typography,
        content = content
    )
}