package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DailyPoint
import com.example.model.UnitDisplayMode
import com.example.model.WeatherFormatters
import com.example.model.WeatherSnapshot
import com.example.model.WidgetPreferences
import com.example.ui.theme.LocalLiquidTokens
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.SkyRainBlue
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FrostedWeatherWidgetCard(
    snapshot: WeatherSnapshot,
    preferences: WidgetPreferences,
    onClockClick: () -> Unit,
    onDateClick: () -> Unit,
    onWeatherClick: () -> Unit,
    onLocationClick: () -> Unit,
    onRefreshClick: (() -> Unit)? = null,
    isRefreshing: Boolean = false,
    modifier: Modifier = Modifier
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            val nextTick = 60_000L - (nowMillis % 60_000L)
            delay(nextTick.coerceIn(1_000L, 60_000L))
        }
    }

    val tokens = LocalLiquidTokens.current
    val atmosphere = WeatherAtmosphereResolver.resolve(
        condition = snapshot.conditionType,
        tint = preferences.glassTint,
        isDark = tokens.isDark,
        dynamicEnabled = preferences.dynamicWeatherAppearance,
        isWindy = snapshot.isWindy
    )

    val nowDate = remember(nowMillis) { Date(nowMillis) }
    val timeText = remember(nowDate, preferences.use24HourClock) {
        val pattern = if (preferences.use24HourClock) "HH:mm" else "h:mm"
        SimpleDateFormat(pattern, Locale.getDefault()).format(nowDate)
    }
    val amPmText = remember(nowDate, preferences.use24HourClock) {
        if (preferences.use24HourClock) "" else SimpleDateFormat("a", Locale.getDefault()).format(nowDate).uppercase(Locale.getDefault())
    }
    val fullDateText = remember(nowDate) {
        SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(nowDate)
    }
    val updatedLabel = remember(snapshot.updatedAtMillis, nowMillis) {
        WeatherFormatters.formatRelativeUpdated(snapshot.updatedAtMillis, nowMillis)
    }
    val sunriseText = remember(snapshot.sunriseIso, preferences.use24HourClock) {
        WeatherFormatters.formatClockFromIso(snapshot.sunriseIso, preferences.use24HourClock)
    }
    val sunsetText = remember(snapshot.sunsetIso, preferences.use24HourClock) {
        WeatherFormatters.formatClockFromIso(snapshot.sunsetIso, preferences.use24HourClock)
    }
    val feelsLikeText = remember(snapshot.feelsLikeF, preferences.unitMode) {
        WeatherFormatters.formatPrimaryTemp(snapshot.feelsLikeF, preferences.unitMode)
    }

    val livePulse = rememberInfiniteTransition(label = "live_report_pulse")
    val liveDotAlphaState = livePulse.animateFloat(
        initialValue = 0.40f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "live_dot_alpha"
    )

    val spinAngleState = if (isRefreshing) {
        livePulse.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(850, easing = LinearEasing), RepeatMode.Restart),
            label = "widget_refresh_spin"
        )
    } else null

    val cdClock = stringResource(R.string.cd_open_clock)
    val cdCalendar = stringResource(R.string.cd_open_calendar)
    val cdForecast = stringResource(R.string.cd_open_forecast)
    val cdLocation = stringResource(R.string.cd_location_pill)
    val cdRefresh = stringResource(R.string.cd_refresh_weather)

    // Smooth 28dp outer corner radius with concentric 18dp / 14dp inner elements (no sharp turns!)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .liquidFrostedGlass(
                cornerRadius = 28.dp,
                opacity = preferences.glassOpacity,
                tint = preferences.glassTint,
                condition = snapshot.conditionType,
                dynamicWeatherAppearance = preferences.dynamicWeatherAppearance,
                isWindy = snapshot.isWindy,
                elevated = false,
                animatedSheen = true
            )
    ) {
        val isCompactWidth = maxWidth < 380.dp

        // Live animated weather effects (wind streams, rain + ripples, snow, sun glow, stars, lightning)
        DynamicWeatherParticlesOverlay(
            condition = snapshot.conditionType,
            windMph = snapshot.windMph,
            enabled = preferences.dynamicWeatherAppearance,
            modifier = Modifier.matchParentSize()
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // TOP TWO-COLUMN HERO: Clock & Location (Left) + Live Weather Card (Right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                // LEFT COLUMN: Location Pill + Dynamic Status + Clickable Time + Today Summary + Sunrise/Sunset
                Column(
                    modifier = Modifier.weight(0.95f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Location Pill + Dedicated Widget Refresh Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .liquidClickable(cornerRadius = 14.dp, onClick = onLocationClick)
                                .background(tokens.locationPillBg, RoundedCornerShape(14.dp))
                                .border(0.9.dp, tokens.pillBorder, RoundedCornerShape(14.dp))
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                                .testTag("widget_location_pill")
                                .semantics { contentDescription = cdLocation },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = atmosphere.accentGlow,
                                modifier = Modifier.size(16.dp)
                            )
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Text(
                                    text = snapshot.displayLocation,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = if (isCompactWidth) 12.sp else 13.sp
                                    ),
                                    color = tokens.locationPillText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = updatedLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = tokens.locationPillSubtext,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (onRefreshClick != null) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .liquidClickable(cornerRadius = 14.dp, onClick = onRefreshClick)
                                    .background(tokens.pillBackground, RoundedCornerShape(14.dp))
                                    .border(0.9.dp, tokens.pillBorder, RoundedCornerShape(14.dp))
                                    .testTag("widget_card_refresh_button")
                                    .semantics { contentDescription = cdRefresh },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = cdRefresh,
                                    tint = if (isRefreshing) atmosphere.accentGlow else tokens.primaryText,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .graphicsLayer {
                                            rotationZ = spinAngleState?.value ?: 0f
                                        }
                                )
                            }
                        }
                    }

                    // Dynamic Live Weather Reporting Chip
                    if (preferences.dynamicWeatherAppearance) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(tokens.pillBackground)
                                .border(0.8.dp, atmosphere.accentGlow.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("dynamic_weather_report_badge"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .graphicsLayer { alpha = liveDotAlphaState.value }
                                    .background(atmosphere.accentGlow)
                            )
                            Text(
                                text = snapshot.dynamicReportBadge,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = tokens.primaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // CLICKABLE TIME -> Opens Device Clock App
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidClickable(cornerRadius = 14.dp, onClick = onClockClick)
                            .heightIn(min = 56.dp)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                            .testTag("widget_clock_target")
                            .semantics { contentDescription = cdClock },
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Light,
                                fontSize = if (isCompactWidth) 42.sp else 52.sp,
                                lineHeight = if (isCompactWidth) 46.sp else 56.sp
                            ),
                            color = tokens.primaryText,
                            maxLines = 1
                        )
                        if (amPmText.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = amPmText,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = if (isCompactWidth) 13.sp else 16.sp
                                ),
                                color = tokens.secondaryText,
                                modifier = Modifier.padding(bottom = 7.dp)
                            )
                        }
                    }

                    // Today Summary Line
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WbSunny,
                            contentDescription = null,
                            tint = atmosphere.accentGlow,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = stringResource(R.string.label_today_prefix) + snapshot.todaySummary,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = if (isCompactWidth) 10.sp else 11.sp
                            ),
                            color = tokens.secondaryText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Sunrise & Sunset Pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidClickable(cornerRadius = 12.dp, onClick = onWeatherClick)
                            .background(tokens.pillBackground, RoundedCornerShape(12.dp))
                            .border(0.8.dp, tokens.pillBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("widget_sun_times_pill"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WbTwilight,
                                contentDescription = stringResource(R.string.label_sunrise),
                                tint = atmosphere.accentGlow,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = sunriseText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = tokens.primaryText,
                                maxLines = 1
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NightsStay,
                                contentDescription = stringResource(R.string.label_sunset),
                                tint = tokens.secondaryText,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = sunsetText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = tokens.primaryText,
                                maxLines = 1
                            )
                        }
                    }
                }

                // RIGHT COLUMN: Elevated Liquid Frosted Weather Tile -> Opens Full Weather Forecast
                Column(
                    modifier = Modifier
                        .weight(1.05f)
                        .liquidClickable(cornerRadius = 18.dp, onClick = onWeatherClick)
                        .liquidFrostedGlass(
                            cornerRadius = 18.dp,
                            opacity = preferences.glassOpacity,
                            tint = preferences.glassTint,
                            condition = snapshot.conditionType,
                            dynamicWeatherAppearance = preferences.dynamicWeatherAppearance,
                            isWindy = snapshot.isWindy,
                            elevated = true,
                            animatedSheen = false
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("widget_weather_target")
                        .semantics { contentDescription = cdForecast },
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // Live Animated Volumetric Weather Illustration + UV Arc Gauge
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isCompactWidth) 88.dp else 104.dp)
                    ) {
                        VolumetricWeatherArtwork(
                            condition = snapshot.conditionType,
                            liveMotion = true,
                            modifier = Modifier
                                .size(if (isCompactWidth) 84.dp else 100.dp)
                                .align(Alignment.TopCenter)
                        )

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            UvArcGauge(
                                uvIndex = snapshot.uvIndex,
                                modifier = Modifier.size(if (isCompactWidth) 34.dp else 38.dp)
                            )
                            Text(
                                text = "UV ${snapshot.uvIndex.toInt()}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                color = tokens.secondaryText
                            )
                        }
                    }

                    // Primary Temperature + High/Low badge
                    val primaryTemp = WeatherFormatters.formatPrimaryTemp(snapshot.currentTempF, preferences.unitMode)
                    val secondaryTemp = WeatherFormatters.formatSecondaryTemp(snapshot.currentTempF, preferences.unitMode)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = primaryTemp,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = if (isCompactWidth) 32.sp else 38.sp,
                                lineHeight = if (isCompactWidth) 35.sp else 41.sp
                            ),
                            color = tokens.primaryText,
                            maxLines = 1
                        )
                        Text(
                            text = "↑${WeatherFormatters.formatCompactTemp(snapshot.highF, preferences.unitMode)} ↓${WeatherFormatters.formatCompactTemp(snapshot.lowF, preferences.unitMode)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = tokens.secondaryText,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }

                    // Dual Secondary Temp & Condition
                    Text(
                        text = if (secondaryTemp != null) {
                            "$secondaryTemp • ${snapshot.conditionLabel}"
                        } else {
                            snapshot.conditionLabel
                        },
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = if (isCompactWidth) 11.sp else 12.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = tokens.primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // "Feels like" directly inside the widget!
                    Text(
                        text = "${stringResource(R.string.label_feels_like)} $feelsLikeText",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = tokens.accentHighlight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("widget_feels_like")
                    )
                }
            }

            // ERGONOMIC FULL-WIDTH CLICKABLE DATE & DAY BAR -> Easy thumb reach to open Device Calendar App!
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidClickable(cornerRadius = 15.dp, onClick = onDateClick)
                    .background(tokens.pillBackground, RoundedCornerShape(15.dp))
                    .border(0.9.dp, tokens.pillBorder, RoundedCornerShape(15.dp))
                    .heightIn(min = 52.dp)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("widget_date_target")
                    .semantics { contentDescription = cdCalendar },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = atmosphere.accentGlow,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = fullDateText,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = tokens.primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = tokens.secondaryText,
                    modifier = Modifier.size(18.dp)
                )
            }

            // BOTTOM METRICS STRIP: Precipitation, Wind, and Humidity cleanly on the bottom!
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("widget_bottom_metrics_strip"),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BottomVitalPill(
                    icon = Icons.Rounded.Umbrella,
                    iconTint = SkyRainBlue,
                    label = stringResource(R.string.label_precip),
                    value = "${snapshot.precipProbability}%",
                    onClick = onWeatherClick,
                    modifier = Modifier.weight(1f)
                )
                BottomVitalPill(
                    icon = Icons.Rounded.Air,
                    iconTint = atmosphere.accentGlow,
                    label = stringResource(R.string.label_wind),
                    value = WeatherFormatters.formatWind(snapshot.windMph, preferences.unitMode),
                    onClick = onWeatherClick,
                    modifier = Modifier.weight(1f)
                )
                BottomVitalPill(
                    icon = Icons.Rounded.WaterDrop,
                    iconTint = SkyRainBlue,
                    label = stringResource(R.string.label_humidity),
                    value = "${snapshot.humidityPercent}%",
                    onClick = onWeatherClick,
                    modifier = Modifier.weight(1f)
                )
            }

            // BOTTOM 5-DAY FORECAST STRIP -> Clicking opens Full Weather Forecast
            val fiveDays = remember(snapshot.daily) {
                if (snapshot.daily.size >= 6) snapshot.daily.drop(1).take(5) else snapshot.daily.take(5)
            }
            if (fiveDays.isNotEmpty()) {
                val weekLow = remember(fiveDays) { fiveDays.minOf { it.lowF } }
                val weekHigh = remember(fiveDays) { fiveDays.maxOf { it.highF } }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("widget_five_day_strip"),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    fiveDays.forEach { day ->
                        FiveDayGlassPill(
                            day = day,
                            weekLow = weekLow,
                            weekHigh = weekHigh,
                            unitMode = preferences.unitMode,
                            onClick = onWeatherClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomVitalPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: androidx.compose.ui.graphics.Color,
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidTokens.current
    Row(
        modifier = modifier
            .liquidClickable(cornerRadius = 14.dp, onClick = onClick)
            .background(tokens.pillBackground, RoundedCornerShape(14.dp))
            .border(0.8.dp, tokens.pillBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Column {
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp
                ),
                color = tokens.primaryText,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = tokens.secondaryText,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FiveDayGlassPill(
    day: DailyPoint,
    weekLow: Double,
    weekHigh: Double,
    unitMode: UnitDisplayMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidTokens.current
    val condition = WeatherFormatters.mapWmoToCondition(day.weatherCode, isDay = true, precipProb = day.precipProbability)
    val isRainy = day.precipProbability >= 40 || day.weatherCode in 51..99

    Column(
        modifier = modifier
            .liquidClickable(cornerRadius = 14.dp, onClick = onClick)
            .background(tokens.pillBackground, RoundedCornerShape(14.dp))
            .border(0.8.dp, tokens.pillBorder, RoundedCornerShape(14.dp))
            .heightIn(min = 56.dp)
            .padding(horizontal = 5.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            VolumetricWeatherArtwork(
                condition = condition,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = day.dayShort,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = tokens.secondaryText,
                maxLines = 1
            )
            Text(
                text = WeatherFormatters.formatCompactTemp(day.highF, unitMode),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                ),
                color = tokens.primaryText,
                maxLines = 1
            )
        }
        TemperatureRangeBar(
            dayLow = day.lowF,
            dayHigh = day.highF,
            weekLow = weekLow,
            weekHigh = weekHigh,
            isRainy = isRainy
        )
    }
}
