package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Screenshot-Matched Material 3 Cerulean Ocean Blue & Deep Midnight Glass Palette
val CeruleanSkyTop = Color(0xFF064266)
val CeruleanSkyMid = Color(0xFF08547F)
val CeruleanSkyBottom = Color(0xFF043958)
val AbyssCardDark = Color(0xFF041D2E)
val AbyssCardElevated = Color(0xFF06273D)
val OceanPillSurface = Color(0xFF052438)

// Preserved legacy symbol names mapped cleanly to the new Ocean Midnight scheme
val ObsidianBlack = Color(0xFF031928)
val ObsidianSurface = AbyssCardDark
val ObsidianCard = AbyssCardElevated
val TwilightDeep = Color(0xFF042033)
val TwilightSlate = Color(0xFF073452)
val HorizonMist = Color(0xFF9AC2DC)
val WarmDawnTop = Color(0xFF0B5D8C)

// Frosted Glass Surfaces & Strokes
val GlassWhite = Color(0xFFFFFFFF)
val GlassDarkPill = Color(0xD6041E30)
val WarmLocationPillBg = Color(0xE0062B44)
val WarmLocationPillText = Color(0xFFF0F8FF)
val WarmLocationPillSubtext = Color(0xFFA8CFE6)

// Weather & Material 3 Semantic Accents (matching screenshot sunny gold + glacier sky cyan)
val SolarAmber = Color(0xFFFFD428)
val SolarGoldGlow = Color(0xFFFFE066)
val SolarOrange = Color(0xFFF5A623)
val SkyRainBlue = Color(0xFF6BD4FF)
val StormIndigo = Color(0xFF9BB4FF)
val FrostIce = Color(0xFFE3F4FF)

// Text Hierarchy (high contrast ice-white on ocean & midnight glass)
val IvoryPrimary = Color(0xFFF2F9FF)
val MistSecondary = Color(0xFFB4D6EC)
val MistMuted = Color(0xFF83B1CE)

// Vital Status Spectrum (Green = OK, Amber = Moderate, Orange = High, Red = Dangerous)
val StatusOkGreen = Color(0xFF22C55E)
val StatusModerateAmber = Color(0xFFF59E0B)
val StatusCautionOrange = Color(0xFFFB923C)
val StatusDangerRed = Color(0xFFEF4444)

// AQI & UV Status Spectrum
val AqiGood = StatusOkGreen
val AqiModerate = StatusModerateAmber
val AqiSensitive = StatusCautionOrange
val AqiUnhealthy = StatusDangerRed
val AqiHazardous = Color(0xFFC084FC)
