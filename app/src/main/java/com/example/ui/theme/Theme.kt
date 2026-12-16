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

// Material 3 Ocean Cerulean & Midnight Frosted ColorScheme (exact match to attached screenshot)
private val AetherDarkColorScheme = darkColorScheme(
    primary = SkyRainBlue,
    onPrimary = Color(0xFF022033),
    primaryContainer = Color(0xFF063757),
    onPrimaryContainer = FrostIce,
    secondary = SolarAmber,
    onSecondary = Color(0xFF261A00),
    secondaryContainer = Color(0xFF0A3959),
    onSecondaryContainer = SolarGoldGlow,
    tertiary = StatusOkGreen,
    onTertiary = Color(0xFF022312),
    background = CeruleanSkyBottom,
    onBackground = IvoryPrimary,
    surface = AbyssCardDark,
    onSurface = IvoryPrimary,
    surfaceVariant = AbyssCardElevated,
    onSurfaceVariant = MistSecondary,
    outline = Color(0x478ACBF2),
    outlineVariant = Color(0x2B8ACBF2)
)

// Crisp Material 3 Airy Sky Light ColorScheme (harmonized companion light mode)
private val AetherLightColorScheme = lightColorScheme(
    primary = Color(0xFF026AA7),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCDE9FA),
    onPrimaryContainer = Color(0xFF042D47),
    secondary = Color(0xFFD98B00),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFEDC2),
    onSecondaryContainer = Color(0xFF422800),
    tertiary = Color(0xFF0E8F65),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFDCEFF9),
    onBackground = Color(0xFF06253A),
    surface = Color(0xFFF3FAFE),
    onSurface = Color(0xFF06253A),
    surfaceVariant = Color(0xFFD3E9F7),
    onSurfaceVariant = Color(0xFF234D69),
    outline = Color(0xAAFFFFFF),
    outlineVariant = Color(0x45064266)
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

// Deep Midnight Frosted Cards over Cerulean Ocean Blue — crystal-clear ice-white text
val DarkLiquidTokens = LiquidThemeTokens(
    isDark = true,
    primaryText = Color(0xFFF3FAFF),
    secondaryText = Color(0xFFB2D5EB),
    mutedText = Color(0xFF83B1CE),
    pillBackground = Color(0xD9041D2E),
    pillBorder = Color(0x3D8AD0F8),
    locationPillBg = Color(0xE0062C46),
    locationPillText = Color(0xFFF3FAFF),
    locationPillSubtext = Color(0xFFA8CEE6),
    accentHighlight = SolarAmber,
    navBarContainer = Color(0xEB031929),
    navBarBorder = Color(0x388AD0F8)
)

// Airy Sky Light Frosted Glass — high-contrast ocean-ink text on frosty translucent glass
val LightLiquidTokens = LiquidThemeTokens(
    isDark = false,
    primaryText = Color(0xFF06253A),
    secondaryText = Color(0xFF1F4B68),
    mutedText = Color(0xFF446E8A),
    pillBackground = Color(0xB8F2FAFF),
    pillBorder = Color(0xE8FFFFFF),
    locationPillBg = Color(0xEBFFFFFF),
    locationPillText = Color(0xFF06253A),
    locationPillSubtext = Color(0xFF2E5B78),
    accentHighlight = Color(0xFF0277BD),
    navBarContainer = Color(0xEBE8F5FD),
    navBarBorder = Color(0xEBFFFFFF)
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
