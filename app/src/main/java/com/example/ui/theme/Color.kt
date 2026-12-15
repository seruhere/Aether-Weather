package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Deep Obsidian Dark Palette (true near-black for maximum contrast with crisp white text)
val ObsidianBlack = Color(0xFF040609)
val ObsidianSurface = Color(0xFF0B0F16)
val ObsidianCard = Color(0xFF121822)
val TwilightDeep = Color(0xFF080C12)
val TwilightSlate = Color(0xFF141C27)
val HorizonMist = Color(0xFF8C979F)
val WarmDawnTop = Color(0xFFCBB8A6)

// Frosted Glass Surfaces & Strokes
val GlassWhite = Color(0xFFFFFFFF)
val GlassDarkPill = Color(0xCC0D121A)
val WarmLocationPillBg = Color(0xE8171F2B)
val WarmLocationPillText = Color(0xFFFFFFFF)
val WarmLocationPillSubtext = Color(0xFFB4C0CE)

// Weather & Semantic Accents
val SolarAmber = Color(0xFFF7B940)
val SolarGoldGlow = Color(0xFFFFD873)
val SolarOrange = Color(0xFFEF8C24)
val SkyRainBlue = Color(0xFF64B5F6)
val StormIndigo = Color(0xFF9FA8FF)
val FrostIce = Color(0xFFE2F1FF)

// Text Hierarchy
val IvoryPrimary = Color(0xFFFFFFFF)
val MistSecondary = Color(0xFFD2DCE8)
val MistMuted = Color(0xFF92A1B3)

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
