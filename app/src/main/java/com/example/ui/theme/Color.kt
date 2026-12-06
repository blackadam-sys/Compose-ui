package com.example.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// --- Warm Editorial Fabulous-Inspired Palette ---

// Light Mode Core Tokens
val TwilightPlum = Color(0xFF5D4C9A)
val TwilightPlumDeep = Color(0xFF3F3174)
val SoftLavenderMist = Color(0xFFECE6FA)
val DeepLavenderInk = Color(0xFF261A52)

val SunriseTerracotta = Color(0xFFC96A4B)
val WarmApricotContainer = Color(0xFFFBE2D5)
val TerracottaInk = Color(0xFF491B0C)

val BotanicalSage = Color(0xFF4F7A61)
val DewSageContainer = Color(0xFFDCEEE2)
val SageInk = Color(0xFF143322)

val WarmAlabaster = Color(0xFFFAF6F0)
val LinenSurface = Color(0xFFFFFCF8)
val SandSurfaceLow = Color(0xFFF5EFE6)
val SandSurface = Color(0xFFEFE7DC)
val SandSurfaceHigh = Color(0xFFE8DFD2)
val EspressoInk = Color(0xFF231F1D)
val WarmStone = Color(0xFF6B635C)
val SoftSandOutline = Color(0xFFD9CFC2)
val SubtleHairline = Color(0xFFEAE2D7)

val RoseError = Color(0xFFB9433E)
val RoseErrorContainer = Color(0xFFFCE2E0)

// Dark Mode Core Tokens
val NightLavender = Color(0xFFCABDFB)
val NightPlumInk = Color(0xFF2B1D5C)
val NightPlumContainer = Color(0xFF44357A)
val NightLavenderSoft = Color(0xFFEAE3FF)

val NightPeach = Color(0xFFF3B095)
val NightTerracottaInk = Color(0xFF50200F)
val NightTerracottaContainer = Color(0xFF6B3420)
val NightApricotSoft = Color(0xFFFFDFD2)

val NightSage = Color(0xFF9AC9AA)
val NightSageInk = Color(0xFF0E331F)
val NightSageContainer = Color(0xFF264C37)
val NightSageSoft = Color(0xFFD4F2DF)

val ObsidianDusk = Color(0xFF15131A)
val DuskSurface = Color(0xFF1D1A24)
val DuskSurfaceLow = Color(0xFF23202B)
val DuskSurfaceHigh = Color(0xFF2C2836)
val DuskSurfaceHighest = Color(0xFF363143)
val MoonlightInk = Color(0xFFF4EFE8)
val DuskMuted = Color(0xFFB8B0A7)
val DuskOutline = Color(0xFF474154)
val DuskHairline = Color(0xFF2F2A3A)

val NightRoseError = Color(0xFFF29C96)
val NightRoseErrorContainer = Color(0xFF662420)

// Brand & Accent Highlights
val GoldenSun = Color(0xFFE9A84C)
val CoralGlow = Color(0xFFE57A5C)
val LavenderBrand = TwilightPlum
val PurpleSoftBrand = SoftLavenderMist
val PeachSoftBrand = WarmApricotContainer
val SageSoftBrand = DewSageContainer

val FabulousLightColorScheme = lightColorScheme(
    primary = TwilightPlum,
    onPrimary = Color.White,
    primaryContainer = SoftLavenderMist,
    onPrimaryContainer = DeepLavenderInk,
    secondary = SunriseTerracotta,
    onSecondary = Color.White,
    secondaryContainer = WarmApricotContainer,
    onSecondaryContainer = TerracottaInk,
    tertiary = BotanicalSage,
    onTertiary = Color.White,
    tertiaryContainer = DewSageContainer,
    onTertiaryContainer = SageInk,
    background = WarmAlabaster,
    onBackground = EspressoInk,
    surface = LinenSurface,
    onSurface = EspressoInk,
    surfaceVariant = SandSurface,
    onSurfaceVariant = WarmStone,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = SandSurfaceLow,
    surfaceContainer = SandSurface,
    surfaceContainerHigh = SandSurfaceHigh,
    surfaceContainerHighest = Color(0xFFE2D8CA),
    outline = SoftSandOutline,
    outlineVariant = SubtleHairline,
    error = RoseError,
    onError = Color.White,
    errorContainer = RoseErrorContainer,
    onErrorContainer = Color(0xFF531311),
    inverseSurface = Color(0xFF332E2B),
    inverseOnSurface = WarmAlabaster,
    inversePrimary = NightLavender
)

val FabulousDarkColorScheme = darkColorScheme(
    primary = NightLavender,
    onPrimary = NightPlumInk,
    primaryContainer = NightPlumContainer,
    onPrimaryContainer = NightLavenderSoft,
    secondary = NightPeach,
    onSecondary = NightTerracottaInk,
    secondaryContainer = NightTerracottaContainer,
    onSecondaryContainer = NightApricotSoft,
    tertiary = NightSage,
    onTertiary = NightSageInk,
    tertiaryContainer = NightSageContainer,
    onTertiaryContainer = NightSageSoft,
    background = ObsidianDusk,
    onBackground = MoonlightInk,
    surface = DuskSurface,
    onSurface = MoonlightInk,
    surfaceVariant = DuskSurfaceHigh,
    onSurfaceVariant = DuskMuted,
    surfaceContainerLowest = Color(0xFF100E14),
    surfaceContainerLow = DuskSurfaceLow,
    surfaceContainer = DuskSurfaceHigh,
    surfaceContainerHigh = DuskSurfaceHighest,
    surfaceContainerHighest = Color(0xFF413B50),
    outline = DuskOutline,
    outlineVariant = DuskHairline,
    error = NightRoseError,
    onError = Color(0xFF561513),
    errorContainer = NightRoseErrorContainer,
    onErrorContainer = Color(0xFFFFDAD6),
    inverseSurface = MoonlightInk,
    inverseOnSurface = ObsidianDusk,
    inversePrimary = TwilightPlum
)

/**
 * Extended semantic palette for atmospheric gradients, period tints, and streak highlights.
 */
@Immutable
data class FabulousExtendedColors(
    val morningTint: Color,
    val afternoonTint: Color,
    val eveningTint: Color,
    val streakAmber: Color,
    val streakContainer: Color,
    val wellnessGlow: Color,
    val heroScrimTop: Color,
    val heroScrimBottom: Color,
    val cardBorder: Color
)

val LightExtendedColors = FabulousExtendedColors(
    morningTint = Color(0xFFFDF0E6),
    afternoonTint = Color(0xFFEDF4EE),
    eveningTint = Color(0xFFF0ECFA),
    streakAmber = Color(0xFFD17A1E),
    streakContainer = Color(0xFFFEF0DA),
    wellnessGlow = Color(0xFFD8EBE0),
    heroScrimTop = Color(0x28231F1D),
    heroScrimBottom = Color(0xCC211B2E),
    cardBorder = Color(0xFFEBE2D6)
)

val DarkExtendedColors = FabulousExtendedColors(
    morningTint = Color(0xFF332522),
    afternoonTint = Color(0xFF1E2D26),
    eveningTint = Color(0xFF28223A),
    streakAmber = Color(0xFFF5B864),
    streakContainer = Color(0xFF3D2E1A),
    wellnessGlow = Color(0xFF233B2E),
    heroScrimTop = Color(0x4015131A),
    heroScrimBottom = Color(0xE014111C),
    cardBorder = Color(0xFF342E42)
)

val LocalFabulousColors = staticCompositionLocalOf { LightExtendedColors }
