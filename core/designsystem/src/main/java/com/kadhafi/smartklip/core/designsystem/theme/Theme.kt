package com.kadhafi.smartklip.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalReduceGlassEffect = staticCompositionLocalOf { false }

/**
 * Root theme for Smart Klip combining Warm Minimalism tokens and Material 3 color schemes.
 */
@Composable
fun SmartKlipTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    reduceGlassEffect: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkSmartKlipColors else LightSmartKlipColors
    val materialScheme =
        if (darkTheme) {
            darkColorScheme(
                primary = colors.accentPillBg,
                onPrimary = colors.accentPillInk,
                background = colors.canvasBackground,
                onBackground = colors.inkPrimary,
                surface = colors.cardSurface,
                onSurface = colors.inkPrimary,
                surfaceVariant = colors.cardSurfaceAlt,
                onSurfaceVariant = colors.inkSecondary,
                outline = colors.hairlineBorder,
            )
        } else {
            lightColorScheme(
                primary = colors.accentPillBg,
                onPrimary = colors.accentPillInk,
                background = colors.canvasBackground,
                onBackground = colors.inkPrimary,
                surface = colors.cardSurface,
                onSurface = colors.inkPrimary,
                surfaceVariant = colors.cardSurfaceAlt,
                onSurfaceVariant = colors.inkSecondary,
                outline = colors.hairlineBorder,
            )
        }

    CompositionLocalProvider(
        LocalSmartKlipColors provides colors,
        LocalReduceGlassEffect provides reduceGlassEffect,
    ) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = SmartKlipTypography,
            content = content,
        )
    }
}

object SmartKlipTheme {
    val colors: SmartKlipColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSmartKlipColors.current
}
