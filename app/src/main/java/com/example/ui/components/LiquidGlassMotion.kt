package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.lerp
import com.example.model.GlassTintPreset
import com.example.model.WeatherConditionType
import com.example.ui.theme.FrostIce
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.LocalLiquidTokens
import com.example.ui.theme.SkyRainBlue
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SolarGoldGlow
import com.example.ui.theme.StormIndigo
import kotlinx.coroutines.delay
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
        val presetBase = resolveStaticPreset(tint, isDark)
        if (!dynamicEnabled || condition == null) {
            return presetBase
        }

        val weatherMood = resolveWeatherMood(condition, isDark, isWindy)
        // Preserve 72% of the selected Atmosphere Tint so switching between Liquid Glass,
        // Warm Dawn, Deep Slate, and Crisp Mist is always dramatically visible, while allowing
        // current weather to subtly shift mood and accent highlights.
        val moodWeight = 0.28f
        return DynamicWeatherAtmosphere(
            topGlassColor = lerp(presetBase.topGlassColor, weatherMood.topGlassColor, moodWeight),
            bottomGlassColor = lerp(presetBase.bottomGlassColor, weatherMood.bottomGlassColor, moodWeight),
            accentGlow = lerp(presetBase.accentGlow, weatherMood.accentGlow, 0.35f),
            rimHighlight = lerp(presetBase.rimHighlight, weatherMood.rimHighlight, moodWeight),
            screenScrimTop = lerp(presetBase.screenScrimTop, weatherMood.screenScrimTop, moodWeight),
            screenScrimMid = lerp(presetBase.screenScrimMid, weatherMood.screenScrimMid, moodWeight),
            screenScrimBottom = lerp(presetBase.screenScrimBottom, weatherMood.screenScrimBottom, moodWeight)
        )
    }

    private fun resolveWeatherMood(
        condition: WeatherConditionType,
        isDark: Boolean,
        isWindy: Boolean
    ): DynamicWeatherAtmosphere {
        return if (isDark) {
            when {
                condition == WeatherConditionType.THUNDERSTORM -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF0A203A),
                    bottomGlassColor = Color(0xFF041326),
                    accentGlow = StormIndigo,
                    rimHighlight = Color(0xFFAED0FF),
                    screenScrimTop = Color(0xEB0A2D54),
                    screenScrimMid = Color(0xF208365E),
                    screenScrimBottom = Color(0xF8042240)
                )
                condition == WeatherConditionType.RAIN || condition == WeatherConditionType.DRIZZLE -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF062338),
                    bottomGlassColor = Color(0xFF031726),
                    accentGlow = SkyRainBlue,
                    rimHighlight = Color(0xFF9EDBFF),
                    screenScrimTop = Color(0xE8053A5C),
                    screenScrimMid = Color(0xF0064B73),
                    screenScrimBottom = Color(0xF704304D)
                )
                condition == WeatherConditionType.SNOW -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF0B2940),
                    bottomGlassColor = Color(0xFF051A2C),
                    accentGlow = FrostIce,
                    rimHighlight = Color(0xFFDDF3FF),
                    screenScrimTop = Color(0xE40B4A6E),
                    screenScrimMid = Color(0xEE0D5A82),
                    screenScrimBottom = Color(0xF5073B59)
                )
                isWindy -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF06263A),
                    bottomGlassColor = Color(0xFF031826),
                    accentGlow = Color(0xFF5CE1FF),
                    rimHighlight = Color(0xFFB8EEFF),
                    screenScrimTop = Color(0xE8054363),
                    screenScrimMid = Color(0xF007547A),
                    screenScrimBottom = Color(0xF7043652)
                )
                condition == WeatherConditionType.CLEAR_DAY -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF062337),
                    bottomGlassColor = Color(0xFF031827),
                    accentGlow = SolarAmber,
                    rimHighlight = Color(0xFFAADDFC),
                    screenScrimTop = Color(0xE8064266),
                    screenScrimMid = Color(0xF008547F),
                    screenScrimBottom = Color(0xF7043958)
                )
                condition == WeatherConditionType.CLEAR_NIGHT || condition == WeatherConditionType.PARTLY_CLOUDY_NIGHT -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF051C30),
                    bottomGlassColor = Color(0xFF02111F),
                    accentGlow = SkyRainBlue,
                    rimHighlight = Color(0xFF9ACCF5),
                    screenScrimTop = Color(0xED042E4D),
                    screenScrimMid = Color(0xF3053B61),
                    screenScrimBottom = Color(0xFA032640)
                )
                else -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF062236),
                    bottomGlassColor = Color(0xFF031826),
                    accentGlow = SolarAmber,
                    rimHighlight = Color(0xFFA2D6F5),
                    screenScrimTop = Color(0xE8064266),
                    screenScrimMid = Color(0xF008527B),
                    screenScrimBottom = Color(0xF7043857)
                )
            }
        } else {
            when {
                condition == WeatherConditionType.CLEAR_DAY -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFF6FBFF),
                    bottomGlassColor = Color(0xFFD9EEFC),
                    accentGlow = Color(0xFF0277BD),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0xCCBEE4FA),
                    screenScrimMid = Color(0xDCD5EEFC),
                    screenScrimBottom = Color(0xE8E8F6FE)
                )
                condition == WeatherConditionType.RAIN || condition == WeatherConditionType.DRIZZLE -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFEEF7FD),
                    bottomGlassColor = Color(0xFFC5E3F6),
                    accentGlow = Color(0xFF026AA7),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0xD0B2D7F0),
                    screenScrimMid = Color(0xDEC8E3F6),
                    screenScrimBottom = Color(0xEADCEEFB)
                )
                condition == WeatherConditionType.THUNDERSTORM -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFECF3FC),
                    bottomGlassColor = Color(0xFFCBDDF5),
                    accentGlow = Color(0xFF2855A8),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0xD2B4CDEB),
                    screenScrimMid = Color(0xE0C8DCF4),
                    screenScrimBottom = Color(0xECDCE9F9)
                )
                condition == WeatherConditionType.SNOW -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFFFFFFF),
                    bottomGlassColor = Color(0xFFDCF0FD),
                    accentGlow = Color(0xFF0284C7),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0xD6D6EEFC),
                    screenScrimMid = Color(0xE4E5F5FE),
                    screenScrimBottom = Color(0xF0F1F9FF)
                )
                isWindy -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFF0FAFF),
                    bottomGlassColor = Color(0xFFC8EBF8),
                    accentGlow = Color(0xFF007B9A),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0xCEB5E3F5),
                    screenScrimMid = Color(0xDDCEEEFA),
                    screenScrimBottom = Color(0xEAE2F6FD)
                )
                else -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFF4FAFF),
                    bottomGlassColor = Color(0xFFD5ECFA),
                    accentGlow = Color(0xFF0277BD),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0xCEBDE2F7),
                    screenScrimMid = Color(0xDDD3ECFA),
                    screenScrimBottom = Color(0xEAE6F5FD)
                )
            }
        }
    }

    private fun resolveStaticPreset(tint: GlassTintPreset, isDark: Boolean): DynamicWeatherAtmosphere {
        return if (isDark) {
            when (tint) {
                GlassTintPreset.LIQUID_CRYSTAL -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF062337),
                    bottomGlassColor = Color(0xFF031827),
                    accentGlow = SolarAmber,
                    rimHighlight = Color(0xFFAADDFC),
                    screenScrimTop = Color(0xE8064266),
                    screenScrimMid = Color(0xF008547F),
                    screenScrimBottom = Color(0xF7043958)
                )
                GlassTintPreset.WARM_DAWN -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF3E191B),
                    bottomGlassColor = Color(0xFF210C12),
                    accentGlow = Color(0xFFFFB347),
                    rimHighlight = Color(0xFFFFCBA4),
                    screenScrimTop = Color(0xE86E291C),
                    screenScrimMid = Color(0xF2541C23),
                    screenScrimBottom = Color(0xF82C1018)
                )
                GlassTintPreset.DEEP_SLATE -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF131C2E),
                    bottomGlassColor = Color(0xFF070B14),
                    accentGlow = Color(0xFF60A5FA),
                    rimHighlight = Color(0xFF94A3B8),
                    screenScrimTop = Color(0xED0F172A),
                    screenScrimMid = Color(0xF40B1120),
                    screenScrimBottom = Color(0xFA050811)
                )
                GlassTintPreset.CRISP_MIST -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFF073633),
                    bottomGlassColor = Color(0xFF041D1C),
                    accentGlow = Color(0xFF34D399),
                    rimHighlight = Color(0xFF7AF2DB),
                    screenScrimTop = Color(0xE8064E4B),
                    screenScrimMid = Color(0xF008635E),
                    screenScrimBottom = Color(0xF704302E)
                )
            }
        } else {
            when (tint) {
                GlassTintPreset.LIQUID_CRYSTAL -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFF6FBFF),
                    bottomGlassColor = Color(0xFFD8EEFC),
                    accentGlow = Color(0xFF0277BD),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0xCCBEE4FA),
                    screenScrimMid = Color(0xDCD5EEFC),
                    screenScrimBottom = Color(0xE8E8F6FE)
                )
                GlassTintPreset.WARM_DAWN -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFFFF8F0),
                    bottomGlassColor = Color(0xFFFCE0C5),
                    accentGlow = Color(0xFFC25100),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0xD4FAD6B4),
                    screenScrimMid = Color(0xE2FCE6CE),
                    screenScrimBottom = Color(0xEEFDF3E7)
                )
                GlassTintPreset.DEEP_SLATE -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFF8FAFC),
                    bottomGlassColor = Color(0xFFCBD5E1),
                    accentGlow = Color(0xFF1D4ED8),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0xD8C1CFE0),
                    screenScrimMid = Color(0xE4D8E1EC),
                    screenScrimBottom = Color(0xF0E8EEF5)
                )
                GlassTintPreset.CRISP_MIST -> DynamicWeatherAtmosphere(
                    topGlassColor = Color(0xFFF2FFFC),
                    bottomGlassColor = Color(0xFFC6F4EA),
                    accentGlow = Color(0xFF047857),
                    rimHighlight = Color(0xFFFFFFFF),
                    screenScrimTop = Color(0xD2B4EDE2),
                    screenScrimMid = Color(0xE0CFF6EE),
                    screenScrimBottom = Color(0xECE8FCF8)
                )
            }
        }
    }
}

/**
 * Scroll-safe GPU Entrance Animation:
 * Preserves full layout height from frame 0 (never pauses or halts LazyColumn scrolling),
 * and animates only GPU alpha + translationY once per composition lifecycle.
 */
@Composable
fun StaggeredGlassEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var hasAnimated by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(if (hasAnimated) 1f else 0f) }

    LaunchedEffect(Unit) {
        if (!hasAnimated) {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
            )
            hasAnimated = true
        }
    }

    androidx.compose.foundation.layout.Box(
        modifier = modifier.graphicsLayer {
            val p = progress.value
            alpha = 0.82f + 0.18f * p
            translationY = (1f - p) * 14f
        }
    ) {
        content()
    }
}

/**
 * Tactile Liquid Click Animation:
 * Smooth spring press & release + expanding luminous liquid ripple wave with matching corner radius.
 * Reads animation state inside graphicsLayer & drawWithContent so parent composables never recompose.
 */
fun Modifier.liquidClickable(
    enabled: Boolean = true,
    cornerRadius: Dp = 18.dp,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scaleState = animateFloatAsState(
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
    val pulseColor = if (tokens.isDark) SkyRainBlue else tokens.accentHighlight

    this
        .graphicsLayer {
            val s = scaleState.value
            scaleX = s
            scaleY = s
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
            indication = ripple(color = pulseColor.copy(alpha = 0.42f)),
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
 * - Deep midnight ocean-blue frosted containers over cerulean sky in Dark Theme (screenshot matched!)
 * - Crisp pearlescent sky frosted glass in Light Theme
 * - Clean continuous rounded corners with smooth animated tint transitions
 */
fun Modifier.liquidFrostedGlass(
    cornerRadius: Dp = 26.dp,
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
    val topAlpha = if (tokens.isDark) {
        (0.72f + opacity * 0.46f + if (elevated) 0.05f else 0f).coerceIn(0.74f, 0.94f)
    } else {
        (0.68f + opacity * 0.52f + if (elevated) 0.06f else 0f).coerceIn(0.70f, 0.94f)
    }
    val bottomAlpha = if (tokens.isDark) {
        (0.80f + opacity * 0.36f).coerceIn(0.82f, 0.96f)
    } else {
        (0.58f + opacity * 0.48f).coerceIn(0.60f, 0.88f)
    }

    val sheenState: State<Float>? = if (animatedSheen) {
        val transition = rememberInfiniteTransition(label = "liquid_sheen")
        transition.animateFloat(
            initialValue = -0.35f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sheen_pos"
        )
    } else null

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
            // Soft liquid refractive highlight at top-left
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        rimColor.copy(alpha = if (tokens.isDark) 0.11f else 0.38f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.16f, size.height * 0.06f),
                    radius = size.maxDimension * 0.65f
                )
            )
            // Subtle drifting liquid glass shimmer ribbon (read inside draw phase -> 0 recompositions)
            val sheenFraction = sheenState?.value ?: -1f
            if (animatedSheen && sheenFraction in -0.3f..1.3f) {
                val cx = size.width * sheenFraction
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            rimColor.copy(alpha = if (tokens.isDark) 0.09f else 0.24f),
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
            width = if (elevated) 1.15.dp else 0.95.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    rimColor.copy(alpha = if (tokens.isDark) 0.38f else 0.94f),
                    rimColor.copy(alpha = if (tokens.isDark) 0.14f else 0.42f),
                    targetAtmo.accentGlow.copy(alpha = if (tokens.isDark) 0.28f else 0.38f)
                )
            ),
            shape = shape
        )
}

/**
 * Live Animated Weather Atmosphere Layer inside the Widget:
 * Supports Sunny (luminous sunbeams + floating sky wisps), Rain (streaks + bottom splash rings),
 * Snow (multi-depth drifting flakes), Windy (flowing aerodynamic wind ribbons),
 * Thunderstorm (lightning + rain), Starlit Night (twinkling stars), and Cloud/Mist drift.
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
    val phaseState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_phase"
    )
    val fastPhaseState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fast_phase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val phase = phaseState.value
        val fastPhase = fastPhaseState.value
        val w = size.width
        val h = size.height

        // 1. LIVE WINDY STREAMLINES whenever wind speed is breezy/windy (>= 12 mph)
        if (isWindy) {
            val windColor = if (tokens.isDark) Color(0xFF67E8F9).copy(alpha = 0.28f) else Color(0xFF0277BD).copy(alpha = 0.22f)
            val streamCount = 5
            for (i in 0 until streamCount) {
                val yBase = h * (0.14f + i * 0.18f)
                val progress = (fastPhase + i * 0.21f) % 1f
                val startX = -w * 0.35f + (w * 1.65f) * progress
                val ribbonLen = w * (0.28f + (i % 3) * 0.08f)
                val amp = 10f + (i % 2) * 6f
                val wavePath = Path().apply {
                    moveTo(x = startX, y = yBase)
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
                    style = Stroke(width = 2.8f, cap = StrokeCap.Round)
                )
            }
        }

        // 2. CONDITION-SPECIFIC LIVE WEATHER ANIMATIONS
        when (condition) {
            WeatherConditionType.RAIN, WeatherConditionType.DRIZZLE, WeatherConditionType.SHOWERS_SUN -> {
                val dropColor = if (tokens.isDark) SkyRainBlue.copy(alpha = 0.42f) else Color(0xFF0277BD).copy(alpha = 0.30f)
                val count = if (condition == WeatherConditionType.SHOWERS_SUN) 16 else 26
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
                    if (yOffset > 0.88f && i % 3 == 0) {
                        val splashProgress = ((yOffset - 0.88f) / 0.12f).coerceIn(0f, 1f)
                        drawCircle(
                            color = dropColor.copy(alpha = (1f - splashProgress) * 0.48f),
                            radius = 4f + splashProgress * 12f,
                            center = Offset(sx - len * 0.28f, h * 0.94f),
                            style = Stroke(width = 1.4f)
                        )
                    }
                }
            }
            WeatherConditionType.SNOW -> {
                val flakeColor = if (tokens.isDark) Color.White.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.92f)
                for (i in 0 until 28) {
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
                // Warm pulsing sun halo + soft rotating sunbeams + drifting sunlit sky wisps
                val pulse = 0.84f + 0.16f * sin(phase * 2.0 * PI).toFloat()
                val sunOrigin = Offset(w * 0.82f, h * 0.14f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SolarGoldGlow.copy(alpha = if (tokens.isDark) 0.24f else 0.34f),
                            SolarAmber.copy(alpha = if (tokens.isDark) 0.08f else 0.12f),
                            Color.Transparent
                        ),
                        center = sunOrigin,
                        radius = w * 0.50f * pulse
                    ),
                    radius = w * 0.50f * pulse,
                    center = sunOrigin
                )
                // Gentle floating luminous dust motes / sky sparkle
                for (i in 0 until 8) {
                    val driftX = w * ((i * 0.13f + phase * 0.35f) % 1.0f)
                    val driftY = h * (0.12f + (i % 4) * 0.18f) + sin(phase * 2.0 * PI + i).toFloat() * 8f
                    val sparkleAlpha = (0.14f + 0.16f * ((sin(phase * 2.0 * PI + i * 1.3) + 1.0) / 2.0)).toFloat()
                    drawCircle(
                        color = SolarGoldGlow.copy(alpha = sparkleAlpha),
                        radius = 2.5f + (i % 3) * 1.4f,
                        center = Offset(driftX, driftY)
                    )
                }
            }
            WeatherConditionType.CLEAR_NIGHT, WeatherConditionType.PARTLY_CLOUDY_NIGHT -> {
                val starColor = if (tokens.isDark) Color.White else Color(0xFF1A5A96)
                for (i in 0 until 20) {
                    val x = w * (((i * 83 + 17) % 94) / 100f + 0.03f)
                    val y = h * (((i * 37 + 9) % 76) / 100f + 0.04f)
                    val twinkle = (0.30f + 0.70f * ((sin((phase * 2.0 * PI) + i * 1.4) + 1.0) / 2.0)).toFloat()
                    drawCircle(
                        color = starColor.copy(alpha = 0.58f * twinkle),
                        radius = 1.5f + (i % 3) * 0.9f,
                        center = Offset(x, y)
                    )
                }
            }
            WeatherConditionType.THUNDERSTORM -> {
                val flashWindow = if (phase in 0.72f..0.76f || phase in 0.78f..0.81f) 0.26f else 0f
                if (flashWindow > 0f) {
                    drawRect(color = StormIndigo.copy(alpha = flashWindow))
                }
                val rainColor = StormIndigo.copy(alpha = 0.42f)
                for (i in 0 until 22) {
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
                val driftX = w * (0.18f + 0.64f * ((cos(phase * 2.0 * PI) + 1.0) / 2.0).toFloat())
                val driftX2 = w * (0.82f - 0.58f * ((sin(phase * 2.0 * PI) + 1.0) / 2.0).toFloat())
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            GlassWhite.copy(alpha = if (tokens.isDark) 0.10f else 0.28f),
                            Color.Transparent
                        ),
                        center = Offset(driftX, h * 0.26f),
                        radius = w * 0.45f
                    ),
                    radius = w * 0.45f,
                    center = Offset(driftX, h * 0.26f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SkyRainBlue.copy(alpha = if (tokens.isDark) 0.08f else 0.18f),
                            Color.Transparent
                        ),
                        center = Offset(driftX2, h * 0.62f),
                        radius = w * 0.36f
                    ),
                    radius = w * 0.36f,
                    center = Offset(driftX2, h * 0.62f)
                )
            }
        }
    }
}
