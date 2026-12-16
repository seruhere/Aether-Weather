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
import androidx.compose.runtime.getValue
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
    val floatOffset = if (liveMotion) {
        val transition = rememberInfiniteTransition(label = "artwork_float")
        val offset by transition.animateFloat(
            initialValue = -3.5f,
            targetValue = 3.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "float_y"
        )
        offset
    } else 0f

    Canvas(
        modifier = modifier.graphicsLayer {
            translationY = floatOffset
        }
    ) {
        val w = size.width
        val h = size.height

        when (condition) {
            WeatherConditionType.CLEAR_DAY -> {
                drawVolumetricSun(Offset(w * 0.50f, h * 0.48f), w * 0.29f)
            }
            WeatherConditionType.CLEAR_NIGHT -> {
                drawVolumetricMoon(Offset(w * 0.52f, h * 0.48f), w * 0.26f)
            }
            WeatherConditionType.PARTLY_CLOUDY_DAY -> {
                drawVolumetricSun(Offset(w * 0.36f, h * 0.34f), w * 0.24f)
                drawFrostedCloud(
                    centerX = w * 0.56f,
                    bottomY = h * 0.72f,
                    scale = w * 0.48f,
                    warmRim = true
                )
            }
            WeatherConditionType.PARTLY_CLOUDY_NIGHT -> {
                drawVolumetricMoon(Offset(w * 0.34f, h * 0.32f), w * 0.21f)
                drawFrostedCloud(
                    centerX = w * 0.56f,
                    bottomY = h * 0.74f,
                    scale = w * 0.48f,
                    warmRim = false
                )
            }
            WeatherConditionType.SHOWERS_SUN -> {
                // Iconic mockup illustration: glowing golden sun + translucent frosted cloud + angled glass rain streaks
                drawVolumetricSun(Offset(w * 0.35f, h * 0.31f), w * 0.24f)
                drawRainStreaks(
                    startX = w * 0.36f,
                    startY = h * 0.67f,
                    width = w * 0.42f,
                    streakLen = h * 0.22f,
                    color = FrostIce.copy(alpha = 0.65f)
                )
                drawFrostedCloud(
                    centerX = w * 0.56f,
                    bottomY = h * 0.67f,
                    scale = w * 0.48f,
                    warmRim = true
                )
            }
            WeatherConditionType.OVERCAST -> {
                drawFrostedCloud(
                    centerX = w * 0.42f,
                    bottomY = h * 0.56f,
                    scale = w * 0.38f,
                    warmRim = false,
                    alphaScale = 0.75f
                )
                drawFrostedCloud(
                    centerX = w * 0.56f,
                    bottomY = h * 0.74f,
                    scale = w * 0.48f,
                    warmRim = false
                )
            }
            WeatherConditionType.FOG -> {
                drawFrostedCloud(
                    centerX = w * 0.50f,
                    bottomY = h * 0.58f,
                    scale = w * 0.46f,
                    warmRim = false
                )
                val barColor = GlassWhite.copy(alpha = 0.55f)
                for (i in 0..2) {
                    val y = h * (0.68f + i * 0.09f)
                    val inset = w * (0.18f + i * 0.06f)
                    drawLine(
                        color = barColor,
                        start = Offset(inset, y),
                        end = Offset(w - inset, y),
                        strokeWidth = w * 0.045f,
                        cap = StrokeCap.Round
                    )
                }
            }
            WeatherConditionType.DRIZZLE, WeatherConditionType.RAIN -> {
                drawRainStreaks(
                    startX = w * 0.26f,
                    startY = h * 0.65f,
                    width = w * 0.48f,
                    streakLen = h * 0.24f,
                    color = SkyRainBlue.copy(alpha = 0.85f)
                )
                drawFrostedCloud(
                    centerX = w * 0.50f,
                    bottomY = h * 0.64f,
                    scale = w * 0.52f,
                    warmRim = false
                )
            }
            WeatherConditionType.SNOW -> {
                drawFrostedCloud(
                    centerX = w * 0.50f,
                    bottomY = h * 0.62f,
                    scale = w * 0.50f,
                    warmRim = false
                )
                val flakes = listOf(
                    Offset(w * 0.34f, h * 0.75f),
                    Offset(w * 0.50f, h * 0.82f),
                    Offset(w * 0.66f, h * 0.74f),
                    Offset(w * 0.42f, h * 0.87f),
                    Offset(w * 0.59f, h * 0.87f)
                )
                flakes.forEach { pt ->
                    drawCircle(
                        color = Color.White.copy(alpha = 0.90f),
                        radius = w * 0.032f,
                        center = pt
                    )
                }
            }
            WeatherConditionType.THUNDERSTORM -> {
                drawRainStreaks(
                    startX = w * 0.24f,
                    startY = h * 0.66f,
                    width = w * 0.52f,
                    streakLen = h * 0.20f,
                    color = SkyRainBlue.copy(alpha = 0.70f)
                )
                drawFrostedCloud(
                    centerX = w * 0.50f,
                    bottomY = h * 0.62f,
                    scale = w * 0.52f,
                    warmRim = false
                )
                val bolt = Path().apply {
                    moveTo(w * 0.53f, h * 0.56f)
                    lineTo(w * 0.43f, h * 0.74f)
                    lineTo(w * 0.51f, h * 0.74f)
                    lineTo(w * 0.46f, h * 0.92f)
                    lineTo(w * 0.61f, h * 0.70f)
                    lineTo(w * 0.53f, h * 0.70f)
                    close()
                }
                drawPath(path = bolt, color = SolarAmber)
            }
        }
    }
}

private fun DrawScope.drawVolumetricSun(center: Offset, radius: Float) {
    // Outer ambient warm halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                SolarGoldGlow.copy(alpha = 0.52f),
                SolarAmber.copy(alpha = 0.16f),
                Color.Transparent
            ),
            center = center,
            radius = radius * 1.65f
        ),
        radius = radius * 1.65f,
        center = center
    )
    // 3D volumetric sun sphere
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFF2B2),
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

private fun DrawScope.drawVolumetricMoon(center: Offset, radius: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                FrostIce.copy(alpha = 0.32f),
                Color.Transparent
            ),
            center = center,
            radius = radius * 1.6f
        ),
        radius = radius * 1.6f,
        center = center
    )
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFF8FAFC), Color(0xFFBBD2E8)),
            start = Offset(center.x - radius, center.y - radius),
            end = Offset(center.x + radius, center.y + radius)
        ),
        radius = radius,
        center = center
    )
    // Tiny sparkles
    drawCircle(Color.White.copy(alpha = 0.85f), radius * 0.10f, Offset(center.x + radius * 1.1f, center.y - radius * 0.75f))
    drawCircle(Color.White.copy(alpha = 0.65f), radius * 0.07f, Offset(center.x - radius * 1.15f, center.y - radius * 0.55f))
}

private fun DrawScope.drawFrostedCloud(
    centerX: Float,
    bottomY: Float,
    scale: Float,
    warmRim: Boolean,
    alphaScale: Float = 1f
) {
    val cloudWidth = scale * 1.45f
    val cloudHeight = scale * 0.84f
    val left = centerX - cloudWidth / 2f

    val cloudPath = Path().apply {
        val baseRadius = cloudHeight * 0.34f
        moveTo(left + baseRadius, bottomY)
        lineTo(left + cloudWidth - baseRadius, bottomY)
        // Right lobe
        cubicTo(
            left + cloudWidth + baseRadius * 0.15f, bottomY,
            left + cloudWidth + baseRadius * 0.12f, bottomY - baseRadius * 1.95f,
            left + cloudWidth - baseRadius * 1.05f, bottomY - baseRadius * 1.85f
        )
        // Top main dome
        cubicTo(
            left + cloudWidth - baseRadius * 1.25f, bottomY - cloudHeight * 1.22f,
            left + baseRadius * 1.10f, bottomY - cloudHeight * 1.22f,
            left + baseRadius * 0.92f, bottomY - baseRadius * 1.70f
        )
        // Left lobe
        cubicTo(
            left - baseRadius * 0.18f, bottomY - baseRadius * 1.70f,
            left - baseRadius * 0.18f, bottomY,
            left + baseRadius, bottomY
        )
        close()
    }

    // Soft glass shadow underneath
    drawOval(
        color = Color(0xFF0E1821).copy(alpha = 0.16f * alphaScale),
        topLeft = Offset(left + cloudWidth * 0.10f, bottomY - cloudHeight * 0.08f),
        size = Size(cloudWidth * 0.80f, cloudHeight * 0.22f)
    )

    // Translucent glass cloud fill
    drawPath(
        path = cloudPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.84f * alphaScale),
                Color(0xFFDDE7F0).copy(alpha = 0.66f * alphaScale),
                Color(0xFFB3C4D4).copy(alpha = 0.54f * alphaScale)
            ),
            startY = bottomY - cloudHeight,
            endY = bottomY
        )
    )

    // Optional warm golden subsurface glow from sun behind cloud
    if (warmRim) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    SolarGoldGlow.copy(alpha = 0.32f * alphaScale),
                    Color.Transparent
                ),
                center = Offset(left + cloudWidth * 0.34f, bottomY - cloudHeight * 0.64f),
                radius = cloudWidth * 0.42f
            ),
            radius = cloudWidth * 0.42f,
            center = Offset(left + cloudWidth * 0.34f, bottomY - cloudHeight * 0.64f)
        )
    }

    // Crisp luminous glass specular rim
    drawPath(
        path = cloudPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.92f * alphaScale),
                Color.White.copy(alpha = 0.28f * alphaScale)
            ),
            startY = bottomY - cloudHeight,
            endY = bottomY
        ),
        style = Stroke(width = (scale * 0.032f).coerceAtLeast(1.8f))
    )
}

private fun DrawScope.drawRainStreaks(
    startX: Float,
    startY: Float,
    width: Float,
    streakLen: Float,
    color: Color
) {
    val count = 4
    val spacing = width / (count - 1).coerceAtLeast(1)
    for (i in 0 until count) {
        val sx = startX + i * spacing
        val sy = startY + if (i % 2 == 1) streakLen * 0.14f else 0f
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(color.copy(alpha = 0.78f), color.copy(alpha = 0.08f)),
                start = Offset(sx, sy),
                end = Offset(sx - streakLen * 0.36f, sy + streakLen)
            ),
            start = Offset(sx, sy),
            end = Offset(sx - streakLen * 0.36f, sy + streakLen),
            strokeWidth = (width * 0.085f).coerceIn(2.4f, 6.5f),
            cap = StrokeCap.Round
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
