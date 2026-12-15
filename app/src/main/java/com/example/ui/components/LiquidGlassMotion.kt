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
import androidx.compose.ui.graphics.StrokeCap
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
        dynamicEnabled: Boolean
    ): DynamicWeatherAtmosphere {
        if (!dynamicEnabled || condition == null) {
            return resolveStaticPreset(tint, isDark)
        }

        return if (isDark) {
            when (condition) {
                WeatherConditionType.CLEAR_DAY -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFFFDFB0),
                    bottomGlassColor = Color(0xFF4F5D6B),
                    accentGlow = SolarGoldGlow,
                    rimHighlight = Color(0xFFFFF3D4),
                    screenScrimTop = Color(0x2035240E),
                    screenScrimMid = Color(0x4C222D38),
                    screenScrimBottom = Color(0xB80E161E)
                )
                WeatherConditionType.CLEAR_NIGHT -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF2F446B),
                    bottomGlassColor = Color(0xFF0E1728),
                    accentGlow = Color(0xFFB5D4FF),
                    rimHighlight = Color(0xFFDDEAFF),
                    screenScrimTop = Color(0x78091224),
                    screenScrimMid = Color(0xA60B1528),
                    screenScrimBottom = Color(0xE0060B16)
                )
                WeatherConditionType.PARTLY_CLOUDY_DAY, WeatherConditionType.SHOWERS_SUN -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFF3E6DA),
                    bottomGlassColor = Color(0xFF334658),
                    accentGlow = SolarGoldGlow,
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0x281A242E),
                    screenScrimMid = Color(0x5A16222D),
                    screenScrimBottom = Color(0xBA0D151D)
                )
                WeatherConditionType.PARTLY_CLOUDY_NIGHT -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF364860),
                    bottomGlassColor = Color(0xFF141E2B),
                    accentGlow = FrostIce,
                    rimHighlight = Color(0xFFD6E6F8),
                    screenScrimTop = Color(0x6E0E1826),
                    screenScrimMid = Color(0x9C101B29),
                    screenScrimBottom = Color(0xDA0A121C)
                )
                WeatherConditionType.RAIN, WeatherConditionType.DRIZZLE -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF7FAAC8),
                    bottomGlassColor = Color(0xFF1B3349),
                    accentGlow = SkyRainBlue,
                    rimHighlight = Color(0xFFD8F0FF),
                    screenScrimTop = Color(0x52122A40),
                    screenScrimMid = Color(0x88102436),
                    screenScrimBottom = Color(0xCE0B1926)
                )
                WeatherConditionType.THUNDERSTORM -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF5D538A),
                    bottomGlassColor = Color(0xFF191933),
                    accentGlow = StormIndigo,
                    rimHighlight = Color(0xFFE0DAFF),
                    screenScrimTop = Color(0x6E1B1633),
                    screenScrimMid = Color(0xA214132B),
                    screenScrimBottom = Color(0xDF0B0B1C)
                )
                WeatherConditionType.SNOW -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFE4F2FF),
                    bottomGlassColor = Color(0xFF4F6980),
                    accentGlow = FrostIce,
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0x38283E52),
                    screenScrimMid = Color(0x6C1F3345),
                    screenScrimBottom = Color(0xB812202E)
                )
                WeatherConditionType.OVERCAST, WeatherConditionType.FOG -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFC8D2DC),
                    bottomGlassColor = Color(0xFF3A4854),
                    accentGlow = Color(0xFFD7E3EE),
                    rimHighlight = Color(0xFFF4F8FC),
                    screenScrimTop = Color(0x4624303B),
                    screenScrimMid = Color(0x781D2832),
                    screenScrimBottom = Color(0xC6121A22)
                )
            }
        } else {
            // LIGHT LIQUID FROSTED GLASS PALETTE
            when (condition) {
                WeatherConditionType.CLEAR_DAY -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFFFFAF0),
                    bottomGlassColor = Color(0xFFFDE8C9),
                    accentGlow = Color(0xFFE38C0E),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0x58FFF8EE),
                    screenScrimMid = Color(0x78F4ECE2),
                    screenScrimBottom = Color(0x9CE3EBF2)
                )
                WeatherConditionType.CLEAR_NIGHT, WeatherConditionType.PARTLY_CLOUDY_NIGHT -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFEBF2FC),
                    bottomGlassColor = Color(0xFFC9D9F0),
                    accentGlow = Color(0xFF3E68B8),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0x68DCE7F7),
                    screenScrimMid = Color(0x88CFDDF0),
                    screenScrimBottom = Color(0xA8BACBE3)
                )
                WeatherConditionType.RAIN, WeatherConditionType.DRIZZLE -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFEDF6FD),
                    bottomGlassColor = Color(0xFFC7E0F4),
                    accentGlow = Color(0xFF1D74C5),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0x62E3F0FA),
                    screenScrimMid = Color(0x84CFE2F2),
                    screenScrimBottom = Color(0xA6BDD4E8)
                )
                WeatherConditionType.THUNDERSTORM -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFF0EDFA),
                    bottomGlassColor = Color(0xFFD4CEF0),
                    accentGlow = Color(0xFF5D4DC4),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0x68E4E0F5),
                    screenScrimMid = Color(0x88D1CBEB),
                    screenScrimBottom = Color(0xAAC0B9E0)
                )
                WeatherConditionType.SNOW -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFFFFFFF),
                    bottomGlassColor = Color(0xFFDCECF9),
                    accentGlow = Color(0xFF2884C8),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0x78F4FAFF),
                    screenScrimMid = Color(0x94E3F0FA),
                    screenScrimBottom = Color(0xB4D2E4F4)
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
                    topGlassColor = Color(0xFFEAF4FF),
                    bottomGlassColor = Color(0xFF33495E),
                    accentGlow = FrostIce,
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0x2C152433),
                    screenScrimMid = Color(0x5E13202E),
                    screenScrimBottom = Color(0xBE0B141D)
                )
                GlassTintPreset.WARM_DAWN -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFF4EAE0),
                    bottomGlassColor = Color(0xFF3B434B),
                    accentGlow = SolarGoldGlow,
                    rimHighlight = Color(0xFFFFF7EC),
                    screenScrimTop = Color(0x220E1720),
                    screenScrimMid = Color(0x52121D26),
                    screenScrimBottom = Color(0xB80E161D)
                )
                GlassTintPreset.DEEP_SLATE -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF253747),
                    bottomGlassColor = Color(0xFF101922),
                    accentGlow = SkyRainBlue,
                    rimHighlight = Color(0xFFD9ECFF),
                    screenScrimTop = Color(0x880D1620),
                    screenScrimMid = Color(0xAA0E1720),
                    screenScrimBottom = Color(0xDE0A1118)
                )
                GlassTintPreset.CRISP_MIST -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFE6F2FC),
                    bottomGlassColor = Color(0xFF2B4154),
                    accentGlow = FrostIce,
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0x361B2E40),
                    screenScrimMid = Color(0x66162635),
                    screenScrimBottom = Color(0xBA0F1A24)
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
 * - Spring press squash & bouncy release rebound
 * - Expanding translucent liquid caustic wave + specular flash on every click
 */
fun Modifier.liquidClickable(
    enabled: Boolean = true,
    cornerRadius: Dp = 16.dp,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.955f else 1f,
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
                val alpha = ((1f - p) * 0.36f).coerceIn(0f, 0.36f)
                val maxRadius = size.maxDimension * 0.85f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            pulseColor.copy(alpha = alpha),
                            pulseColor.copy(alpha = alpha * 0.3f),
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
            indication = ripple(color = pulseColor.copy(alpha = 0.45f)),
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
 * Smoothly animated weather-reactive translucent fill + subtle drifting liquid caustic sheen
 * + dual-tone prismatic glass specular border.
 */
fun Modifier.liquidFrostedGlass(
    cornerRadius: Dp = 24.dp,
    opacity: Float = 0.24f,
    tint: GlassTintPreset = GlassTintPreset.LIQUID_CRYSTAL,
    condition: WeatherConditionType? = null,
    dynamicWeatherAppearance: Boolean = true,
    elevated: Boolean = false,
    animatedSheen: Boolean = false
): Modifier = composed {
    val tokens = LocalLiquidTokens.current
    val targetAtmo = WeatherAtmosphereResolver.resolve(
        condition = condition,
        tint = tint,
        isDark = tokens.isDark,
        dynamicEnabled = dynamicWeatherAppearance
    )

    val topColor by animateColorAsState(
        targetValue = targetAtmo.topGlassColor,
        animationSpec = tween(650),
        label = "glass_top_color"
    )
    val bottomColor by animateColorAsState(
        targetValue = targetAtmo.bottomGlassColor,
        animationSpec = tween(650),
        label = "glass_bottom_color"
    )
    val rimColor by animateColorAsState(
        targetValue = targetAtmo.rimHighlight,
        animationSpec = tween(650),
        label = "glass_rim_color"
    )

    val shape = RoundedCornerShape(cornerRadius)
    val topAlpha = if (tokens.isDark) {
        (opacity + if (elevated) 0.10f else 0.04f).coerceIn(0.14f, 0.60f)
    } else {
        (opacity + if (elevated) 0.44f else 0.36f).coerceIn(0.46f, 0.86f)
    }
    val bottomAlpha = if (tokens.isDark) {
        (opacity * 0.72f + if (elevated) 0.06f else 0.02f).coerceIn(0.12f, 0.52f)
    } else {
        (opacity + if (elevated) 0.28f else 0.20f).coerceIn(0.34f, 0.74f)
    }

    val sheenFraction = if (animatedSheen) {
        val transition = rememberInfiniteTransition(label = "liquid_sheen")
        val f by transition.animateFloat(
            initialValue = -0.35f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7200, easing = LinearEasing),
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
            )
        )
        .drawWithContent {
            // Subtle liquid glass inner specular arc highlight along top-left curvature
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        rimColor.copy(alpha = if (tokens.isDark) 0.16f else 0.42f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.18f, size.height * 0.06f),
                    radius = size.maxDimension * 0.72f
                )
            )
            // Optional drifting liquid glass shimmer ribbon
            if (animatedSheen && sheenFraction in -0.3f..1.3f) {
                val cx = size.width * sheenFraction
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            rimColor.copy(alpha = if (tokens.isDark) 0.11f else 0.24f),
                            Color.Transparent
                        ),
                        start = Offset(cx - size.width * 0.28f, 0f),
                        end = Offset(cx + size.width * 0.28f, size.height)
                    )
                )
            }
            drawContent()
        }
        .border(
            width = if (elevated) 1.25.dp else 1.1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    rimColor.copy(alpha = if (tokens.isDark) 0.68f else 0.94f),
                    rimColor.copy(alpha = if (tokens.isDark) 0.18f else 0.40f),
                    targetAtmo.accentGlow.copy(alpha = if (tokens.isDark) 0.36f else 0.45f)
                )
            ),
            shape = shape
        )
}

/**
 * Dynamic live weather ambient particles rendered inside the liquid frosted widget card
 * so the widget visibly changes its living atmosphere per current weather!
 */
@Composable
fun DynamicWeatherParticlesOverlay(
    condition: WeatherConditionType,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) return
    val tokens = LocalLiquidTokens.current
    val transition = rememberInfiniteTransition(label = "weather_particles")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_phase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        when (condition) {
            WeatherConditionType.RAIN, WeatherConditionType.DRIZZLE, WeatherConditionType.SHOWERS_SUN -> {
                val dropColor = if (tokens.isDark) SkyRainBlue.copy(alpha = 0.28f) else Color(0xFF1D74C5).copy(alpha = 0.22f)
                val count = if (condition == WeatherConditionType.SHOWERS_SUN) 10 else 18
                for (i in 0 until count) {
                    val xSeed = ((i * 73 + 19) % 100) / 100f
                    val yOffset = ((phase + (i * 0.17f)) % 1f)
                    val sx = w * xSeed
                    val sy = h * (yOffset * 1.15f - 0.10f)
                    val len = h * 0.11f
                    drawLine(
                        color = dropColor,
                        start = Offset(sx, sy),
                        end = Offset(sx - len * 0.26f, sy + len),
                        strokeWidth = 2.2f,
                        cap = StrokeCap.Round
                    )
                }
            }
            WeatherConditionType.SNOW -> {
                val flakeColor = if (tokens.isDark) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.85f)
                for (i in 0 until 18) {
                    val xSeed = ((i * 61 + 11) % 100) / 100f
                    val yOffset = ((phase + i * 0.13f) % 1f)
                    val sway = sin((phase * 2.0 * PI) + i).toFloat() * 14f
                    drawCircle(
                        color = flakeColor,
                        radius = (2.5f + (i % 3) * 1.4f),
                        center = Offset(w * xSeed + sway, h * yOffset)
                    )
                }
            }
            WeatherConditionType.CLEAR_DAY -> {
                // Soft warm sun-caustic bokeh glow pulsing in upper-right corner
                val pulse = 0.85f + 0.15f * sin(phase * 2.0 * PI).toFloat()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SolarGoldGlow.copy(alpha = if (tokens.isDark) 0.22f else 0.30f),
                            SolarAmber.copy(alpha = 0.06f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.80f, h * 0.18f),
                        radius = w * 0.42f * pulse
                    ),
                    radius = w * 0.42f * pulse,
                    center = Offset(w * 0.80f, h * 0.18f)
                )
            }
            WeatherConditionType.CLEAR_NIGHT, WeatherConditionType.PARTLY_CLOUDY_NIGHT -> {
                val starColor = if (tokens.isDark) Color.White else Color(0xFF3E68B8)
                for (i in 0 until 14) {
                    val x = w * (((i * 83 + 17) % 94) / 100f + 0.03f)
                    val y = h * (((i * 37 + 9) % 72) / 100f + 0.04f)
                    val twinkle = (0.35f + 0.65f * ((sin((phase * 2.0 * PI) + i * 1.4) + 1.0) / 2.0)).toFloat()
                    drawCircle(
                        color = starColor.copy(alpha = 0.42f * twinkle),
                        radius = 1.6f + (i % 2) * 1.2f,
                        center = Offset(x, y)
                    )
                }
            }
            WeatherConditionType.THUNDERSTORM -> {
                // Subtle electric flash pulse on specific beat
                val flashWindow = if (phase in 0.72f..0.77f || phase in 0.79f..0.82f) 0.22f else 0f
                if (flashWindow > 0f) {
                    drawRect(color = StormIndigo.copy(alpha = flashWindow))
                }
                val rainColor = StormIndigo.copy(alpha = 0.28f)
                for (i in 0 until 14) {
                    val xSeed = ((i * 67 + 23) % 100) / 100f
                    val yOffset = ((phase * 1.5f + i * 0.19f) % 1f)
                    val sx = w * xSeed
                    val sy = h * yOffset
                    drawLine(
                        color = rainColor,
                        start = Offset(sx, sy),
                        end = Offset(sx - 10f, sy + 24f),
                        strokeWidth = 2.2f,
                        cap = StrokeCap.Round
                    )
                }
            }
            WeatherConditionType.OVERCAST, WeatherConditionType.FOG, WeatherConditionType.PARTLY_CLOUDY_DAY -> {
                // Gentle drifting mist orb
                val driftX = w * (0.25f + 0.50f * ((cos(phase * 2.0 * PI) + 1.0) / 2.0).toFloat())
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            GlassWhite.copy(alpha = if (tokens.isDark) 0.10f else 0.26f),
                            Color.Transparent
                        ),
                        center = Offset(driftX, h * 0.30f),
                        radius = w * 0.45f
                    ),
                    radius = w * 0.45f,
                    center = Offset(driftX, h * 0.30f)
                )
            }
        }
    }
}
