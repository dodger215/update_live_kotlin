package com.ked.updates.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.luminance

private val DefaultPrimary = Color(0xFF00BFA5)

fun generateColorScheme(primaryColor: Color, isDark: Boolean): androidx.compose.material3.ColorScheme {
    val onPrimaryColor = if (primaryColor.luminance() > 0.5f) Color.Black else Color.White
    
    return if (isDark) {
        darkColorScheme(
            primary = primaryColor,
            onPrimary = onPrimaryColor,
            primaryContainer = primaryColor.copy(alpha = 0.3f),
            onPrimaryContainer = Color.White,
            secondary = primaryColor,
            onSecondary = onPrimaryColor,
            secondaryContainer = primaryColor.copy(alpha = 0.2f),
            onSecondaryContainer = Color.White,
            tertiary = primaryColor,
            surface = Color(0xFF121212),
            onSurface = Color.White,
            background = Color(0xFF121212),
            onBackground = Color.White
        )
    } else {
        lightColorScheme(
            primary = primaryColor,
            onPrimary = onPrimaryColor,
            primaryContainer = primaryColor.copy(alpha = 0.1f),
            onPrimaryContainer = primaryColor,
            secondary = primaryColor,
            onSecondary = onPrimaryColor,
            secondaryContainer = primaryColor.copy(alpha = 0.05f),
            onSecondaryContainer = primaryColor,
            tertiary = primaryColor,
            surface = Color.White,
            onSurface = Color.Black,
            background = Color(0xFFF8F8F8),
            onBackground = Color.Black
        )
    }
}

@Composable
fun UpdatesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accentColor: Int? = null,
    content: @Composable () -> Unit
) {
    val primaryColor = if (accentColor != null && accentColor != 0) Color(accentColor) else DefaultPrimary
    val colorScheme = generateColorScheme(primaryColor, darkTheme)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.surface.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
