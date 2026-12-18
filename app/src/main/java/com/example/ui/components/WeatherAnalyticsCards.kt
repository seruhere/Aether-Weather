package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.DeviceThermostat
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DailyPoint
import com.example.model.HourlyPoint
import com.example.model.UnitDisplayMode
import com.example.model.WeatherConditionType
import com.example.model.WeatherFormatters
import com.example.model.WeatherSnapshot
import com.example.model.WidgetPreferences
import com.example.ui.theme.AqiGood
import com.example.ui.theme.AqiHazardous
import com.example.ui.theme.AqiModerate
import com.example.ui.theme.AqiSensitive
import com.example.ui.theme.AqiUnhealthy
import com.example.ui.theme.FrostIce
import com.example.ui.theme.LocalLiquidTokens
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.SkyRainBlue
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SolarGoldGlow
import com.example.ui.theme.SolarOrange
import com.example.ui.theme.StatusCautionOrange
import com.example.ui.theme.StatusDangerRed
import com.example.ui.theme.StatusModerateAmber
import com.example.ui.theme.StatusOkGreen
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class VitalSeverity {
    OK, MODERATE, DANGER
}

private enum class VitalMotionStyle {
    BREATHE, SWAY_WIND, BOB_DROP, ROTATE_SUN, GAUGE_TILT
}

@Composable
private fun AnimatedVitalIconBadge(
    icon: ImageVector,
    severity: VitalSeverity,
    motionStyle: VitalMotionStyle,
    modifier: Modifier = Modifier
) {
    val statusColor = when (severity) {
        VitalSeverity.OK -> StatusOkGreen
        VitalSeverity.MODERATE -> StatusModerateAmber
        VitalSeverity.DANGER -> StatusDangerRed
    }
    val cycleMs = when (severity) {
        VitalSeverity.OK -> 2200
        VitalSeverity.MODERATE -> 1500
        VitalSeverity.DANGER -> 900
    }

    val transition = rememberInfiniteTransition(label = "vital_anim_${motionStyle.name}")
    val pulseState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "vital_pulse"
    )
    val swingState = transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleMs, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "vital_swing"
    )

    Box(
        modifier = modifier.size(34.dp),
        contentAlignment = Alignment.Center
    ) {
        // Animated expanding status halo ring (faster & brighter in Red Danger, calm in Green OK)
        Canvas(modifier = Modifier.size(34.dp)) {
            val pulse = pulseState.value
            val baseR = size.minDimension * 0.36f
            val expandR = baseR + (size.minDimension * 0.16f) * pulse
            val ringAlpha = ((1f - pulse) * if (severity == VitalSeverity.DANGER) 0.72f else 0.42f).coerceIn(0f, 1f)
            drawCircle(
                color = statusColor.copy(alpha = 0.16f),
                radius = baseR
            )
            drawCircle(
                color = statusColor.copy(alpha = ringAlpha),
                radius = expandR,
                style = Stroke(width = if (severity == VitalSeverity.DANGER) 2.2.dp.toPx() else 1.4.dp.toPx())
            )
        }

        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = statusColor,
            modifier = Modifier
                .size(18.dp)
                .graphicsLayer {
                    val swing = swingState.value
                    when (motionStyle) {
                        VitalMotionStyle.BREATHE -> {
                            val s = 0.94f + 0.12f * ((swing + 1f) / 2f)
                            scaleX = s
                            scaleY = s
                        }
                        VitalMotionStyle.SWAY_WIND -> {
                            translationX = swing * 2.8f
                        }
                        VitalMotionStyle.BOB_DROP -> {
                            translationY = swing * 2.4f
                        }
                        VitalMotionStyle.ROTATE_SUN -> {
                            rotationZ = swing * 18f
                            val s = 0.95f + 0.10f * ((swing + 1f) / 2f)
                            scaleX = s
                            scaleY = s
                        }
                        VitalMotionStyle.GAUGE_TILT -> {
                            rotationZ = swing * 10f
                        }
                    }
                }
        )
    }
}

@Composable
private fun StatusPill(label: String, severity: VitalSeverity) {
    val tokens = LocalLiquidTokens.current
    val color = when (severity) {
        VitalSeverity.OK -> StatusOkGreen
        VitalSeverity.MODERATE -> StatusModerateAmber
        VitalSeverity.DANGER -> StatusDangerRed
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = if (tokens.isDark) 0.22f else 0.18f))
            .border(0.8.dp, color.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp
            ),
            color = if (tokens.isDark) color else color.copy(alpha = 1f),
            maxLines = 1
        )
    }
}

@Composable
fun HourlyForecastAndPrecipCard(
    hourly: List<HourlyPoint>,
    condition: WeatherConditionType,
    isWindy: Boolean,
    preferences: WidgetPreferences,
    modifier: Modifier = Modifier
) {
    if (hourly.isEmpty()) return
    val tokens = LocalLiquidTokens.current
    var selectedHourIndex by remember(hourly) { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .frostedGlassSurface(
                cornerRadius = 26.dp,
                opacity = preferences.glassOpacity,
                tint = preferences.glassTint,
                condition = condition,
                dynamicWeatherAppearance = preferences.dynamicWeatherAppearance,
                isWindy = isWindy
            )
            .padding(16.dp)
            .testTag("hourly_forecast_card"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = tokens.accentHighlight,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.label_hourly_forecast),
                    style = MaterialTheme.typography.titleMedium,
                    color = tokens.primaryText
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LegendDot(color = tokens.accentHighlight, label = "Temp")
                LegendDot(color = SkyRainBlue, label = "Rain %")
            }
        }

        HourlyDualChart(
            hourly = hourly.take(16),
            selectedIndex = selectedHourIndex.coerceIn(0, (hourly.take(16).lastIndex).coerceAtLeast(0)),
            modifier = Modifier
                .fillMaxWidth()
                .height(116.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            itemsIndexed(hourly) { index, point ->
                val isSelected = index == selectedHourIndex
                val displayHour = if (index == 0) {
                    "Now"
                } else {
                    WeatherFormatters.formatHourLabelFromIso(point.timeIso, preferences.use24HourClock)
                }
                val ptCondition = WeatherFormatters.mapWmoToCondition(
                    point.weatherCode,
                    point.isDay,
                    point.precipProbability
                )
                Column(
                    modifier = Modifier
                        .width(66.dp)
                        .liquidClickable(cornerRadius = 16.dp) { selectedHourIndex = index }
                        .background(
                            if (isSelected) tokens.accentHighlight.copy(alpha = if (tokens.isDark) 0.24f else 0.18f)
                            else tokens.pillBackground,
                            RoundedCornerShape(16.dp)
                        )
                        .border(
                            width = if (isSelected) 1.2.dp else 0.8.dp,
                            color = if (isSelected) tokens.accentHighlight else tokens.pillBorder,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(vertical = 10.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = displayHour,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) tokens.accentHighlight else tokens.secondaryText,
                        maxLines = 1
                    )
                    VolumetricWeatherArtwork(
                        condition = ptCondition,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = WeatherFormatters.formatCompactTemp(point.tempF, preferences.unitMode),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = tokens.primaryText
                    )
                    Text(
                        text = "${point.precipProbability}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (point.precipProbability >= 25) SkyRainBlue else tokens.mutedText
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    val tokens = LocalLiquidTokens.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tokens.secondaryText
        )
    }
}

@Composable
private fun HourlyDualChart(
    hourly: List<HourlyPoint>,
    selectedIndex: Int,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidTokens.current
    val minTemp = remember(hourly) { (hourly.minOfOrNull { it.tempF } ?: 50.0) - 3.0 }
    val maxTemp = remember(hourly) { (hourly.maxOfOrNull { it.tempF } ?: 80.0) + 3.0 }
    val guideColor = if (tokens.isDark) Color.White.copy(alpha = 0.14f) else Color(0xFF13202C).copy(alpha = 0.10f)

    Canvas(modifier = modifier) {
        if (hourly.size < 2) return@Canvas
        val w = size.width
        val h = size.height
        val padTop = 14f
        val padBottom = 10f
        val chartH = h - padTop - padBottom
        val stepX = w / (hourly.size - 1).toFloat()

        for (i in 0..2) {
            val y = padTop + chartH * (i / 2f)
            drawLine(
                color = guideColor,
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
            )
        }

        val barW = (stepX * 0.42f).coerceIn(6f, 18f)
        hourly.forEachIndexed { idx, pt ->
            val probFrac = (pt.precipProbability / 100f).coerceIn(0f, 1f)
            if (probFrac > 0.02f) {
                val barH = chartH * probFrac * 0.65f
                val cx = idx * stepX
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(SkyRainBlue.copy(alpha = 0.72f), SkyRainBlue.copy(alpha = 0.16f)),
                        startY = h - padBottom - barH,
                        endY = h - padBottom
                    ),
                    topLeft = Offset((cx - barW / 2f).coerceIn(0f, w - barW), h - padBottom - barH),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                )
            }
        }

        val span = (maxTemp - minTemp).coerceAtLeast(1.0)
        val points = hourly.mapIndexed { idx, pt ->
            val norm = ((pt.tempF - minTemp) / span).toFloat().coerceIn(0f, 1f)
            Offset(
                x = idx * stepX,
                y = padTop + chartH * (1f - norm)
            )
        }

        val curvePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 0 until points.lastIndex) {
                val p0 = points[i]
                val p1 = points[i + 1]
                val midX = (p0.x + p1.x) / 2f
                cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
            }
        }

        val fillPath = Path().apply {
            addPath(curvePath)
            lineTo(points.last().x, h - padBottom)
            lineTo(points.first().x, h - padBottom)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(SolarAmber.copy(alpha = 0.28f), Color.Transparent),
                startY = padTop,
                endY = h - padBottom
            )
        )

        drawPath(
            path = curvePath,
            brush = Brush.horizontalGradient(
                if (tokens.isDark) listOf(SolarGoldGlow, SolarAmber, FrostIce)
                else listOf(SolarOrange, SolarAmber, SkyRainBlue)
            ),
            style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
        )

        val focusPt = points.getOrElse(selectedIndex) { points.first() }
        drawCircle(
            color = tokens.accentHighlight,
            radius = 6.dp.toPx(),
            center = focusPt
        )
        drawCircle(
            color = Color.White,
            radius = 2.6.dp.toPx(),
            center = focusPt
        )
    }
}

/**
 * Unified Atmospheric Vitals Section:
 * Displays AQI, UV Index, Wind, Humidity, and Pressure together,
 * each equipped with live animated status-colored icons (Green = OK, Amber = Moderate, Red = Dangerous).
 */
@Composable
fun AtmosphericVitalsSection(
    snapshot: WeatherSnapshot,
    preferences: WidgetPreferences,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidTokens.current
    val airQuality = snapshot.airQuality
    val uvMaxToday = snapshot.daily.firstOrNull()?.uvMax ?: snapshot.uvIndex

    val aqiSeverity = when {
        airQuality.usAqi <= 50 -> VitalSeverity.OK
        airQuality.usAqi <= 125 -> VitalSeverity.MODERATE
        else -> VitalSeverity.DANGER
    }
    val uvSeverity = when {
        airQuality.uvIndex < 3.0 -> VitalSeverity.OK
        airQuality.uvIndex < 7.0 -> VitalSeverity.MODERATE
        else -> VitalSeverity.DANGER
    }
    val windSeverity = when {
        snapshot.windMph < 12.0 -> VitalSeverity.OK
        snapshot.windMph < 24.0 -> VitalSeverity.MODERATE
        else -> VitalSeverity.DANGER
    }
    val windStatusLabel = when (windSeverity) {
        VitalSeverity.OK -> "Calm OK"
        VitalSeverity.MODERATE -> "Breezy"
        VitalSeverity.DANGER -> "High Wind"
    }
    val humiditySeverity = when {
        snapshot.humidityPercent in 30..65 -> VitalSeverity.OK
        snapshot.humidityPercent in 20..78 -> VitalSeverity.MODERATE
        else -> VitalSeverity.DANGER
    }
    val humidityStatusLabel = when {
        snapshot.humidityPercent in 30..65 -> "OK"
        snapshot.humidityPercent < 20 -> "Very Dry"
        snapshot.humidityPercent < 30 -> "Dry"
        snapshot.humidityPercent <= 78 -> "Humid"
        else -> "Extreme"
    }
    val pressureSeverity = when {
        snapshot.pressureHpa in 1005.0..1025.0 -> VitalSeverity.OK
        snapshot.pressureHpa in 990.0..1035.0 -> VitalSeverity.MODERATE
        else -> VitalSeverity.DANGER
    }
    val pressureStatusLabel = when (pressureSeverity) {
        VitalSeverity.OK -> "Steady OK"
        VitalSeverity.MODERATE -> "Shifting"
        VitalSeverity.DANGER -> "Extreme"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("aqi_uv_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ROW 1: Air Quality (AQI) + UV Index with animated Green/Amber/Red icons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1.22f)
                    .frostedGlassSurface(
                        cornerRadius = 24.dp,
                        opacity = preferences.glassOpacity,
                        tint = preferences.glassTint,
                        condition = snapshot.conditionType,
                        dynamicWeatherAppearance = preferences.dynamicWeatherAppearance,
                        isWindy = snapshot.isWindy
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AnimatedVitalIconBadge(
                            icon = Icons.Rounded.Eco,
                            severity = aqiSeverity,
                            motionStyle = VitalMotionStyle.BREATHE
                        )
                        Text(
                            text = "AQI",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = tokens.primaryText
                        )
                    }
                    StatusPill(
                        label = WeatherFormatters.aqiCategory(airQuality.usAqi),
                        severity = aqiSeverity
                    )
                }

                Text(
                    text = "${airQuality.usAqi}",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = OutfitFontFamily,
                        fontSize = 32.sp
                    ),
                    color = tokens.primaryText
                )

                val aqiFrac = (airQuality.usAqi / 200f).coerceIn(0.04f, 1f)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                ) {
                    val r = CornerRadius(size.height / 2f, size.height / 2f)
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            listOf(AqiGood, AqiModerate, AqiSensitive, AqiUnhealthy, AqiHazardous)
                        ),
                        size = size,
                        cornerRadius = r
                    )
                    drawCircle(
                        color = if (tokens.isDark) Color.White else Color(0xFF13202C),
                        radius = size.height * 0.72f,
                        center = Offset((size.width * aqiFrac).coerceIn(size.height, size.width - size.height), size.height / 2f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PollutantBadge("PM2.5", "${airQuality.pm25.roundToInt()}")
                    PollutantBadge("PM10", "${airQuality.pm10.roundToInt()}")
                    PollutantBadge("O₃", "${airQuality.ozone.roundToInt()}")
                }
            }

            Column(
                modifier = Modifier
                    .weight(0.98f)
                    .frostedGlassSurface(
                        cornerRadius = 24.dp,
                        opacity = preferences.glassOpacity,
                        tint = preferences.glassTint,
                        condition = snapshot.conditionType,
                        dynamicWeatherAppearance = preferences.dynamicWeatherAppearance,
                        isWindy = snapshot.isWindy
                    )
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AnimatedVitalIconBadge(
                            icon = Icons.Rounded.WbSunny,
                            severity = uvSeverity,
                            motionStyle = VitalMotionStyle.ROTATE_SUN
                        )
                        Text(
                            text = "UV",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = tokens.primaryText
                        )
                    }
                    StatusPill(
                        label = WeatherFormatters.uvCategory(airQuality.uvIndex),
                        severity = uvSeverity
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(68.dp)
                ) {
                    UvArcGauge(
                        uvIndex = airQuality.uvIndex,
                        modifier = Modifier.size(68.dp)
                    )
                    Text(
                        text = String.format("%.1f", airQuality.uvIndex),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = tokens.primaryText,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
                Text(
                    text = "Peak ${String.format("%.0f", uvMaxToday)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.secondaryText
                )
            }
        }

        // ROW 2: Wind, Humidity, and Pressure with live animated Green/Amber/Red status icons!
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("vitals_wind_humidity_pressure_row"),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnimatedVitalCard(
                title = stringResource(R.string.label_wind),
                value = WeatherFormatters.formatWind(snapshot.windMph, preferences.unitMode),
                subtitle = WeatherFormatters.windCardinal(snapshot.windDirectionDeg),
                statusLabel = windStatusLabel,
                severity = windSeverity,
                icon = Icons.Rounded.Air,
                motionStyle = VitalMotionStyle.SWAY_WIND,
                snapshot = snapshot,
                preferences = preferences,
                modifier = Modifier.weight(1f)
            )
            AnimatedVitalCard(
                title = stringResource(R.string.label_humidity),
                value = "${snapshot.humidityPercent}%",
                subtitle = "Dew comfort",
                statusLabel = humidityStatusLabel,
                severity = humiditySeverity,
                icon = Icons.Rounded.WaterDrop,
                motionStyle = VitalMotionStyle.BOB_DROP,
                snapshot = snapshot,
                preferences = preferences,
                modifier = Modifier.weight(1f)
            )
            AnimatedVitalCard(
                title = stringResource(R.string.label_pressure),
                value = "${snapshot.pressureHpa.roundToInt()}",
                subtitle = "hPa",
                statusLabel = pressureStatusLabel,
                severity = pressureSeverity,
                icon = Icons.Rounded.Compress,
                motionStyle = VitalMotionStyle.GAUGE_TILT,
                snapshot = snapshot,
                preferences = preferences,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AnimatedVitalCard(
    title: String,
    value: String,
    subtitle: String,
    statusLabel: String,
    severity: VitalSeverity,
    icon: ImageVector,
    motionStyle: VitalMotionStyle,
    snapshot: WeatherSnapshot,
    preferences: WidgetPreferences,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidTokens.current
    Column(
        modifier = modifier
            .frostedGlassSurface(
                cornerRadius = 22.dp,
                opacity = preferences.glassOpacity,
                tint = preferences.glassTint,
                condition = snapshot.conditionType,
                dynamicWeatherAppearance = preferences.dynamicWeatherAppearance,
                isWindy = snapshot.isWindy
            )
            .padding(horizontal = 10.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        AnimatedVitalIconBadge(
            icon = icon,
            severity = severity,
            motionStyle = motionStyle
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = tokens.secondaryText,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = tokens.primaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
            color = tokens.mutedText,
            maxLines = 1
        )
        StatusPill(label = statusLabel, severity = severity)
    }
}

@Composable
private fun PollutantBadge(label: String, value: String) {
    val tokens = LocalLiquidTokens.current
    Column(horizontalAlignment = Alignment.Start) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = tokens.mutedText)
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = tokens.primaryText
        )
    }
}

@Composable
fun SunAndMetricsCard(
    snapshot: WeatherSnapshot,
    preferences: WidgetPreferences,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidTokens.current
    val sunriseLabel = WeatherFormatters.formatClockFromIso(snapshot.sunriseIso, preferences.use24HourClock)
    val sunsetLabel = WeatherFormatters.formatClockFromIso(snapshot.sunsetIso, preferences.use24HourClock)
    val daylightLabel = remember(snapshot.sunriseIso, snapshot.sunsetIso) {
        computeDaylightDuration(snapshot.sunriseIso, snapshot.sunsetIso)
    }
    val rawSolarProgress = remember(snapshot.sunriseIso, snapshot.sunsetIso) {
        computeSolarProgress(snapshot.sunriseIso, snapshot.sunsetIso)
    }
    val solarProgressState = animateFloatAsState(
        targetValue = rawSolarProgress,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessVeryLow),
        label = "solar_arc_progress"
    )
    val trackColor = if (tokens.isDark) Color.White.copy(alpha = 0.24f) else Color(0xFF13202C).copy(alpha = 0.16f)

    val daylightColor = if (tokens.isDark) Color(0xFF6BD4FF) else Color(0xFF007A99)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .frostedGlassSurface(
                cornerRadius = 26.dp,
                opacity = preferences.glassOpacity,
                tint = preferences.glassTint,
                condition = snapshot.conditionType,
                dynamicWeatherAppearance = preferences.dynamicWeatherAppearance,
                isWindy = snapshot.isWindy
            )
            .padding(16.dp)
            .testTag("sun_metrics_card"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.WbTwilight,
                contentDescription = null,
                tint = tokens.accentHighlight,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.label_sun_schedule),
                style = MaterialTheme.typography.titleMedium,
                color = tokens.primaryText
            )
        }

        // Solar Arc with Daylight Time centered directly ABOVE the dotted horizon line in vibrant high-contrast color
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
            ) {
                val solarProgress = solarProgressState.value
                val padX = 24.dp.toPx()
                val horizonY = size.height - 12.dp.toPx()
                val arcW = size.width - padX * 2f
                val arcH = (size.height - 20.dp.toPx()) * 2f

                drawLine(
                    color = trackColor,
                    start = Offset(padX * 0.5f, horizonY),
                    end = Offset(size.width - padX * 0.5f, horizonY),
                    strokeWidth = 1.8f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                )

                drawArc(
                    color = trackColor,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(padX, horizonY - arcH / 2f),
                    size = Size(arcW, arcH),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )

                if (solarProgress > 0f) {
                    drawArc(
                        brush = Brush.horizontalGradient(listOf(SolarOrange, SolarAmber, SolarGoldGlow)),
                        startAngle = 180f,
                        sweepAngle = 180f * solarProgress,
                        useCenter = false,
                        topLeft = Offset(padX, horizonY - arcH / 2f),
                        size = Size(arcW, arcH),
                        style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                val theta = PI * (1.0 - solarProgress)
                val sunX = padX + arcW / 2f + (cos(theta) * (arcW / 2f)).toFloat()
                val sunY = horizonY - (sin(theta) * (arcH / 2f)).toFloat()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(SolarGoldGlow.copy(alpha = 0.65f), Color.Transparent),
                        center = Offset(sunX, sunY),
                        radius = 16.dp.toPx()
                    ),
                    radius = 16.dp.toPx(),
                    center = Offset(sunX, sunY)
                )
                drawCircle(
                    color = SolarAmber,
                    radius = 6.dp.toPx(),
                    center = Offset(sunX, sunY)
                )
            }

            if (daylightLabel.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 20.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(daylightColor.copy(alpha = if (tokens.isDark) 0.16f else 0.12f))
                        .border(0.9.dp, daylightColor.copy(alpha = 0.62f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                        .testTag("daylight_duration_badge")
                ) {
                    Text(
                        text = daylightLabel,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.3.sp
                        ),
                        color = daylightColor
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(stringResource(R.string.label_sunrise), style = MaterialTheme.typography.labelSmall, color = tokens.secondaryText)
                Text(sunriseLabel, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = tokens.primaryText)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(stringResource(R.string.label_sunset), style = MaterialTheme.typography.labelSmall, color = tokens.secondaryText)
                Text(sunsetLabel, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = tokens.primaryText)
            }
        }

        // Feels Like + Visibility Detail Tiles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DetailMetricTile(
                icon = Icons.Rounded.DeviceThermostat,
                label = stringResource(R.string.label_feels_like),
                value = WeatherFormatters.formatPrimaryTemp(snapshot.feelsLikeF, preferences.unitMode),
                modifier = Modifier.weight(1f)
            )
            val visValue = when (preferences.unitMode) {
                UnitDisplayMode.METRIC, UnitDisplayMode.DUAL_C_F ->
                    String.format("%.1f km", snapshot.visibilityMiles * 1.60934)
                else -> String.format("%.1f mi", snapshot.visibilityMiles)
            }
            DetailMetricTile(
                icon = Icons.Rounded.Visibility,
                label = stringResource(R.string.label_visibility),
                value = visValue,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DetailMetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidTokens.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(tokens.pillBackground)
            .border(0.7.dp, tokens.pillBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tokens.accentHighlight,
            modifier = Modifier.size(18.dp)
        )
        Column {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = tokens.mutedText)
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = tokens.primaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TenDayOutlookCard(
    daily: List<DailyPoint>,
    condition: WeatherConditionType,
    isWindy: Boolean,
    preferences: WidgetPreferences,
    modifier: Modifier = Modifier
) {
    if (daily.isEmpty()) return
    val tokens = LocalLiquidTokens.current
    val tenDays = remember(daily) { daily.take(10) }
    val weekLow = remember(tenDays) { tenDays.minOf { it.lowF } }
    val weekHigh = remember(tenDays) { tenDays.maxOf { it.highF } }
    var expandedDayIso by remember { mutableIntStateOf(-1) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .frostedGlassSurface(
                cornerRadius = 26.dp,
                opacity = preferences.glassOpacity,
                tint = preferences.glassTint,
                condition = condition,
                dynamicWeatherAppearance = preferences.dynamicWeatherAppearance,
                isWindy = isWindy
            )
            .padding(16.dp)
            .testTag("ten_day_forecast_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.label_extended_forecast),
                style = MaterialTheme.typography.titleMedium,
                color = tokens.primaryText
            )
            Text(
                text = "${tenDays.size} days",
                style = MaterialTheme.typography.labelMedium,
                color = tokens.accentHighlight
            )
        }

        tenDays.forEachIndexed { idx, day ->
            val dayCond = WeatherFormatters.mapWmoToCondition(day.weatherCode, true, day.precipProbability)
            val isRainy = day.precipProbability >= 40 || day.weatherCode in 51..99
            val isExpanded = expandedDayIso == idx
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidClickable(cornerRadius = 14.dp) {
                        expandedDayIso = if (isExpanded) -1 else idx
                    }
                    .background(tokens.pillBackground, RoundedCornerShape(14.dp))
                    .border(
                        width = if (isExpanded) 1.dp else 0.7.dp,
                        color = if (isExpanded) tokens.accentHighlight else tokens.pillBorder,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.width(88.dp)) {
                        Text(
                            text = day.dayFull,
                            style = MaterialTheme.typography.titleSmall,
                            color = tokens.primaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (day.dateLabel.isNotBlank()) {
                            Text(
                                text = day.dateLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = tokens.mutedText,
                                maxLines = 1
                            )
                        }
                    }
                    VolumetricWeatherArtwork(
                        condition = dayCond,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = if (day.precipProbability >= 10) "${day.precipProbability}%" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = SkyRainBlue,
                        modifier = Modifier.width(30.dp)
                    )
                    Text(
                        text = WeatherFormatters.formatCompactTemp(day.lowF, preferences.unitMode),
                        style = MaterialTheme.typography.labelLarge,
                        color = tokens.secondaryText,
                        modifier = Modifier.width(30.dp)
                    )
                    TemperatureRangeBar(
                        dayLow = day.lowF,
                        dayHigh = day.highF,
                        weekLow = weekLow,
                        weekHigh = weekHigh,
                        isRainy = isRainy,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = WeatherFormatters.formatCompactTemp(day.highF, preferences.unitMode),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = tokens.primaryText,
                        modifier = Modifier.width(32.dp)
                    )
                }

                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically(tween(220)) + fadeIn(tween(220)),
                    exit = shrinkVertically(tween(180)) + fadeOut(tween(160))
                ) {
                    val sr = WeatherFormatters.formatClockFromIso(day.sunriseIso, preferences.use24HourClock)
                    val ss = WeatherFormatters.formatClockFromIso(day.sunsetIso, preferences.use24HourClock)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Sunrise $sr • Sunset $ss",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.secondaryText
                        )
                        Text(
                            text = "UV ${day.uvMax.roundToInt()} • Wind ${WeatherFormatters.formatWind(day.windMaxMph, preferences.unitMode)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.accentHighlight
                        )
                    }
                }
            }
        }
    }
}

private fun parseIsoMinutes(iso: String): Int? {
    val t = iso.substringAfter('T', "")
    if (t.length < 5) return null
    val h = t.substring(0, 2).toIntOrNull() ?: return null
    val m = t.substring(3, 5).toIntOrNull() ?: return null
    return h * 60 + m
}

private fun computeSolarProgress(sunriseIso: String, sunsetIso: String): Float {
    val sr = parseIsoMinutes(sunriseIso) ?: (6 * 60 + 30)
    val ss = parseIsoMinutes(sunsetIso) ?: (18 * 60 + 45)
    val cal = Calendar.getInstance()
    val now = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    if (ss <= sr) return 0.5f
    return ((now - sr).toFloat() / (ss - sr).toFloat()).coerceIn(0f, 1f)
}

private fun computeDaylightDuration(sunriseIso: String, sunsetIso: String): String {
    val sr = parseIsoMinutes(sunriseIso) ?: return ""
    val ss = parseIsoMinutes(sunsetIso) ?: return ""
    val diff = (ss - sr).coerceAtLeast(0)
    val hours = diff / 60
    val mins = diff % 60
    return "${hours}h ${mins}m daylight"
}
