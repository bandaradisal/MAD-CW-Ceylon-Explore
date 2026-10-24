package com.ceylonexplorer.tourism.ui.theme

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

private val LightColorScheme = lightColorScheme(
    primary = TropicalGreen,
    onPrimary = SurfaceWhite,
    primaryContainer = TropicalGreen.copy(alpha = 0.12f),
    onPrimaryContainer = TropicalGreen,
    secondary = OceanTeal,
    onSecondary = SurfaceWhite,
    secondaryContainer = OceanTeal.copy(alpha = 0.12f),
    onSecondaryContainer = OceanTeal,
    tertiary = WarmGold,
    onTertiary = DarkCharcoal,
    tertiaryContainer = WarmGold.copy(alpha = 0.15f),
    onTertiaryContainer = DarkCharcoal,
    background = SoftIvory,
    onBackground = DarkCharcoal,
    surface = SurfaceWhite,
    onSurface = DarkCharcoal,
    surfaceVariant = SoftIvory,
    onSurfaceVariant = MutedGray,
    outline = LightOutline,
    error = CrimsonError,
    onError = SurfaceWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = TropicalGreenDark,
    onPrimary = DarkCharcoal,
    primaryContainer = TropicalGreenDark.copy(alpha = 0.2f),
    onPrimaryContainer = TropicalGreenDark,
    secondary = OceanTealDark,
    onSecondary = DarkCharcoal,
    secondaryContainer = OceanTealDark.copy(alpha = 0.2f),
    onSecondaryContainer = OceanTealDark,
    tertiary = WarmGoldDark,
    onTertiary = DarkCharcoal,
    tertiaryContainer = WarmGoldDark.copy(alpha = 0.25f),
    onTertiaryContainer = LightCharcoal,
    background = DarkIvoryBg,
    onBackground = LightCharcoal,
    surface = SurfaceDark,
    onSurface = LightCharcoal,
    surfaceVariant = CardSurfaceDark,
    onSurfaceVariant = MutedGrayDark,
    outline = DarkOutline,
    error = CrimsonErrorDark,
    onError = DarkCharcoal
)

@Composable
fun CeylonExplorerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep brand palette consistent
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
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = colorScheme.background.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}