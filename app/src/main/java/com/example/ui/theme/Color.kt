package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Light — Porcelain Glass Palette
val AstraLightPrimary = Color(0xFF2563EB)
val AstraLightOnPrimary = Color(0xFFFFFFFF)
val AstraLightPrimaryContainer = Color(0xFFDBEAFE)
val AstraLightOnPrimaryContainer = Color(0xFF102A6B)

val AstraLightSecondary = Color(0xFF4F46E5)
val AstraLightOnSecondary = Color(0xFFFFFFFF)
val AstraLightSecondaryContainer = Color(0xFFE0E7FF)
val AstraLightOnSecondaryContainer = Color(0xFF1E1B4B)

val AstraLightTertiary = Color(0xFF0D9488)
val AstraLightOnTertiary = Color(0xFFFFFFFF)
val AstraLightTertiaryContainer = Color(0xFFCCFBF1)
val AstraLightOnTertiaryContainer = Color(0xFF0B3B36)

val AstraLightBackground = Color(0xFFF3F6FB)
val AstraLightOnBackground = Color(0xFF0F172A)
val AstraLightSurface = Color(0xFFFFFFFF)
val AstraLightOnSurface = Color(0xFF0F172A)
val AstraLightSurfaceVariant = Color(0xFFE8EEF7)
val AstraLightOnSurfaceVariant = Color(0xFF475569)
val AstraLightOutline = Color(0xFFCBD5E1)
val AstraLightOutlineVariant = Color(0xFFE2E8F0)

// Dark — Obsidian Glass Palette
val AstraDarkPrimary = Color(0xFF60A5FA)
val AstraDarkOnPrimary = Color(0xFF091D42)
val AstraDarkPrimaryContainer = Color(0xFF1B3A73)
val AstraDarkOnPrimaryContainer = Color(0xFFDBEAFE)

val AstraDarkSecondary = Color(0xFF939AFF)
val AstraDarkOnSecondary = Color(0xFF14184E)
val AstraDarkSecondaryContainer = Color(0xFF282E6B)
val AstraDarkOnSecondaryContainer = Color(0xFFE0E7FF)

val AstraDarkTertiary = Color(0xFF2DD4BF)
val AstraDarkOnTertiary = Color(0xFF04302B)
val AstraDarkTertiaryContainer = Color(0xFF124D46)
val AstraDarkOnTertiaryContainer = Color(0xFFCCFBF1)

val AstraDarkBackground = Color(0xFF080C14)
val AstraDarkOnBackground = Color(0xFFF1F5F9)
val AstraDarkSurface = Color(0xFF111827)
val AstraDarkOnSurface = Color(0xFFF1F5F9)
val AstraDarkSurfaceVariant = Color(0xFF1E293B)
val AstraDarkOnSurfaceVariant = Color(0xFF94A3B8)
val AstraDarkOutline = Color(0xFF334155)
val AstraDarkOutlineVariant = Color(0xFF1F2A3E)

// Semantic status accents (consistent across themes)
val AstraSuccess = Color(0xFF16A34A)
val AstraSuccessDark = Color(0xFF4ADE80)
val AstraWarning = Color(0xFFD97706)
val AstraWarningDark = Color(0xFFFBBF24)
val AstraCoral = Color(0xFFE11D48)
val AstraCoralDark = Color(0xFFFB7185)
val AstraAzure = Color(0xFF0284C7)
val AstraViolet = Color(0xFF7C3AED)

@Immutable
data class AstraGlassPalette(
    val isDark: Boolean,
    val glassSurface: Color,
    val glassSurfaceStrong: Color,
    val glassBorder: Color,
    val glassDivider: Color,
    val scrimTop: Color,
    val scrimBottom: Color,
    val switchOffTrack: Color,
    val positive: Color,
    val caution: Color,
    val info: Color,
)

val LightAstraGlassPalette = AstraGlassPalette(
    isDark = false,
    glassSurface = Color(0xCCFFFFFF),
    glassSurfaceStrong = Color(0xE8FFFFFF),
    glassBorder = Color(0xB8FFFFFF),
    glassDivider = Color(0x180F172A),
    scrimTop = Color(0x52F5F8FD),
    scrimBottom = Color(0x88EEF3FA),
    switchOffTrack = Color(0x2E475569),
    positive = AstraSuccess,
    caution = AstraWarning,
    info = AstraLightPrimary,
)

val DarkAstraGlassPalette = AstraGlassPalette(
    isDark = true,
    glassSurface = Color(0xB3121A2B),
    glassSurfaceStrong = Color(0xD9162033),
    glassBorder = Color(0x2EFFFFFF),
    glassDivider = Color(0x1FFFFFFF),
    scrimTop = Color(0x66060A12),
    scrimBottom = Color(0x9E060A12),
    switchOffTrack = Color(0x4794A3B8),
    positive = AstraSuccessDark,
    caution = AstraWarningDark,
    info = AstraDarkPrimary,
)
