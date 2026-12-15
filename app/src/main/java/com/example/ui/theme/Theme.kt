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
    onPrimary = TwilightDeep,
    primaryContainer = Color(0xFF3E3524),
    onPrimaryContainer = SolarGoldGlow,
    secondary = SkyRainBlue,
    onSecondary = TwilightDeep,
    secondaryContainer = Color(0xFF1E3242),
    onSecondaryContainer = FrostIce,
    tertiary = AqiGood,
    onTertiary = TwilightDeep,
    background = TwilightDeep,
    onBackground = IvoryPrimary,
    surface = TwilightSlate,
    onSurface = IvoryPrimary,
    surfaceVariant = Color(0xFF28353F),
    onSurfaceVariant = MistSecondary,
    outline = Color(0x4DFFFFFF),
    outlineVariant = Color(0x26FFFFFF)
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
    onBackground = Color(0xFF16222E),
    surface = Color(0xFFF6F9FC),
    onSurface = Color(0xFF16222E),
    surfaceVariant = Color(0xFFE1EAF2),
    onSurfaceVariant = Color(0xFF425464),
    outline = Color(0x70FFFFFF),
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

val DarkLiquidTokens = LiquidThemeTokens(
    isDark = true,
    primaryText = IvoryPrimary,
    secondaryText = MistSecondary,
    mutedText = MistMuted,
    pillBackground = Color(0x6E1B2630),
    pillBorder = Color(0x4AFFFFFF),
    locationPillBg = WarmLocationPillBg,
    locationPillText = WarmLocationPillText,
    locationPillSubtext = WarmLocationPillSubtext,
    accentHighlight = SolarGoldGlow,
    navBarContainer = Color(0xB818232C),
    navBarBorder = Color(0x36FFFFFF)
)

val LightLiquidTokens = LiquidThemeTokens(
    isDark = false,
    primaryText = Color(0xFF13202C),
    secondaryText = Color(0xFF33485C),
    mutedText = Color(0xFF566B7F),
    pillBackground = Color(0x8CF5F9FD),
    pillBorder = Color(0xCCFFFFFF),
    locationPillBg = Color(0xDCFFFFFF),
    locationPillText = Color(0xFF13202C),
    locationPillSubtext = Color(0xFF475C6E),
    accentHighlight = Color(0xFFD87E04),
    navBarContainer = Color(0xD8F2F7FB),
    navBarBorder = Color(0xE0FFFFFF)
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
