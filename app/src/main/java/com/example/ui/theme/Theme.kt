package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

private val AstraDarkColorScheme = darkColorScheme(
    primary = AstraDarkPrimary,
    onPrimary = AstraDarkOnPrimary,
    primaryContainer = AstraDarkPrimaryContainer,
    onPrimaryContainer = AstraDarkOnPrimaryContainer,
    secondary = AstraDarkSecondary,
    onSecondary = AstraDarkOnSecondary,
    secondaryContainer = AstraDarkSecondaryContainer,
    onSecondaryContainer = AstraDarkOnSecondaryContainer,
    tertiary = AstraDarkTertiary,
    onTertiary = AstraDarkOnTertiary,
    tertiaryContainer = AstraDarkTertiaryContainer,
    onTertiaryContainer = AstraDarkOnTertiaryContainer,
    background = AstraDarkBackground,
    onBackground = AstraDarkOnBackground,
    surface = AstraDarkSurface,
    onSurface = AstraDarkOnSurface,
    surfaceVariant = AstraDarkSurfaceVariant,
    onSurfaceVariant = AstraDarkOnSurfaceVariant,
    outline = AstraDarkOutline,
    outlineVariant = AstraDarkOutlineVariant,
    error = AstraCoralDark,
)

private val AstraLightColorScheme = lightColorScheme(
    primary = AstraLightPrimary,
    onPrimary = AstraLightOnPrimary,
    primaryContainer = AstraLightPrimaryContainer,
    onPrimaryContainer = AstraLightOnPrimaryContainer,
    secondary = AstraLightSecondary,
    onSecondary = AstraLightOnSecondary,
    secondaryContainer = AstraLightSecondaryContainer,
    onSecondaryContainer = AstraLightOnSecondaryContainer,
    tertiary = AstraLightTertiary,
    onTertiary = AstraLightOnTertiary,
    tertiaryContainer = AstraLightTertiaryContainer,
    onTertiaryContainer = AstraLightOnTertiaryContainer,
    background = AstraLightBackground,
    onBackground = AstraLightOnBackground,
    surface = AstraLightSurface,
    onSurface = AstraLightOnSurface,
    surfaceVariant = AstraLightSurfaceVariant,
    onSurfaceVariant = AstraLightOnSurfaceVariant,
    outline = AstraLightOutline,
    outlineVariant = AstraLightOutlineVariant,
    error = AstraCoral,
)

val LocalAstraGlass = staticCompositionLocalOf { LightAstraGlassPalette }
val LocalAstraGlassAlpha = staticCompositionLocalOf { 0.82f }
val LocalAstraReduceMotion = staticCompositionLocalOf { false }
val LocalAstraHapticsEnabled = staticCompositionLocalOf { true }

object AstraThemeTokens {
    val glass: AstraGlassPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalAstraGlass.current

    val glassAlpha: Float
        @Composable
        @ReadOnlyComposable
        get() = LocalAstraGlassAlpha.current

    val reduceMotion: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalAstraReduceMotion.current

    val hapticsEnabled: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalAstraHapticsEnabled.current
}

@Composable
fun AstraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    glassOpacity: Float = 0.82f,
    reduceMotion: Boolean = false,
    hapticsEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> AstraDarkColorScheme
        else -> AstraLightColorScheme
    }

    val baseGlass = if (darkTheme) DarkAstraGlassPalette else LightAstraGlassPalette
    val clampedOpacity = glassOpacity.coerceIn(0.45f, 0.96f)
    val tunedGlass = baseGlass.copy(
        glassSurface = baseGlass.glassSurface.copy(alpha = clampedOpacity),
        glassSurfaceStrong = baseGlass.glassSurfaceStrong.copy(alpha = (clampedOpacity + 0.12f).coerceAtMost(0.98f)),
    )

    CompositionLocalProvider(
        LocalAstraGlass provides tunedGlass,
        LocalAstraGlassAlpha provides clampedOpacity,
        LocalAstraReduceMotion provides reduceMotion,
        LocalAstraHapticsEnabled provides hapticsEnabled,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AstraTypography,
            shapes = AstraShapes,
            content = content,
        )
    }
}
