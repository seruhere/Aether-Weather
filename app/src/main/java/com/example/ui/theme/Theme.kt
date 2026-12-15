package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.model.AppThemeMode

private val AetherDarkColorScheme = darkColorScheme(
    primary = SolarAmber,
    onPrimary = ObsidianBlack,
    primaryContainer = Color(0xFF2B2314),
    onPrimaryContainer = SolarGoldGlow,
    secondary = SkyRainBlue,
    onSecondary = ObsidianBlack,
    secondaryContainer = Color(0xFF102030),
    onSecondaryContainer = FrostIce,
    tertiary = StatusOkGreen,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = IvoryPrimary,
    surface = ObsidianSurface,
    onSurface = IvoryPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = MistSecondary,
    outline = Color(0x3DFFFFFF),
    outlineVariant = Color(0x22FFFFFF)
)

private val AetherLightColorScheme = lightColorScheme(
    primary = Color(0xFFD9820B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE8BE),
    onPrimaryContainer = Color(0xFF452800),
    secondary = Color(0xFF1D74C5),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD9EEFF),
    onSecondaryContainer = Color(0xFF0A3257),
    tertiary = Color(0xFF0F9D6E),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFEAF1F7),
    onBackground = Color(0xFF111C27),
    surface = Color(0xFFF6F9FC),
    onSurface = Color(0xFF111C27),
    surfaceVariant = Color(0xFFE1EAF2),
    onSurfaceVariant = Color(0xFF3A4D5E),
    outline = Color(0x88FFFFFF),
    outlineVariant = Color(0x4516222E)
)

@Immutable
data class LiquidThemeTokens(
    val isDark: Boolean,
    val primaryText: Color,
    val secondaryText: Color,
    val mutedText: Color,
    val pillBackground: Color,
    val pillBorder: Color,
    val locationPillBg: Color,
    val locationPillText: Color,
    val locationPillSubtext: Color,
    val accentHighlight: Color,
    val navBarContainer: Color,
    val navBarBorder: Color
)

// True Deep Obsidian Dark Liquid Glass — crisp white text on smoked near-black surfaces
val DarkLiquidTokens = LiquidThemeTokens(
    isDark = true,
    primaryText = Color(0xFFFFFFFF),
    secondaryText = Color(0xFFD0DBE8),
    mutedText = Color(0xFF93A3B5),
    pillBackground = Color(0xCC0D121A),
    pillBorder = Color(0x3DFFFFFF),
    locationPillBg = Color(0xE6141C28),
    locationPillText = Color(0xFFFFFFFF),
    locationPillSubtext = Color(0xFFB3C0CE),
    accentHighlight = SolarGoldGlow,
    navBarContainer = Color(0xF0090D13),
    navBarBorder = Color(0x33FFFFFF)
)

// Crisp Airy Light Liquid Glass — dark charcoal text on translucent pearlescent glass
val LightLiquidTokens = LiquidThemeTokens(
    isDark = false,
    primaryText = Color(0xFF101C28),
    secondaryText = Color(0xFF31465A),
    mutedText = Color(0xFF53687C),
    pillBackground = Color(0x9EF5F9FD),
    pillBorder = Color(0xDDFFFFFF),
    locationPillBg = Color(0xE6FFFFFF),
    locationPillText = Color(0xFF101C28),
    locationPillSubtext = Color(0xFF475C6E),
    accentHighlight = Color(0xFFD87E04),
    navBarContainer = Color(0xE6F2F7FB),
    navBarBorder = Color(0xE6FFFFFF)
)

val LocalLiquidTokens = staticCompositionLocalOf { DarkLiquidTokens }

@Composable
fun AetherWeatherTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> systemDark
    }
    val colorScheme = if (useDark) AetherDarkColorScheme else AetherLightColorScheme
    val liquidTokens = if (useDark) DarkLiquidTokens else LightLiquidTokens

    CompositionLocalProvider(LocalLiquidTokens provides liquidTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AetherTypography,
            content = content
        )
    }
}
