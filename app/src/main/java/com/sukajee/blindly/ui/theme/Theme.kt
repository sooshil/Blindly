package com.sukajee.blindly.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = BlindlyDarkPrimary,
    onPrimary = BlindlyDarkOnPrimary,
    primaryContainer = BlindlyDarkPrimaryContainer,
    onPrimaryContainer = BlindlyDarkOnPrimaryContainer,
    secondary = BlindlyDarkSecondary,
    onSecondary = BlindlyDarkOnSecondary,
    secondaryContainer = BlindlyDarkSecondaryContainer,
    onSecondaryContainer = BlindlyDarkOnSecondaryContainer,
    tertiary = BlindlyDarkTertiary,
    onTertiary = BlindlyDarkOnTertiary,
    tertiaryContainer = BlindlyDarkTertiaryContainer,
    onTertiaryContainer = BlindlyDarkOnTertiaryContainer,
    error = BlindlyDarkError,
    errorContainer = BlindlyDarkErrorContainer,
    background = BlindlyDarkBackground,
    onBackground = BlindlyDarkOnBackground,
    surface = BlindlyDarkSurface,
    onSurface = BlindlyDarkOnSurface,
    surfaceVariant = BlindlyDarkSurfaceVariant,
    onSurfaceVariant = BlindlyDarkOnSurfaceVariant,
    outline = BlindlyDarkOutline
)

private val LightColorScheme = lightColorScheme(
    primary = BlindlyPrimary,
    onPrimary = BlindlyOnPrimary,
    primaryContainer = BlindlyPrimaryContainer,
    onPrimaryContainer = BlindlyOnPrimaryContainer,
    secondary = BlindlySecondary,
    onSecondary = BlindlyOnSecondary,
    secondaryContainer = BlindlySecondaryContainer,
    onSecondaryContainer = BlindlyOnSecondaryContainer,
    tertiary = BlindlyTertiary,
    onTertiary = BlindlyOnTertiary,
    tertiaryContainer = BlindlyTertiaryContainer,
    onTertiaryContainer = BlindlyOnTertiaryContainer,
    error = BlindlyError,
    errorContainer = BlindlyErrorContainer,
    background = BlindlyBackground,
    onBackground = BlindlyOnBackground,
    surface = BlindlySurface,
    onSurface = BlindlyOnSurface,
    surfaceVariant = BlindlySurfaceVariant,
    onSurfaceVariant = BlindlyOnSurfaceVariant,
    outline = BlindlyOutline
)

@Composable
fun BlindlyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
