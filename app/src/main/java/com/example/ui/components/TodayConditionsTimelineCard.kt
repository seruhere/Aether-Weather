package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.HourlyPoint
import com.example.model.WeatherFormatters
import com.example.model.WeatherSnapshot
import com.example.model.WidgetPreferences
import com.example.ui.theme.LocalLiquidTokens
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.SkyRainBlue
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.StatusModerateAmber
import com.example.ui.theme.StatusOkGreen
import java.util.Locale
import kotlin.math.roundToInt

private enum class ConditionTimelineTab(
    val labelRes: Int,
    val icon: ImageVector,
    val tagKey: String
) {
    PRECIPITATION(R.string.tab_precipitation, Icons.Rounded.WaterDrop, "precipitation"),
    WIND(R.string.tab_wind, Icons.Rounded.Air, "wind"),
    HUMIDITY(R.string.tab_humidity, Icons.Rounded.Opacity, "humidity")
}

@Composable
fun TodayConditionsTimelineCard(
    snapshot: WeatherSnapshot,
    preferences: WidgetPreferences,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidTokens.current
    val timelineHours = remember(snapshot.todayHourly, snapshot.hourly) {
        snapshot.todayHourly.ifEmpty { snapshot.hourly }
    }
    if (timelineHours.isEmpty()) return

    var selectedTab by remember { mutableStateOf(ConditionTimelineTab.PRECIPITATION) }
    val rowState = rememberLazyListState()
    val nowIndex = remember(timelineHours) {
        timelineHours.indexOfFirst { it.hourLabel == "Now" }.coerceAtLeast(0)
    }

    LaunchedEffect(selectedTab, nowIndex) {
        if (nowIndex > 1) {
            rowState.scrollToItem((nowIndex - 1).coerceAtLeast(0))
        }
    }

    val precipAccent = if (tokens.isDark) Color(0xFF4FC3F7) else Color(0xFF0277BD)
    val windAccent = if (tokens.isDark) Color(0xFF38E8FF) else Color(0xFF007A99)
    val humidityAccent = if (tokens.isDark) Color(0xFF64E3B1) else Color(0xFF0D8A62)

    val activeAccent = when (selectedTab) {
        ConditionTimelineTab.PRECIPITATION -> precipAccent
        ConditionTimelineTab.WIND -> windAccent
        ConditionTimelineTab.HUMIDITY -> humidityAccent
    }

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
            .testTag("today_conditions_timeline_card"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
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
                    imageVector = Icons.Rounded.Timeline,
                    contentDescription = null,
                    tint = activeAccent,
                    modifier = Modifier.size(19.dp)
                )
                Text(
                    text = stringResource(R.string.label_today_timeline),
                    style = MaterialTheme.typography.titleMedium,
                    color = tokens.primaryText
                )
            }
            Text(
                text = "Today",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = activeAccent
            )
        }

        // Top 3-Option Switcher (only one timeline shown at a time)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(tokens.pillBackground)
                .border(0.8.dp, tokens.pillBorder, RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ConditionTimelineTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                val tabAccent = when (tab) {
                    ConditionTimelineTab.PRECIPITATION -> precipAccent
                    ConditionTimelineTab.WIND -> windAccent
                    ConditionTimelineTab.HUMIDITY -> humidityAccent
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .liquidClickable(cornerRadius = 12.dp) { selectedTab = tab }
                        .background(
                            if (isSelected) tabAccent.copy(alpha = if (tokens.isDark) 0.24f else 0.18f)
                            else Color.Transparent
                        )
                        .then(
                            if (isSelected) {
                                Modifier.border(
                                    1.dp,
                                    tabAccent.copy(alpha = 0.72f),
                                    RoundedCornerShape(12.dp)
                                )
                            } else Modifier
                        )
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                        .testTag("timeline_tab_${tab.tagKey}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = null,
                        tint = if (isSelected) tabAccent else tokens.secondaryText,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(tab.labelRes),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.5.sp
                        ),
                        color = if (isSelected) tabAccent else tokens.primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Single Active Timeline Content (switches smoothly on tab tap)
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                fadeIn(tween(220)) togetherWith fadeOut(tween(180))
            },
            label = "today_timeline_content"
        ) { tab ->
            when (tab) {
                ConditionTimelineTab.PRECIPITATION -> PrecipitationTimelineView(
                    hours = timelineHours,
                    preferences = preferences,
                    accentColor = precipAccent,
                    listState = rowState
                )
                ConditionTimelineTab.WIND -> WindTimelineView(
                    hours = timelineHours,
                    preferences = preferences,
                    accentColor = windAccent,
                    listState = rowState
                )
                ConditionTimelineTab.HUMIDITY -> HumidityTimelineView(
                    hours = timelineHours,
                    preferences = preferences,
                    accentColor = humidityAccent,
                    listState = rowState
                )
            }
        }
    }
}

@Composable
private fun PrecipitationTimelineView(
    hours: List<HourlyPoint>,
    preferences: WidgetPreferences,
    accentColor: Color,
    listState: androidx.compose.foundation.lazy.LazyListState
) {
    val tokens = LocalLiquidTokens.current
    val totalMm = remember(hours) { hours.sumOf { it.precipMm } }
    val maxMm = remember(hours) { hours.maxOfOrNull { it.precipMm }?.coerceAtLeast(1.0) ?: 1.0 }
    val peakProb = remember(hours) { hours.maxOfOrNull { it.precipProbability } ?: 0 }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(tokens.pillBackground)
                .border(0.7.dp, tokens.pillBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Today's Total Rainfall",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.secondaryText
                )
                Text(
                    text = String.format(Locale.US, "%.1f mm", totalMm),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = accentColor
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Peak Chance",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.secondaryText
                )
                Text(
                    text = "$peakProb%",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = tokens.primaryText
                )
            }
        }

        LazyRow(
            state = listState,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp),
            modifier = Modifier.testTag("timeline_list_precipitation")
        ) {
            itemsIndexed(hours) { _, point ->
                val isNow = point.hourLabel == "Now"
                val label = if (isNow) "Now" else WeatherFormatters.formatHourLabelFromIso(point.timeIso, preferences.use24HourClock)
                val targetFraction = if (point.precipMm > 0.0) {
                    (point.precipMm / maxMm).toFloat().coerceIn(0.14f, 1f)
                } else {
                    (point.precipProbability / 100f * 0.25f).coerceIn(0.06f, 0.25f)
                }
                val barFractionState = animateFloatAsState(
                    targetValue = targetFraction,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
                    label = "precip_bar_anim"
                )

                Column(
                    modifier = Modifier
                        .width(66.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isNow) accentColor.copy(alpha = 0.20f) else tokens.pillBackground
                        )
                        .border(
                            width = if (isNow) 1.1.dp else 0.7.dp,
                            color = if (isNow) accentColor else tokens.pillBorder,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = String.format(Locale.US, "%.1f", point.precipMm),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (point.precipMm > 0.0) accentColor else tokens.primaryText,
                        maxLines = 1
                    )
                    Text(
                        text = "mm",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = tokens.mutedText
                    )

                    // Vertical bar track
                    Box(
                        modifier = Modifier
                            .width(14.dp)
                            .height(58.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(
                                if (tokens.isDark) Color.White.copy(alpha = 0.08f)
                                else Color(0xFF13202C).copy(alpha = 0.08f)
                            ),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight()
                                .graphicsLayer {
                                    scaleY = barFractionState.value
                                    transformOrigin = TransformOrigin(0.5f, 1f)
                                }
                                .clip(RoundedCornerShape(7.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(accentColor, SkyRainBlue.copy(alpha = 0.72f))
                                    )
                                )
                        )
                    }

                    Text(
                        text = "${point.precipProbability}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = accentColor,
                        maxLines = 1
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isNow) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isNow) tokens.primaryText else tokens.secondaryText,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun WindTimelineView(
    hours: List<HourlyPoint>,
    preferences: WidgetPreferences,
    accentColor: Color,
    listState: androidx.compose.foundation.lazy.LazyListState
) {
    val tokens = LocalLiquidTokens.current
    val peakWindMph = remember(hours) { hours.maxOfOrNull { it.windMph } ?: 0.0 }
    val maxScaleMph = remember(peakWindMph) { peakWindMph.coerceAtLeast(15.0) }
    val prevailingDir = remember(hours) {
        val nowPoint = hours.firstOrNull { it.hourLabel == "Now" } ?: hours.first()
        WeatherFormatters.windCardinal(nowPoint.windDirectionDeg)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(tokens.pillBackground)
                .border(0.7.dp, tokens.pillBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Today's Peak Wind",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.secondaryText
                )
                Text(
                    text = WeatherFormatters.formatWind(peakWindMph, preferences.unitMode),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = accentColor
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Direction",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.secondaryText
                )
                Text(
                    text = prevailingDir,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = tokens.primaryText
                )
            }
        }

        LazyRow(
            state = listState,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp),
            modifier = Modifier.testTag("timeline_list_wind")
        ) {
            itemsIndexed(hours) { _, point ->
                val isNow = point.hourLabel == "Now"
                val label = if (isNow) "Now" else WeatherFormatters.formatHourLabelFromIso(point.timeIso, preferences.use24HourClock)
                val targetFraction = (point.windMph / maxScaleMph).toFloat().coerceIn(0.10f, 1f)
                val barFractionState = animateFloatAsState(
                    targetValue = targetFraction,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
                    label = "wind_bar_anim"
                )
                val cardinal = WeatherFormatters.windCardinal(point.windDirectionDeg)
                val speedText = WeatherFormatters.formatWind(point.windMph, preferences.unitMode)
                val gustColor = when {
                    point.windMph >= 24.0 -> StatusModerateAmber
                    else -> accentColor
                }

                Column(
                    modifier = Modifier
                        .width(70.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isNow) accentColor.copy(alpha = 0.20f) else tokens.pillBackground
                        )
                        .border(
                            width = if (isNow) 1.1.dp else 0.7.dp,
                            color = if (isNow) accentColor else tokens.pillBorder,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = speedText,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = tokens.primaryText,
                        maxLines = 1
                    )

                    // Wind direction compass arrow badge
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(gustColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Navigation,
                            contentDescription = "Wind direction $cardinal",
                            tint = gustColor,
                            modifier = Modifier
                                .size(14.dp)
                                .rotate((point.windDirectionDeg + 180f) % 360f)
                        )
                    }

                    // Wind intensity vertical bar
                    Box(
                        modifier = Modifier
                            .width(12.dp)
                            .height(44.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (tokens.isDark) Color.White.copy(alpha = 0.08f)
                                else Color(0xFF13202C).copy(alpha = 0.08f)
                            ),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight()
                                .graphicsLayer {
                                    scaleY = barFractionState.value
                                    transformOrigin = TransformOrigin(0.5f, 1f)
                                }
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(gustColor, SolarAmber.copy(alpha = 0.65f))
                                    )
                                )
                        )
                    }

                    Text(
                        text = cardinal,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = gustColor,
                        maxLines = 1
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isNow) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isNow) tokens.primaryText else tokens.secondaryText,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun HumidityTimelineView(
    hours: List<HourlyPoint>,
    preferences: WidgetPreferences,
    accentColor: Color,
    listState: androidx.compose.foundation.lazy.LazyListState
) {
    val tokens = LocalLiquidTokens.current
    val avgHumidity = remember(hours) {
        hours.map { it.humidityPercent }.average().roundToInt()
    }
    val minHumidity = remember(hours) { hours.minOfOrNull { it.humidityPercent } ?: 0 }
    val maxHumidity = remember(hours) { hours.maxOfOrNull { it.humidityPercent } ?: 100 }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(tokens.pillBackground)
                .border(0.7.dp, tokens.pillBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Today's Average",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.secondaryText
                )
                Text(
                    text = "$avgHumidity%",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = accentColor
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Daily Range",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.secondaryText
                )
                Text(
                    text = "$minHumidity% – $maxHumidity%",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = tokens.primaryText
                )
            }
        }

        LazyRow(
            state = listState,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp),
            modifier = Modifier.testTag("timeline_list_humidity")
        ) {
            itemsIndexed(hours) { _, point ->
                val isNow = point.hourLabel == "Now"
                val label = if (isNow) "Now" else WeatherFormatters.formatHourLabelFromIso(point.timeIso, preferences.use24HourClock)
                val targetFraction = (point.humidityPercent / 100f).coerceIn(0.08f, 1f)
                val barFractionState = animateFloatAsState(
                    targetValue = targetFraction,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
                    label = "humidity_bar_anim"
                )
                val comfortLabel = when {
                    point.humidityPercent < 35 -> "Dry"
                    point.humidityPercent <= 65 -> "Ideal"
                    else -> "Humid"
                }
                val barTopColor = when {
                    point.humidityPercent in 35..65 -> StatusOkGreen
                    point.humidityPercent > 80 -> StatusModerateAmber
                    else -> accentColor
                }

                Column(
                    modifier = Modifier
                        .width(66.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isNow) accentColor.copy(alpha = 0.20f) else tokens.pillBackground
                        )
                        .border(
                            width = if (isNow) 1.1.dp else 0.7.dp,
                            color = if (isNow) accentColor else tokens.pillBorder,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${point.humidityPercent}%",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = tokens.primaryText,
                        maxLines = 1
                    )

                    Box(
                        modifier = Modifier
                            .width(14.dp)
                            .height(58.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(
                                if (tokens.isDark) Color.White.copy(alpha = 0.08f)
                                else Color(0xFF13202C).copy(alpha = 0.08f)
                            ),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight()
                                .graphicsLayer {
                                    scaleY = barFractionState.value
                                    transformOrigin = TransformOrigin(0.5f, 1f)
                                }
                                .clip(RoundedCornerShape(7.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(barTopColor, accentColor.copy(alpha = 0.65f))
                                    )
                                )
                        )
                    }

                    Text(
                        text = comfortLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        ),
                        color = barTopColor,
                        maxLines = 1
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isNow) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isNow) tokens.primaryText else tokens.secondaryText,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
