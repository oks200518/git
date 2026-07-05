package com.codex.app.ui.theme

import android.app.Activity
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// === 亮色：米色极简 ===
private val LightColorScheme = lightColorScheme(
    primary = BeigePrimary,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = BeigePrimaryLight,
    secondary = AccentAmber,
    tertiary = AccentSage,
    background = CreamBackground,
    surface = CreamSurface,
    surfaceVariant = CreamSurfaceHover,
    onBackground = WarmTextPrimary,
    onSurface = WarmTextPrimary,
    onSurfaceVariant = WarmTextSecondary,
    error = AccentRose
)

// === 暗色：深棕 ===
private val DarkColorScheme = darkColorScheme(
    primary = BeigePrimaryLight,
    onPrimary = Color(0xFF3D3529),
    primaryContainer = BeigePrimaryDark,
    secondary = AccentAmber,
    tertiary = AccentSage,
    background = DarkBg,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceHover,
    onBackground = DarkTextPrimary,
    onSurface = DarkTextPrimary,
    onSurfaceVariant = DarkTextSecondary,
    error = AccentRose
)

@Composable
fun CodexTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view)
                .isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
