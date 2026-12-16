package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.model.AppThemeMode
import com.example.model.GlassTintPreset

private fun colorSchemeFor(useDark: Boolean, tint: GlassTintPreset): ColorScheme {
    return if (useDark) {
        when (tint) {
            GlassTintPreset.LIQUID_CRYSTAL -> darkColorScheme(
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
            GlassTintPreset.WARM_DAWN -> darkColorScheme(
                primary = Color(0xFFFFB347),
                onPrimary = Color(0xFF2E1400),
                primaryContainer = Color(0xFF5A251B),
                onPrimaryContainer = Color(0xFFFFE5C2),
                secondary = Color(0xFFFF8A65),
                onSecondary = Color(0xFF330F04),
                secondaryContainer = Color(0xFF471C1B),
                onSecondaryContainer = Color(0xFFFFD6C4),
                tertiary = StatusOkGreen,
                onTertiary = Color(0xFF022312),
                background = Color(0xFF2B1117),
                onBackground = Color(0xFFFFF5EC),
                surface = Color(0xFF220E12),
                onSurface = Color(0xFFFFF5EC),
                surfaceVariant = Color(0xFF35161B),
                onSurfaceVariant = Color(0xFFF3C6B4),
                outline = Color(0x52FFB366),
                outlineVariant = Color(0x33FFB366)
            )
            GlassTintPreset.DEEP_SLATE -> darkColorScheme(
                primary = Color(0xFF60A5FA),
                onPrimary = Color(0xFF081B36),
                primaryContainer = Color(0xFF1E293B),
                onPrimaryContainer = Color(0xFFE2E8F0),
                secondary = Color(0xFF93C5FD),
                onSecondary = Color(0xFF0B1F3A),
                secondaryContainer = Color(0xFF162032),
                onSecondaryContainer = Color(0xFFDBEAFE),
                tertiary = StatusOkGreen,
                onTertiary = Color(0xFF022312),
                background = Color(0xFF060A12),
                onBackground = Color(0xFFF1F5F9),
                surface = Color(0xFF0B111D),
                onSurface = Color(0xFFF1F5F9),
                surfaceVariant = Color(0xFF141D2E),
                onSurfaceVariant = Color(0xFFCBD5E1),
                outline = Color(0x4794A3B8),
                outlineVariant = Color(0x2E94A3B8)
            )
            GlassTintPreset.CRISP_MIST -> darkColorScheme(
                primary = Color(0xFF34D399),
                onPrimary = Color(0xFF02291E),
                primaryContainer = Color(0xFF09403C),
                onPrimaryContainer = Color(0xFFD1FAE5),
                secondary = Color(0xFF67E8F9),
                onSecondary = Color(0xFF032A30),
                secondaryContainer = Color(0xFF0A3837),
                onSecondaryContainer = Color(0xFFCFFAFE),
                tertiary = SolarAmber,
                onTertiary = Color(0xFF261A00),
                background = Color(0xFF042625),
                onBackground = Color(0xFFECFDF9),
                surface = Color(0xFF041D1C),
                onSurface = Color(0xFFECFDF9),
                surfaceVariant = Color(0xFF082E2C),
                onSurfaceVariant = Color(0xFFA7E3D7),
                outline = Color(0x4D5EEAD4),
                outlineVariant = Color(0x305EEAD4)
            )
        }
    } else {
        when (tint) {
            GlassTintPreset.LIQUID_CRYSTAL -> lightColorScheme(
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
            GlassTintPreset.WARM_DAWN -> lightColorScheme(
                primary = Color(0xFFC25100),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFFFDFC2),
                onPrimaryContainer = Color(0xFF3E1800),
                secondary = Color(0xFFD97706),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFFFEDD5),
                onSecondaryContainer = Color(0xFF431A03),
                tertiary = Color(0xFF0E8F65),
                onTertiary = Color(0xFFFFFFFF),
                background = Color(0xFFFFF1E2),
                onBackground = Color(0xFF381608),
                surface = Color(0xFFFFF8F1),
                onSurface = Color(0xFF381608),
                surfaceVariant = Color(0xFFFDE4CA),
                onSurfaceVariant = Color(0xFF6B341B),
                outline = Color(0xCCFFFFFF),
                outlineVariant = Color(0x459A3412)
            )
            GlassTintPreset.DEEP_SLATE -> lightColorScheme(
                primary = Color(0xFF1D4ED8),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFDBEAFE),
                onPrimaryContainer = Color(0xFF0F2557),
                secondary = Color(0xFF334155),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFE2E8F0),
                onSecondaryContainer = Color(0xFF0F172A),
                tertiary = Color(0xFF0E8F65),
                onTertiary = Color(0xFFFFFFFF),
                background = Color(0xFFE2E8F0),
                onBackground = Color(0xFF0F172A),
                surface = Color(0xFFF8FAFC),
                onSurface = Color(0xFF0F172A),
                surfaceVariant = Color(0xFFCBD5E1),
                onSurfaceVariant = Color(0xFF334155),
                outline = Color(0xCCFFFFFF),
                outlineVariant = Color(0x451E293B)
            )
            GlassTintPreset.CRISP_MIST -> lightColorScheme(
                primary = Color(0xFF047857),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFCFFAEA),
                onPrimaryContainer = Color(0xFF022C22),
                secondary = Color(0xFF0E7490),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFCFFAFE),
                onSecondaryContainer = Color(0xFF083344),
                tertiary = Color(0xFFD98B00),
                onTertiary = Color(0xFFFFFFFF),
                background = Color(0xFFDCF8F2),
                onBackground = Color(0xFF042F2E),
                surface = Color(0xFFF1FCFA),
                onSurface = Color(0xFF042F2E),
                surfaceVariant = Color(0xFFC5EFE6),
                onSurfaceVariant = Color(0xFF115E59),
                outline = Color(0xCCFFFFFF),
                outlineVariant = Color(0x45065F46)
            )
        }
    }
}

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

fun liquidTokensFor(useDark: Boolean, glassTint: GlassTintPreset): LiquidThemeTokens {
    return if (useDark) {
        when (glassTint) {
            GlassTintPreset.LIQUID_CRYSTAL -> DarkLiquidTokens
            GlassTintPreset.WARM_DAWN -> LiquidThemeTokens(
                isDark = true,
                primaryText = Color(0xFFFFF6EE),
                secondaryText = Color(0xFFF3C8B2),
                mutedText = Color(0xFFD69F8A),
                pillBackground = Color(0xDC2A1216),
                pillBorder = Color(0x52FFB366),
                locationPillBg = Color(0xE63B181C),
                locationPillText = Color(0xFFFFF6EE),
                locationPillSubtext = Color(0xFFF2C2AB),
                accentHighlight = Color(0xFFFFB347),
                navBarContainer = Color(0xF0210D12),
                navBarBorder = Color(0x4DFFAD60)
            )
            GlassTintPreset.DEEP_SLATE -> LiquidThemeTokens(
                isDark = true,
                primaryText = Color(0xFFF8FAFC),
                secondaryText = Color(0xFFCBD5E1),
                mutedText = Color(0xFF94A3B8),
                pillBackground = Color(0xE00C1220),
                pillBorder = Color(0x4794A3B8),
                locationPillBg = Color(0xEA141E30),
                locationPillText = Color(0xFFF8FAFC),
                locationPillSubtext = Color(0xFFCBD5E1),
                accentHighlight = Color(0xFF60A5FA),
                navBarContainer = Color(0xF2080D17),
                navBarBorder = Color(0x4094A3B8)
            )
            GlassTintPreset.CRISP_MIST -> LiquidThemeTokens(
                isDark = true,
                primaryText = Color(0xFFECFDF9),
                secondaryText = Color(0xFFA7E8DC),
                mutedText = Color(0xFF72C5B6),
                pillBackground = Color(0xDC042423),
                pillBorder = Color(0x4D5EEAD4),
                locationPillBg = Color(0xE6063330),
                locationPillText = Color(0xFFECFDF9),
                locationPillSubtext = Color(0xFFA7E8DC),
                accentHighlight = Color(0xFF34D399),
                navBarContainer = Color(0xF0031B1A),
                navBarBorder = Color(0x455EEAD4)
            )
        }
    } else {
        when (glassTint) {
            GlassTintPreset.LIQUID_CRYSTAL -> LightLiquidTokens
            GlassTintPreset.WARM_DAWN -> LiquidThemeTokens(
                isDark = false,
                primaryText = Color(0xFF3B1707),
                secondaryText = Color(0xFF6E351A),
                mutedText = Color(0xFF8E5236),
                pillBackground = Color(0xCCFFF8F0),
                pillBorder = Color(0xF2FFFFFF),
                locationPillBg = Color(0xF2FFFDF9),
                locationPillText = Color(0xFF3B1707),
                locationPillSubtext = Color(0xFF783D22),
                accentHighlight = Color(0xFFC25100),
                navBarContainer = Color(0xEEFFF1E3),
                navBarBorder = Color(0xF2FFFFFF)
            )
            GlassTintPreset.DEEP_SLATE -> LiquidThemeTokens(
                isDark = false,
                primaryText = Color(0xFF0F172A),
                secondaryText = Color(0xFF334155),
                mutedText = Color(0xFF64748B),
                pillBackground = Color(0xC8F1F5F9),
                pillBorder = Color(0xF2FFFFFF),
                locationPillBg = Color(0xF2F8FAFC),
                locationPillText = Color(0xFF0F172A),
                locationPillSubtext = Color(0xFF475569),
                accentHighlight = Color(0xFF1D4ED8),
                navBarContainer = Color(0xEEE4EBF3),
                navBarBorder = Color(0xF2FFFFFF)
            )
            GlassTintPreset.CRISP_MIST -> LiquidThemeTokens(
                isDark = false,
                primaryText = Color(0xFF042F2E),
                secondaryText = Color(0xFF115E59),
                mutedText = Color(0xFF2D7A73),
                pillBackground = Color(0xC8ECFCF8),
                pillBorder = Color(0xF2FFFFFF),
                locationPillBg = Color(0xF2F3FFFC),
                locationPillText = Color(0xFF042F2E),
                locationPillSubtext = Color(0xFF115E59),
                accentHighlight = Color(0xFF047857),
                navBarContainer = Color(0xEEDDF7F1),
                navBarBorder = Color(0xF2FFFFFF)
            )
        }
    }
}

val LocalLiquidTokens = staticCompositionLocalOf { DarkLiquidTokens }

@Composable
fun AetherWeatherTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    glassTint: GlassTintPreset = GlassTintPreset.LIQUID_CRYSTAL,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> systemDark
    }
    val colorScheme = colorSchemeFor(useDark, glassTint)
    val liquidTokens = liquidTokensFor(useDark, glassTint)

    CompositionLocalProvider(LocalLiquidTokens provides liquidTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AetherTypography,
            content = content
        )
    }
}
