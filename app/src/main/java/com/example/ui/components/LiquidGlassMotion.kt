package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.GlassTintPreset
import com.example.model.WeatherConditionType
import com.example.ui.theme.FrostIce
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.LocalLiquidTokens
import com.example.ui.theme.SkyRainBlue
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SolarGoldGlow
import com.example.ui.theme.StormIndigo
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Immutable
data class DynamicWeatherAtmosphere(
    val topGlassColor: Color,
    val bottomGlassColor: Color,
    val accentGlow: Color,
    val rimHighlight: Color,
    val screenScrimTop: Color,
    val screenScrimMid: Color,
    val screenScrimBottom: Color
)

object WeatherAtmosphereResolver {

    fun resolve(
        condition: WeatherConditionType?,
        tint: GlassTintPreset,
        isDark: Boolean,
        dynamicEnabled: Boolean,
        isWindy: Boolean = false
    ): DynamicWeatherAtmosphere {
        if (!dynamicEnabled || condition == null) {
            return resolveStaticPreset(tint, isDark)
        }

        return if (isDark) {
            // TRUE OBSIDIAN DARK THEME: Deep pitch-black / smoked charcoal surfaces so white text is 100% legible!
            when {
                condition == WeatherConditionType.THUNDERSTORM -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF1A162E),
                    bottomGlassColor = Color(0xFF090912),
                    accentGlow = StormIndigo,
                    rimHighlight = Color(0xFFC8C2FF),
                    screenScrimTop = Color(0xDE080712),
                    screenScrimMid = Color(0xEB06060E),
                    screenScrimBottom = Color(0xF7030308)
                )
                condition == WeatherConditionType.RAIN || condition == WeatherConditionType.DRIZZLE -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF112030),
                    bottomGlassColor = Color(0xFF070C13),
                    accentGlow = SkyRainBlue,
                    rimHighlight = Color(0xFFB5E0FF),
                    screenScrimTop = Color(0xDC060E17),
                    screenScrimMid = Color(0xEB050B12),
                    screenScrimBottom = Color(0xF703060A)
                )
                condition == WeatherConditionType.SNOW -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF1A2636),
                    bottomGlassColor = Color(0xFF0A1018),
                    accentGlow = FrostIce,
                    rimHighlight = Color(0xFFE6F4FF),
                    screenScrimTop = Color(0xD80A111A),
                    screenScrimMid = Color(0xE8070C14),
                    screenScrimBottom = Color(0xF504070C)
                )
                isWindy -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF11222A),
                    bottomGlassColor = Color(0xFF080D12),
                    accentGlow = Color(0xFF67E8F9),
                    rimHighlight = Color(0xFFCFFAFE),
                    screenScrimTop = Color(0xDC060E14),
                    screenScrimMid = Color(0xEB050A0F),
                    screenScrimBottom = Color(0xF7030508)
                )
                condition == WeatherConditionType.CLEAR_DAY -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF211B12),
                    bottomGlassColor = Color(0xFF0B0D12),
                    accentGlow = SolarGoldGlow,
                    rimHighlight = Color(0xFFFFEAB5),
                    screenScrimTop = Color(0xD80C0A08),
                    screenScrimMid = Color(0xEA080A0E),
                    screenScrimBottom = Color(0xF7040508)
                )
                condition == WeatherConditionType.CLEAR_NIGHT || condition == WeatherConditionType.PARTLY_CLOUDY_NIGHT -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF121A2B),
                    bottomGlassColor = Color(0xFF060910),
                    accentGlow = Color(0xFFA8CCFF),
                    rimHighlight = Color(0xFFD6E6FF),
                    screenScrimTop = Color(0xE2050812),
                    screenScrimMid = Color(0xEE04070F),
                    screenScrimBottom = Color(0xFA020408)
                )
                else -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF181E28),
                    bottomGlassColor = Color(0xFF090C11),
                    accentGlow = SolarGoldGlow,
                    rimHighlight = Color(0xFFE6EEF8),
                    screenScrimTop = Color(0xDC080B10),
                    screenScrimMid = Color(0xEC06090D),
                    screenScrimBottom = Color(0xF7030508)
                )
            }
        } else {
            // LIGHT LIQUID FROSTED GLASS PALETTE
            when {
                condition == WeatherConditionType.CLEAR_DAY -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFFFFAF0),
                    bottomGlassColor = Color(0xFFFDE8C9),
                    accentGlow = Color(0xFFE38C0E),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0x58FFF8EE),
                    screenScrimMid = Color(0x78F4ECE2),
                    screenScrimBottom = Color(0x9CE3EBF2)
                )
                condition == WeatherConditionType.RAIN || condition == WeatherConditionType.DRIZZLE -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFEDF6FD),
                    bottomGlassColor = Color(0xFFC7E0F4),
                    accentGlow = Color(0xFF1D74C5),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0x62E3F0FA),
                    screenScrimMid = Color(0x84CFE2F2),
                    screenScrimBottom = Color(0xA6BDD4E8)
                )
                condition == WeatherConditionType.THUNDERSTORM -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFF0EDFA),
                    bottomGlassColor = Color(0xFFD4CEF0),
                    accentGlow = Color(0xFF5D4DC4),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0x68E4E0F5),
                    screenScrimMid = Color(0x88D1CBEB),
                    screenScrimBottom = Color(0xAAC0B9E0)
                )
                condition == WeatherConditionType.SNOW -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFFFFFFF),
                    bottomGlassColor = Color(0xFFDCECF9),
                    accentGlow = Color(0xFF2884C8),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0x78F4FAFF),
                    screenScrimMid = Color(0x94E3F0FA),
                    screenScrimBottom = Color(0xB4D2E4F4)
                )
                isWindy -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFF0FBFC),
                    bottomGlassColor = Color(0xFFCBEBF0),
                    accentGlow = Color(0xFF0E8FA3),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0x64E4F7FA),
                    screenScrimMid = Color(0x84CFEAEF),
                    screenScrimBottom = Color(0xA6BBDDE3)
                )
                else -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFFAFBFD),
                    bottomGlassColor = Color(0xFFE0EAF2),
                    accentGlow = Color(0xFFD87E04),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0x5CF6F2EC),
                    screenScrimMid = Color(0x7EE6ECF2),
                    screenScrimBottom = Color(0xA4D6E1EB)
                )
            }
        }
    }

    private fun resolveStaticPreset(tint: GlassTintPreset, isDark: Boolean): DynamicWeatherAtmosphere {
        return if (isDark) {
            when (tint) {
                GlassTintPreset.LIQUID_CRYSTAL -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF151C26),
                    bottomGlassColor = Color(0xFF080B10),
                    accentGlow = FrostIce,
                    rimHighlight = Color(0xFFE6F2FF),
                    screenScrimTop = Color(0xDF06090F),
                    screenScrimMid = Color(0xED05080D),
                    screenScrimBottom = Color(0xF8020407)
                )
                GlassTintPreset.WARM_DAWN -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF1E1A16),
                    bottomGlassColor = Color(0xFF0A0B0E),
                    accentGlow = SolarGoldGlow,
                    rimHighlight = Color(0xFFFFF0D4),
                    screenScrimTop = Color(0xDD0A0908),
                    screenScrimMid = Color(0xEC07080B),
                    screenScrimBottom = Color(0xF8030406)
                )
                GlassTintPreset.DEEP_SLATE -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF121822),
                    bottomGlassColor = Color(0xFF06080C),
                    accentGlow = SkyRainBlue,
                    rimHighlight = Color(0xFFD0E6FF),
                    screenScrimTop = Color(0xE405070B),
                    screenScrimMid = Color(0xF004060A),
                    screenScrimBottom = Color(0xFA020305)
                )
                GlassTintPreset.CRISP_MIST -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF15202B),
                    bottomGlassColor = Color(0xFF080D13),
                    accentGlow = FrostIce,
                    rimHighlight = Color(0xFFE4F2FF),
                    screenScrimTop = Color(0xDF070C12),
                    screenScrimMid = Color(0xED05090E),
                    screenScrimBottom = Color(0xF8030508)
                )
            }
        } else {
            when (tint) {
                GlassTintPreset.LIQUID_CRYSTAL -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFFFFFFF),
                    bottomGlassColor = Color(0xFFDFEEFA),
                    accentGlow = Color(0xFF1D74C5),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0x6EF4FAFF),
                    screenScrimMid = Color(0x8CE3EFFA),
                    screenScrimBottom = Color(0xAED2E3F2)
                )
                GlassTintPreset.WARM_DAWN -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFFFFBF6),
                    bottomGlassColor = Color(0xFFF2E6DA),
                    accentGlow = Color(0xFFD87E04),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0x62FFF6EC),
                    screenScrimMid = Color(0x82F1E6DB),
                    screenScrimBottom = Color(0xA4DCE5EE)
                )
                GlassTintPreset.DEEP_SLATE -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFE8EFF6),
                    bottomGlassColor = Color(0xFFCAD8E6),
                    accentGlow = Color(0xFF245D8E),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0x6ADCE6F0),
                    screenScrimMid = Color(0x88C8D6E4),
                    screenScrimBottom = Color(0xA8B4C6D8)
                )
                GlassTintPreset.CRISP_MIST -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFF6FBFF),
                    bottomGlassColor = Color(0xFFD4E7F7),
                    accentGlow = Color(0xFF1A73B8),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0x6EEAF5FF),
                    screenScrimMid = Color(0x8AD7E9F7),
                    screenScrimBottom = Color(0xACC5DDF0)
                )
            }
        }
    }
}

/**
 * Tactile Liquid Click Animation:
 * Smooth spring press & release + expanding luminous liquid ripple wave with matching corner radius.
 */
fun Modifier.liquidClickable(
    enabled: Boolean = true,
    cornerRadius: Dp = 18.dp,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "liquid_click_scale"
    )

    val pulseProgress = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val tokens = LocalLiquidTokens.current
    val pulseColor = if (tokens.isDark) GlassWhite else tokens.accentHighlight

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clip(RoundedCornerShape(cornerRadius))
        .drawWithContent {
            drawContent()
            val p = pulseProgress.value
            if (p < 0.99f) {
                val alpha = ((1f - p) * 0.34f).coerceIn(0f, 0.34f)
                val maxRadius = size.maxDimension * 0.85f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            pulseColor.copy(alpha = alpha),
                            pulseColor.copy(alpha = alpha * 0.25f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = (maxRadius * p).coerceAtLeast(1f)
                    ),
                    radius = (maxRadius * p).coerceAtLeast(1f),
                    center = center
                )
            }
        }
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = ripple(color = pulseColor.copy(alpha = 0.40f)),
            onClick = {
                scope.launch {
                    pulseProgress.snapTo(0.05f)
                    pulseProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
                    )
                }
                onClick()
            }
        )
}

/**
 * Liquid Frosted Glass Surface:
 * - True obsidian near-black smoked glass in Dark Theme (high-contrast white text)
 * - Pearlescent airy frosted glass in Light Theme
 * - Clean continuous rounded corners with zero sharp-turn clip mismatches
 */
fun Modifier.liquidFrostedGlass(
    cornerRadius: Dp = 28.dp,
    opacity: Float = 0.24f,
    tint: GlassTintPreset = GlassTintPreset.LIQUID_CRYSTAL,
    condition: WeatherConditionType? = null,
    dynamicWeatherAppearance: Boolean = true,
    isWindy: Boolean = false,
    elevated: Boolean = false,
    animatedSheen: Boolean = false
): Modifier = composed {
    val tokens = LocalLiquidTokens.current
    val targetAtmo = WeatherAtmosphereResolver.resolve(
        condition = condition,
        tint = tint,
        isDark = tokens.isDark,
        dynamicEnabled = dynamicWeatherAppearance,
        isWindy = isWindy
    )

    val topColor by animateColorAsState(targetAtmo.topGlassColor, tween(650), label = "glass_top")
    val bottomColor by animateColorAsState(targetAtmo.bottomGlassColor, tween(650), label = "glass_bottom")
    val rimColor by animateColorAsState(targetAtmo.rimHighlight, tween(650), label = "glass_rim")

    val shape = RoundedCornerShape(cornerRadius)
    // Dark theme uses deep smoked obsidian alpha (0.70..0.94) so white text always pops cleanly!
    val topAlpha = if (tokens.isDark) {
        (0.68f + opacity * 0.55f + if (elevated) 0.06f else 0f).coerceIn(0.70f, 0.94f)
    } else {
        (0.56f + opacity * 0.65f + if (elevated) 0.08f else 0f).coerceIn(0.58f, 0.90f)
    }
    val bottomAlpha = if (tokens.isDark) {
        (0.78f + opacity * 0.42f).coerceIn(0.78f, 0.96f)
    } else {
        (0.46f + opacity * 0.55f).coerceIn(0.48f, 0.82f)
    }

    val sheenFraction = if (animatedSheen) {
        val transition = rememberInfiniteTransition(label = "liquid_sheen")
        val f by transition.animateFloat(
            initialValue = -0.35f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sheen_pos"
        )
        f
    } else -1f

    this
        .clip(shape)
        .background(
            brush = Brush.linearGradient(
                colors = listOf(
                    topColor.copy(alpha = topAlpha),
                    bottomColor.copy(alpha = bottomAlpha)
                )
            ),
            shape = shape
        )
        .drawWithContent {
            // Soft liquid refractive highlight at top-left without washing out text
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        rimColor.copy(alpha = if (tokens.isDark) 0.08f else 0.36f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.16f, size.height * 0.06f),
                    radius = size.maxDimension * 0.65f
                )
            )
            // Subtle drifting liquid glass shimmer ribbon
            if (animatedSheen && sheenFraction in -0.3f..1.3f) {
                val cx = size.width * sheenFraction
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            rimColor.copy(alpha = if (tokens.isDark) 0.07f else 0.22f),
                            Color.Transparent
                        ),
                        start = Offset(cx - size.width * 0.24f, 0f),
                        end = Offset(cx + size.width * 0.24f, size.height)
                    )
                )
            }
            drawContent()
        }
        .border(
            width = if (elevated) 1.2.dp else 1.0.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    rimColor.copy(alpha = if (tokens.isDark) 0.42f else 0.92f),
                    rimColor.copy(alpha = if (tokens.isDark) 0.14f else 0.38f),
                    targetAtmo.accentGlow.copy(alpha = if (tokens.isDark) 0.32f else 0.42f)
                )
            ),
            shape = shape
        )
}

/**
 * Live Animated Weather Atmosphere Layer inside the Widget:
 * Supports Rain (streaks + bottom splash rings), Snow (multi-depth drifting flakes),
 * Windy (flowing curved aerodynamic wind ribbons), Thunderstorm (lightning + rain),
 * Sunny (pulsing warm sunbeams), Starlit Night (twinkling stars), and Mist/Cloud drift.
 */
@Composable
fun DynamicWeatherParticlesOverlay(
    condition: WeatherConditionType,
    windMph: Double,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) return
    val tokens = LocalLiquidTokens.current
    val isWindy = windMph >= 12.0

    val transition = rememberInfiniteTransition(label = "weather_particles")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_phase"
    )
    val fastPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fast_phase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // 1. LIVE WINDY STREAMLINES whenever wind speed is breezy/windy (>= 12 mph)
        if (isWindy) {
            val windColor = if (tokens.isDark) Color(0xFF67E8F9).copy(alpha = 0.24f) else Color(0xFF0E8FA3).copy(alpha = 0.20f)
            val streamCount = 5
            for (i in 0 until streamCount) {
                val yBase = h * (0.14f + i * 0.18f)
                val progress = (fastPhase + i * 0.21f) % 1f
                val startX = -w * 0.35f + (w * 1.65f) * progress
                val ribbonLen = w * (0.28f + (i % 3) * 0.08f)
                val amp = 10f + (i % 2) * 6f
                val wavePath = Path().apply {
                    moveTo(startX, yBase)
                    cubicTo(
                        startX + ribbonLen * 0.35f, yBase - amp,
                        startX + ribbonLen * 0.65f, yBase + amp,
                        startX + ribbonLen, yBase - amp * 0.4f
                    )
                }
                drawPath(
                    path = wavePath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, windColor, windColor.copy(alpha = windColor.alpha * 1.3f), Color.Transparent),
                        startX = startX,
                        endX = startX + ribbonLen
                    ),
                    style = Stroke(width = 2.6f, cap = StrokeCap.Round)
                )
            }
        }

        // 2. CONDITION-SPECIFIC LIVE WEATHER ANIMATIONS
        when (condition) {
            WeatherConditionType.RAIN, WeatherConditionType.DRIZZLE, WeatherConditionType.SHOWERS_SUN -> {
                val dropColor = if (tokens.isDark) SkyRainBlue.copy(alpha = 0.38f) else Color(0xFF1D74C5).copy(alpha = 0.28f)
                val count = if (condition == WeatherConditionType.SHOWERS_SUN) 14 else 24
                for (i in 0 until count) {
                    val xSeed = ((i * 73 + 19) % 100) / 100f
                    val yOffset = ((fastPhase + (i * 0.13f)) % 1f)
                    val sx = w * xSeed
                    val sy = h * (yOffset * 1.18f - 0.12f)
                    val len = h * (0.09f + (i % 3) * 0.025f)
                    drawLine(
                        color = dropColor,
                        start = Offset(sx, sy),
                        end = Offset(sx - len * 0.28f, sy + len),
                        strokeWidth = if (i % 3 == 0) 2.8f else 1.8f,
                        cap = StrokeCap.Round
                    )
                    // Subtle splash ripple near the bottom edge
                    if (yOffset > 0.88f && i % 3 == 0) {
                        val splashProgress = ((yOffset - 0.88f) / 0.12f).coerceIn(0f, 1f)
                        drawCircle(
                            color = dropColor.copy(alpha = (1f - splashProgress) * 0.45f),
                            radius = 4f + splashProgress * 12f,
                            center = Offset(sx - len * 0.28f, h * 0.94f),
                            style = Stroke(width = 1.4f)
                        )
                    }
                }
            }
            WeatherConditionType.SNOW -> {
                val flakeColor = if (tokens.isDark) Color.White.copy(alpha = 0.60f) else Color.White.copy(alpha = 0.90f)
                for (i in 0 until 26) {
                    val xSeed = ((i * 59 + 11) % 100) / 100f
                    val yOffset = ((phase + i * 0.09f) % 1f)
                    val sway = sin((phase * 2.0 * PI) + i * 0.9).toFloat() * (14f + (i % 3) * 6f)
                    val radius = 2.2f + (i % 4) * 1.3f
                    drawCircle(
                        color = flakeColor.copy(alpha = flakeColor.alpha * (0.55f + (i % 3) * 0.22f)),
                        radius = radius,
                        center = Offset(w * xSeed + sway, h * yOffset)
                    )
                }
            }
            WeatherConditionType.CLEAR_DAY -> {
                val pulse = 0.84f + 0.16f * sin(phase * 2.0 * PI).toFloat()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SolarGoldGlow.copy(alpha = if (tokens.isDark) 0.18f else 0.30f),
                            SolarAmber.copy(alpha = 0.05f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.82f, h * 0.16f),
                        radius = w * 0.45f * pulse
                    ),
                    radius = w * 0.45f * pulse,
                    center = Offset(w * 0.82f, h * 0.16f)
                )
            }
            WeatherConditionType.CLEAR_NIGHT, WeatherConditionType.PARTLY_CLOUDY_NIGHT -> {
                val starColor = if (tokens.isDark) Color.White else Color(0xFF3E68B8)
                for (i in 0 until 18) {
                    val x = w * (((i * 83 + 17) % 94) / 100f + 0.03f)
                    val y = h * (((i * 37 + 9) % 76) / 100f + 0.04f)
                    val twinkle = (0.30f + 0.70f * ((sin((phase * 2.0 * PI) + i * 1.4) + 1.0) / 2.0)).toFloat()
                    drawCircle(
                        color = starColor.copy(alpha = 0.52f * twinkle),
                        radius = 1.5f + (i % 3) * 0.9f,
                        center = Offset(x, y)
                    )
                }
            }
            WeatherConditionType.THUNDERSTORM -> {
                val flashWindow = if (phase in 0.72f..0.76f || phase in 0.78f..0.81f) 0.24f else 0f
                if (flashWindow > 0f) {
                    drawRect(color = StormIndigo.copy(alpha = flashWindow))
                }
                val rainColor = StormIndigo.copy(alpha = 0.38f)
                for (i in 0 until 20) {
                    val xSeed = ((i * 67 + 23) % 100) / 100f
                    val yOffset = ((fastPhase + i * 0.15f) % 1f)
                    val sx = w * xSeed
                    val sy = h * yOffset
                    drawLine(
                        color = rainColor,
                        start = Offset(sx, sy),
                        end = Offset(sx - 12f, sy + 28f),
                        strokeWidth = 2.4f,
                        cap = StrokeCap.Round
                    )
                }
            }
            WeatherConditionType.OVERCAST, WeatherConditionType.FOG, WeatherConditionType.PARTLY_CLOUDY_DAY -> {
                val driftX = w * (0.20f + 0.60f * ((cos(phase * 2.0 * PI) + 1.0) / 2.0).toFloat())
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            GlassWhite.copy(alpha = if (tokens.isDark) 0.07f else 0.24f),
                            Color.Transparent
                        ),
                        center = Offset(driftX, h * 0.28f),
                        radius = w * 0.45f
                    ),
                    radius = w * 0.45f,
                    center = Offset(driftX, h * 0.28f)
                )
            }
        }
    }
}
