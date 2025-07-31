package com.example.expansionapp.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = Orange,
    onPrimary = TextPrimaryDark,
    primaryContainer = OrangeDark,
    onPrimaryContainer = TextPrimaryDark,

    secondary = OrangeLight,
    onSecondary = TextPrimary,
    secondaryContainer = OrangeDark,
    onSecondaryContainer = TextPrimaryDark,

    tertiary = Info,
    onTertiary = TextPrimaryDark,

    error = Error,
    onError = TextPrimaryDark,
    errorContainer = Error.copy(alpha = 0.12f),
    onErrorContainer = Error,

    background = BackgroundDark,
    onBackground = TextPrimaryDark,

    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = CardDark,
    onSurfaceVariant = TextSecondaryDark,

    outline = DividerDark,
    outlineVariant = DividerDark.copy(alpha = 0.5f),

    scrim = NavigationDark.copy(alpha = 0.32f),
    inverseSurface = SurfaceLight,
    inverseOnSurface = TextPrimary,
    inversePrimary = OrangeDark
)

private val LightColorScheme = lightColorScheme(
    primary = Orange,
    onPrimary = TextPrimaryDark,
    primaryContainer = Orange.copy(alpha = 0.12f),
    onPrimaryContainer = OrangeDark,

    secondary = OrangeLight,
    onSecondary = TextPrimaryDark,
    secondaryContainer = OrangeLight.copy(alpha = 0.12f),
    onSecondaryContainer = OrangeDark,

    tertiary = Info,
    onTertiary = TextPrimaryDark,

    error = Error,
    onError = TextPrimaryDark,
    errorContainer = Error.copy(alpha = 0.12f),
    onErrorContainer = Error,

    background = BackgroundLight,
    onBackground = TextPrimary,

    surface = SurfaceLight,
    onSurface = TextPrimary,
    surfaceVariant = CardLight,
    onSurfaceVariant = TextSecondary,

    outline = DividerLight,
    outlineVariant = DividerLight.copy(alpha = 0.5f),

    scrim = NavigationDark.copy(alpha = 0.32f),
    inverseSurface = SurfaceDark,
    inverseOnSurface = TextPrimaryDark,
    inversePrimary = OrangeLight
)

@Composable
fun ExpansionTheme(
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

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}