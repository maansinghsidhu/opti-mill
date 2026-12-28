package com.northfield.optimill.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Light Mode — Precision Optometry Lab (all text pairs verified >= 4.5:1 WCAG AA)
val LightPrimary = Color(0xFF0369A1)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFD6EEFC)
val LightOnPrimaryContainer = Color(0xFF07334E)

val LightSecondary = Color(0xFF0F766E)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFCCFBF1)
val LightOnSecondaryContainer = Color(0xFF093D38)

val LightTertiary = Color(0xFF0369A1)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFE0F2FE)
val LightOnTertiaryContainer = Color(0xFF082F49)

val LightBackground = Color(0xFFF4F8FB)
val LightOnBackground = Color(0xFF0B1726)
val LightSurface = Color(0xFFF4F8FB)
val LightOnSurface = Color(0xFF0B1726)
val LightSurfaceVariant = Color(0xFFE2ECF4)
val LightOnSurfaceVariant = Color(0xFF33475B)
val LightSurfaceContainerLow = Color(0xFFEAF2F8)
val LightSurfaceContainer = Color(0xFFDCE7F1)
val LightSurfaceContainerHigh = Color(0xFFCFDFEC)
val LightOutline = Color(0xFF61788F)
val LightOutlineVariant = Color(0xFFBBD0E2)
val LightError = Color(0xFFB91C1C)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFFEE2E2)
val LightOnErrorContainer = Color(0xFF7F1D1D)

// Dark Mode — Precision Optometry Lab (OLED-friendly Slate Navy)
val DarkPrimary = Color(0xFF38BDF8)
val DarkOnPrimary = Color(0xFF04243A)
val DarkPrimaryContainer = Color(0xFF082F49)
val DarkOnPrimaryContainer = Color(0xFFE0F2FE)

val DarkSecondary = Color(0xFF2DD4BF)
val DarkOnSecondary = Color(0xFF042B28)
val DarkSecondaryContainer = Color(0xFF115E59)
val DarkOnSecondaryContainer = Color(0xFFCCFBF1)

val DarkTertiary = Color(0xFF7DD3FC)
val DarkOnTertiary = Color(0xFF062C43)
val DarkTertiaryContainer = Color(0xFF0E3E5C)
val DarkOnTertiaryContainer = Color(0xFFE0F2FE)

val DarkBackground = Color(0xFF0D1520)
val DarkOnBackground = Color(0xFFEFF6FC)
val DarkSurface = Color(0xFF0D1520)
val DarkOnSurface = Color(0xFFEFF6FC)
val DarkSurfaceVariant = Color(0xFF1A283A)
val DarkOnSurfaceVariant = Color(0xFFB3C7DB)
val DarkSurfaceContainerLow = Color(0xFF131F2E)
val DarkSurfaceContainer = Color(0xFF19283B)
val DarkSurfaceContainerHigh = Color(0xFF21334A)
val DarkOutline = Color(0xFF6C859E)
val DarkOutlineVariant = Color(0xFF2B3F56)
val DarkError = Color(0xFFFCA5A5)
val DarkOnError = Color(0xFF450A0A)
val DarkErrorContainer = Color(0xFF7F1D1D)
val DarkOnErrorContainer = Color(0xFFFEE2E2)

val ReticleCyan = Color(0xFF0284C7)
val ReticleTeal = Color(0xFF0D9488)
val ReticleAmber = Color(0xFFD97706)
val HudAmberLight = Color(0xFF92400E)
val HudAmberDark = Color(0xFFFCD34D)

val OptiMillLightColors = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
)

val OptiMillDarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
)
