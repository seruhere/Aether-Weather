package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.GlassTintPreset
import com.example.model.WeatherConditionType
import com.example.ui.theme.FrostIce
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.SkyRainBlue
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SolarGoldGlow
import com.example.ui.theme.SolarOrange
import com.example.ui.theme.TwilightSlate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun Modifier.frostedGlassSurface(
    cornerRadius: Dp = 26.dp,
    opacity: Float = 0.24f,
    tint: GlassTintPreset = GlassTintPreset.LIQUID_CRYSTAL,
    elevated: Boolean = false,
    condition: WeatherConditionType? = null,
    dynamicWeatherAppearance: Boolean = true,
    isWindy: Boolean = false,
    animatedSheen: Boolean = false
): Modifier = this.liquidFrostedGlass(
    cornerRadius = cornerRadius,
    opacity = opacity,
    tint = tint,
    condition = condition,
    dynamicWeatherAppearance = dynamicWeatherAppearance,
    isWindy = isWindy,
    elevated = elevated,
    animatedSheen = animatedSheen
)

@Composable
fun VolumetricWeatherArtwork(
    condition: WeatherConditionType,
    modifier: Modifier = Modifier,
    liveMotion: Boolean = false
) {
    val floatOffsetState: State<Float>?
    val cyclePhaseState: State<Float>?
    val fastPhaseState: State<Float>?
    val shimmerPhaseState: State<Float>?

    if (liveMotion) {
        val transition = rememberInfiniteTransition(label = "artwork_live_motion")
        floatOffsetState = transition.animateFloat(
            initialValue = -3.0f,
            targetValue = 3.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "float_y"
        )
        cyclePhaseState = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "cycle_phase"
        )
        fastPhaseState = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "fast_phase"
        )
        shimmerPhaseState = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2400, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "shimmer_phase"
        )
    } else {
        floatOffsetState = null
        cyclePhaseState = null
        fastPhaseState = null
        shimmerPhaseState = null
    }

    Canvas(
        modifier = modifier.graphicsLayer {
            translationY = floatOffsetState?.value ?: 0f
        }
    ) {
        val cyclePhase = cyclePhaseState?.value ?: 0.25f
        val fastPhase = fastPhaseState?.value ?: 0.3f
        val shimmerPhase = shimmerPhaseState?.value ?: 0.5f
        val w = size.width
        val h = size.height
        val cloudDrift = if (liveMotion) sin(cyclePhase * 2.0 * PI).toFloat() * (w * 0.032f) else 0f

        when (condition) {
            WeatherConditionType.CLEAR_DAY -> {
                drawVolumetricSun(
                    center = Offset(w * 0.50f, h * 0.48f),
                    radius = w * 0.27f,
                    rotationPhase = cyclePhase,
                    pulsePhase = shimmerPhase,
                    animated = liveMotion
                )
            }
            WeatherConditionType.CLEAR_NIGHT -> {
                drawVolumetricMoon(
                    center = Offset(w * 0.50f, h * 0.48f),
                    radius = w * 0.25f,
                    twinklePhase = cyclePhase,
                    animated = liveMotion
                )
            }
            WeatherConditionType.PARTLY_CLOUDY_DAY -> {
                drawVolumetricSun(
                    center = Offset(w * 0.35f, h * 0.34f),
                    radius = w * 0.22f,
                    rotationPhase = cyclePhase,
                    pulsePhase = shimmerPhase,
                    animated = liveMotion
                )
                drawFrostedCloud(
                    centerX = w * 0.56f + cloudDrift,
                    bottomY = h * 0.73f,
                    scale = w * 0.48f,
                    warmRim = true
                )
            }
            WeatherConditionType.PARTLY_CLOUDY_NIGHT -> {
                drawVolumetricMoon(
                    center = Offset(w * 0.34f, h * 0.32f),
                    radius = w * 0.20f,
                    twinklePhase = cyclePhase,
                    animated = liveMotion
                )
                drawFrostedCloud(
                    centerX = w * 0.56f + cloudDrift,
                    bottomY = h * 0.74f,
                    scale = w * 0.48f,
                    warmRim = false
                )
            }
            WeatherConditionType.SHOWERS_SUN -> {
                drawVolumetricSun(
                    center = Offset(w * 0.35f, h * 0.30f),
                    radius = w * 0.22f,
                    rotationPhase = cyclePhase,
                    pulsePhase = shimmerPhase,
                    animated = liveMotion
                )
                drawRainStreaks(
                    startX = w * 0.36f,
                    startY = h * 0.64f,
                    width = w * 0.44f,
                    streakLen = h * 0.24f,
                    color = Color(0xFF56CCF2),
                    fallPhase = if (liveMotion) fastPhase else 0f,
                    animated = liveMotion
                )
                drawFrostedCloud(
                    centerX = w * 0.56f + cloudDrift * 0.6f,
                    bottomY = h * 0.66f,
                    scale = w * 0.48f,
                    warmRim = true
                )
            }
            WeatherConditionType.OVERCAST -> {
                drawFrostedCloud(
                    centerX = w * 0.40f - cloudDrift * 0.75f,
                    bottomY = h * 0.56f,
                    scale = w * 0.38f,
                    warmRim = false,
                    alphaScale = 0.78f
                )
                drawFrostedCloud(
                    centerX = w * 0.56f + cloudDrift,
                    bottomY = h * 0.74f,
                    scale = w * 0.48f,
                    warmRim = false
                )
            }
            WeatherConditionType.FOG -> {
                drawFrostedCloud(
                    centerX = w * 0.50f + cloudDrift * 0.5f,
                    bottomY = h * 0.57f,
                    scale = w * 0.46f,
                    warmRim = false
                )
                val barColor = GlassWhite.copy(alpha = 0.76f)
                for (i in 0..2) {
                    val y = h * (0.67f + i * 0.095f)
                    val waveShift = if (liveMotion) sin(cyclePhase * 2.0 * PI + i * 1.1).toFloat() * (w * 0.05f) else 0f
                    val inset = w * (0.16f + i * 0.05f)
                    drawLine(
                        color = barColor,
                        start = Offset(inset + waveShift, y),
                        end = Offset(w - inset + waveShift, y),
                        strokeWidth = (w * 0.045f).coerceAtLeast(2.2f),
                        cap = StrokeCap.Round
                    )
                }
            }
            WeatherConditionType.DRIZZLE, WeatherConditionType.RAIN -> {
                drawRainStreaks(
                    startX = w * 0.24f,
                    startY = h * 0.61f,
                    width = w * 0.52f,
                    streakLen = h * 0.27f,
                    color = Color(0xFF38BDF8),
                    fallPhase = if (liveMotion) fastPhase else 0f,
                    animated = liveMotion
                )
                drawFrostedCloud(
                    centerX = w * 0.50f + cloudDrift * 0.45f,
                    bottomY = h * 0.63f,
                    scale = w * 0.52f,
                    warmRim = false,
                    stormTint = true
                )
            }
            WeatherConditionType.SNOW -> {
                drawSnowflakesFalling(
                    startX = w * 0.26f,
                    startY = h * 0.60f,
                    width = w * 0.48f,
                    fallDepth = h * 0.34f,
                    flakeRadius = (w * 0.034f).coerceAtLeast(1.8f),
                    fallPhase = if (liveMotion) cyclePhase else 0.2f,
                    animated = liveMotion
                )
                drawFrostedCloud(
                    centerX = w * 0.50f + cloudDrift * 0.4f,
                    bottomY = h * 0.61f,
                    scale = w * 0.50f,
                    warmRim = false
                )
            }
            WeatherConditionType.THUNDERSTORM -> {
                val flashActive = !liveMotion ||
                    (cyclePhase in 0.14f..0.22f) ||
                    (cyclePhase in 0.62f..0.72f) ||
                    (cyclePhase in 0.75f..0.81f)
                val boltAlpha = if (!liveMotion) 1f else if (flashActive) 1f else 0.52f
                drawRainStreaks(
                    startX = w * 0.24f,
                    startY = h * 0.63f,
                    width = w * 0.52f,
                    streakLen = h * 0.23f,
                    color = Color(0xFF60A5FA),
                    fallPhase = if (liveMotion) fastPhase else 0f,
                    animated = liveMotion
                )
                drawFrostedCloud(
                    centerX = w * 0.50f + cloudDrift * 0.4f,
                    bottomY = h * 0.61f,
                    scale = w * 0.52f,
                    warmRim = false,
                    stormTint = true
                )
                val bolt = Path().apply {
                    moveTo(w * 0.54f, h * 0.54f)
                    lineTo(w * 0.42f, h * 0.73f)
                    lineTo(w * 0.51f, h * 0.73f)
                    lineTo(w * 0.45f, h * 0.93f)
                    lineTo(w * 0.63f, h * 0.68f)
                    lineTo(w * 0.53f, h * 0.68f)
                    close()
                }
                if (flashActive) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(SolarAmber.copy(alpha = 0.46f), Color.Transparent),
                            center = Offset(w * 0.52f, h * 0.74f),
                            radius = w * 0.30f
                        ),
                        radius = w * 0.30f,
                        center = Offset(w * 0.52f, h * 0.74f)
                    )
                }
                drawPath(path = bolt, color = Color(0xFFFACC15).copy(alpha = boltAlpha))
            }
        }
    }
}

private fun DrawScope.drawVolumetricSun(
    center: Offset,
    radius: Float,
    rotationPhase: Float = 0f,
    pulsePhase: Float = 0.5f,
    animated: Boolean = false
) {
    val haloScale = if (animated) 1.58f + pulsePhase * 0.22f else 1.65f
    // Outer ambient warm halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                SolarGoldGlow.copy(alpha = 0.58f),
                SolarAmber.copy(alpha = 0.18f),
                Color.Transparent
            ),
            center = center,
            radius = radius * haloScale
        ),
        radius = radius * haloScale,
        center = center
    )

    // Rotating volumetric sun rays
    val rayCount = 8
    val baseAngle = rotationPhase * 2.0 * PI
    for (i in 0 until rayCount) {
        val theta = baseAngle + (i * 2.0 * PI / rayCount)
        val innerR = radius * 1.14f
        val outerR = radius * (if (i % 2 == 0) 1.46f else 1.34f)
        val start = Offset(
            center.x + (cos(theta) * innerR).toFloat(),
            center.y + (sin(theta) * innerR).toFloat()
        )
        val end = Offset(
            center.x + (cos(theta) * outerR).toFloat(),
            center.y + (sin(theta) * outerR).toFloat()
        )
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(SolarGoldGlow, SolarAmber.copy(alpha = 0.18f)),
                start = start,
                end = end
            ),
            start = start,
            end = end,
            strokeWidth = (radius * 0.14f).coerceAtLeast(1.8f),
            cap = StrokeCap.Round
        )
    }

    // 3D volumetric sun sphere with glossy highlight
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFF7CC),
                SolarAmber,
                SolarOrange
            ),
            center = Offset(center.x - radius * 0.28f, center.y - radius * 0.28f),
            radius = radius * 1.35f
        ),
        radius = radius,
        center = center
    )
}

private fun DrawScope.drawVolumetricMoon(
    center: Offset,
    radius: Float,
    twinklePhase: Float = 0f,
    animated: Boolean = false
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                FrostIce.copy(alpha = 0.38f),
                Color.Transparent
            ),
            center = center,
            radius = radius * 1.65f
        ),
        radius = radius * 1.65f,
        center = center
    )
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFB3D0EA)),
            start = Offset(center.x - radius, center.y - radius),
            end = Offset(center.x + radius, center.y + radius)
        ),
        radius = radius,
        center = center
    )
    // Twinkling stars
    val starOffsets = listOf(
        Offset(center.x + radius * 1.15f, center.y - radius * 0.78f),
        Offset(center.x - radius * 1.18f, center.y - radius * 0.56f),
        Offset(center.x + radius * 0.92f, center.y + radius * 0.85f)
    )
    starOffsets.forEachIndexed { idx, pt ->
        val twinkle = if (animated) {
            (0.35f + 0.65f * ((sin(twinklePhase * 2.0 * PI + idx * 1.9) + 1.0) / 2.0)).toFloat()
        } else 0.8f
        drawCircle(
            color = Color.White.copy(alpha = twinkle),
            radius = radius * (0.09f + (idx % 2) * 0.04f) * (0.8f + 0.35f * twinkle),
            center = pt
        )
    }
}

private fun DrawScope.drawFrostedCloud(
    centerX: Float,
    bottomY: Float,
    scale: Float,
    warmRim: Boolean,
    alphaScale: Float = 1f,
    stormTint: Boolean = false
) {
    val cloudWidth = scale * 1.45f
    val cloudHeight = scale * 0.84f
    val left = centerX - cloudWidth / 2f

    val cloudPath = Path().apply {
        val baseRadius = cloudHeight * 0.34f
        moveTo(left + baseRadius, bottomY)
        lineTo(left + cloudWidth - baseRadius, bottomY)
        cubicTo(
            left + cloudWidth + baseRadius * 0.15f, bottomY,
            left + cloudWidth + baseRadius * 0.12f, bottomY - baseRadius * 1.95f,
            left + cloudWidth - baseRadius * 1.05f, bottomY - baseRadius * 1.85f
        )
        cubicTo(
            left + cloudWidth - baseRadius * 1.25f, bottomY - cloudHeight * 1.22f,
            left + baseRadius * 1.10f, bottomY - cloudHeight * 1.22f,
            left + baseRadius * 0.92f, bottomY - baseRadius * 1.70f
        )
        cubicTo(
            left - baseRadius * 0.18f, bottomY - baseRadius * 1.70f,
            left - baseRadius * 0.18f, bottomY,
            left + baseRadius, bottomY
        )
        close()
    }

    drawOval(
        color = Color(0xFF0A141E).copy(alpha = 0.22f * alphaScale),
        topLeft = Offset(left + cloudWidth * 0.08f, bottomY - cloudHeight * 0.06f),
        size = Size(cloudWidth * 0.84f, cloudHeight * 0.24f)
    )

    val fillColors = if (stormTint) {
        listOf(
            Color(0xFFE2ECF6).copy(alpha = 0.92f * alphaScale),
            Color(0xFF9FB6CD).copy(alpha = 0.86f * alphaScale),
            Color(0xFF6B85A1).copy(alpha = 0.82f * alphaScale)
        )
    } else {
        listOf(
            Color.White.copy(alpha = 0.96f * alphaScale),
            Color(0xFFDCEAF7).copy(alpha = 0.84f * alphaScale),
            Color(0xFFAECCE4).copy(alpha = 0.74f * alphaScale)
        )
    }

    drawPath(
        path = cloudPath,
        brush = Brush.verticalGradient(
            colors = fillColors,
            startY = bottomY - cloudHeight,
            endY = bottomY
        )
    )

    if (warmRim) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    SolarGoldGlow.copy(alpha = 0.36f * alphaScale),
                    Color.Transparent
                ),
                center = Offset(left + cloudWidth * 0.34f, bottomY - cloudHeight * 0.64f),
                radius = cloudWidth * 0.42f
            ),
            radius = cloudWidth * 0.42f,
            center = Offset(left + cloudWidth * 0.34f, bottomY - cloudHeight * 0.64f)
        )
    }

    drawPath(
        path = cloudPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.98f * alphaScale),
                Color.White.copy(alpha = 0.42f * alphaScale)
            ),
            startY = bottomY - cloudHeight,
            endY = bottomY
        ),
        style = Stroke(width = (scale * 0.036f).coerceAtLeast(1.8f))
    )
}

private fun DrawScope.drawRainStreaks(
    startX: Float,
    startY: Float,
    width: Float,
    streakLen: Float,
    color: Color,
    fallPhase: Float = 0f,
    animated: Boolean = false
) {
    val count = 5
    val spacing = width / (count - 1).coerceAtLeast(1)
    for (i in 0 until count) {
        val sxBase = startX + i * spacing
        val prog = if (animated) (fallPhase + i * 0.22f) % 1f else 0.15f * (i % 2)
        val dx = -streakLen * 0.34f * prog
        val dy = streakLen * 0.62f * prog
        val fade = if (animated) (1f - prog * 0.45f) else 0.9f
        val sx = sxBase + dx
        val sy = startY + dy
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(color.copy(alpha = 0.95f * fade), color.copy(alpha = 0.12f)),
                start = Offset(sx, sy),
                end = Offset(sx - streakLen * 0.32f, sy + streakLen * 0.72f)
            ),
            start = Offset(sx, sy),
            end = Offset(sx - streakLen * 0.32f, sy + streakLen * 0.72f),
            strokeWidth = (width * 0.075f).coerceIn(2.0f, 5.5f),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawSnowflakesFalling(
    startX: Float,
    startY: Float,
    width: Float,
    fallDepth: Float,
    flakeRadius: Float,
    fallPhase: Float,
    animated: Boolean
) {
    val count = 8
    for (i in 0 until count) {
        val xFrac = (i + 0.5f) / count.toFloat()
        val prog = if (animated) (fallPhase + i * 0.19f) % 1f else (i % 3) * 0.28f + 0.15f
        val sway = if (animated) sin(fallPhase * 2.0 * PI + i * 1.4).toFloat() * (width * 0.06f) else 0f
        val cx = startX + width * xFrac + sway
        val cy = startY + fallDepth * prog
        val alpha = if (animated) (1f - prog * 0.55f).coerceIn(0.25f, 1f) else 0.92f
        val r = flakeRadius * (0.78f + (i % 3) * 0.22f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = alpha), Color(0xFFBAE6FD).copy(alpha = alpha * 0.55f)),
                center = Offset(cx, cy),
                radius = r * 1.3f
            ),
            radius = r,
            center = Offset(cx, cy)
        )
    }
}

@Composable
fun UvArcGauge(
    uvIndex: Double,
    modifier: Modifier = Modifier
) {
    val normalized = (uvIndex / 11.0).toFloat().coerceIn(0.05f, 1f)
    val tokens = com.example.ui.theme.LocalLiquidTokens.current
    val trackColor = if (tokens.isDark) Color.White.copy(alpha = 0.26f) else Color(0xFF13202C).copy(alpha = 0.18f)
    val needleColor = if (tokens.isDark) Color.White.copy(alpha = 0.94f) else Color(0xFF13202C)

    Canvas(modifier = modifier) {
        val strokeW = size.minDimension * 0.11f
        val pad = strokeW * 1.1f
        val arcDiameter = size.minDimension - pad * 2f
        val topLeft = Offset((size.width - arcDiameter) / 2f, pad)
        val arcSize = Size(arcDiameter, arcDiameter)

        // Track arc (150° to 390° => 240° sweep)
        drawArc(
            color = trackColor,
            startAngle = 150f,
            sweepAngle = 240f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )

        // Active luminous sweep
        drawArc(
            brush = Brush.horizontalGradient(
                colors = if (tokens.isDark) listOf(FrostIce, SolarGoldGlow, SolarAmber)
                else listOf(SkyRainBlue, SolarAmber, SolarOrange)
            ),
            startAngle = 150f,
            sweepAngle = 240f * normalized,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )

        // Center pivot + needle pointing to current UV angle
        val center = Offset(topLeft.x + arcDiameter / 2f, topLeft.y + arcDiameter / 2f)
        val angleDeg = 150f + 240f * normalized
        val angleRad = angleDeg * (PI / 180.0)
        val needleLen = arcDiameter * 0.36f
        val tip = Offset(
            x = center.x + (cos(angleRad) * needleLen).toFloat(),
            y = center.y + (sin(angleRad) * needleLen).toFloat()
        )
        drawLine(
            color = needleColor,
            start = center,
            end = tip,
            strokeWidth = strokeW * 0.55f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = needleColor,
            radius = strokeW * 0.55f,
            center = center
        )
    }
}

@Composable
fun TemperatureRangeBar(
    dayLow: Double,
    dayHigh: Double,
    weekLow: Double,
    weekHigh: Double,
    isRainy: Boolean,
    modifier: Modifier = Modifier
) {
    val span = (weekHigh - weekLow).coerceAtLeast(1.0)
    val startFrac = ((dayLow - weekLow) / span).toFloat().coerceIn(0f, 0.85f)
    val endFrac = ((dayHigh - weekLow) / span).toFloat().coerceIn(startFrac + 0.14f, 1f)
    val tokens = com.example.ui.theme.LocalLiquidTokens.current
    val trackColor = if (tokens.isDark) Color.White.copy(alpha = 0.22f) else Color(0xFF13202C).copy(alpha = 0.14f)

    Canvas(modifier = modifier.height(6.dp).fillMaxWidth()) {
        val trackHeight = size.height * 0.65f
        val yTop = (size.height - trackHeight) / 2f
        val radius = CornerRadius(trackHeight / 2f, trackHeight / 2f)

        drawRoundRect(
            color = trackColor,
            topLeft = Offset(0f, yTop),
            size = Size(size.width, trackHeight),
            cornerRadius = radius
        )

        val activeStart = size.width * startFrac
        val activeWidth = (size.width * (endFrac - startFrac)).coerceAtLeast(trackHeight * 1.5f)
        val barColors = if (isRainy) {
            if (tokens.isDark) listOf(SkyRainBlue.copy(alpha = 0.7f), FrostIce)
            else listOf(Color(0xFF1D74C5), SkyRainBlue)
        } else {
            if (tokens.isDark) listOf(SolarAmber.copy(alpha = 0.75f), SolarGoldGlow)
            else listOf(SolarOrange, SolarAmber)
        }

        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = barColors,
                startX = activeStart,
                endX = activeStart + activeWidth
            ),
            topLeft = Offset(activeStart, yTop),
            size = Size(activeWidth, trackHeight),
            cornerRadius = radius
        )

        // Glowing range indicator bead (echoes the mockup's slider dot)
        drawCircle(
            color = if (isRainy) (if (tokens.isDark) FrostIce else SkyRainBlue) else (if (tokens.isDark) SolarGoldGlow else SolarOrange),
            radius = size.height * 0.52f,
            center = Offset((activeStart + activeWidth).coerceAtMost(size.width - size.height * 0.52f), size.height / 2f)
        )
    }
}
