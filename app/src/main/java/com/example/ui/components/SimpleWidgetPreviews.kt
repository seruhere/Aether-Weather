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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.model.WeatherFormatters
import com.example.model.WeatherSnapshot
import com.example.model.WidgetPreferences
import com.example.ui.theme.LocalLiquidTokens
import com.example.ui.theme.OutfitFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Live Compose preview of the Horizontal Simple Widget:
 * Date & Day on the left (opens Calendar), Current Weather on the right (opens Weather),
 * plus a dedicated Refresh icon button.
 */
@Composable
fun HorizontalWidgetPreviewCard(
    snapshot: WeatherSnapshot,
    preferences: WidgetPreferences,
    onDateClick: () -> Unit,
    onWeatherClick: () -> Unit,
    onRefreshClick: () -> Unit,
    isRefreshing: Boolean = false,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidTokens.current
    val now = remember { Date() }
    val dayName = remember(now) { SimpleDateFormat("EEEE", Locale.getDefault()).format(now) }
    val dateLabel = remember(now) { SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).format(now) }
    val cdCalendar = stringResource(R.string.cd_open_calendar)
    val cdForecast = stringResource(R.string.cd_open_forecast)
    val cdRefresh = stringResource(R.string.cd_refresh_weather)

    val spinAngleState: State<Float>? = if (isRefreshing) {
        val spin = rememberInfiniteTransition(label = "h_widget_spin")
        spin.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(850, easing = LinearEasing), RepeatMode.Restart),
            label = "h_refresh_angle"
        )
    } else null

    Box(
        modifier = modifier
            .fillMaxWidth()
            .liquidFrostedGlass(
                cornerRadius = 24.dp,
                opacity = preferences.glassOpacity,
                tint = preferences.glassTint,
                condition = snapshot.conditionType,
                dynamicWeatherAppearance = preferences.dynamicWeatherAppearance,
                isWindy = snapshot.isWindy,
                elevated = false,
                animatedSheen = true
            )
            .testTag("horizontal_widget_preview")
    ) {
        DynamicWeatherParticlesOverlay(
            condition = snapshot.conditionType,
            windMph = snapshot.windMph,
            enabled = preferences.dynamicWeatherAppearance,
            modifier = Modifier.matchParentSize()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Left: Day & Date -> Calendar
            Column(
                modifier = Modifier
                    .weight(1f)
                    .liquidClickable(cornerRadius = 14.dp, onClick = onDateClick)
                    .heightIn(min = 52.dp)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .semantics { contentDescription = cdCalendar },
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = tokens.accentHighlight,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = dayName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = tokens.primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = snapshot.cityName,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = tokens.accentHighlight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Right: Current Weather -> Weather Screen
            Row(
                modifier = Modifier
                    .liquidClickable(cornerRadius = 16.dp, onClick = onWeatherClick)
                    .background(tokens.pillBackground, RoundedCornerShape(16.dp))
                    .border(0.9.dp, tokens.pillBorder, RoundedCornerShape(16.dp))
                    .heightIn(min = 54.dp)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .semantics { contentDescription = cdForecast },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VolumetricWeatherArtwork(
                    condition = snapshot.conditionType,
                    liveMotion = true,
                    modifier = Modifier.size(34.dp)
                )
                Column {
                    Text(
                        text = WeatherFormatters.formatPrimaryTemp(snapshot.currentTempF, preferences.unitMode),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = tokens.primaryText,
                        maxLines = 1
                    )
                    Text(
                        text = snapshot.conditionLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Refresh Button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .liquidClickable(cornerRadius = 14.dp, onClick = onRefreshClick)
                    .background(tokens.pillBackground, RoundedCornerShape(14.dp))
                    .border(0.9.dp, tokens.pillBorder, RoundedCornerShape(14.dp))
                    .testTag("horizontal_widget_refresh")
                    .semantics { contentDescription = cdRefresh },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = cdRefresh,
                    tint = if (isRefreshing) tokens.accentHighlight else tokens.primaryText,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer { rotationZ = spinAngleState?.value ?: 0f }
                )
            }
        }
    }
}

/**
 * Live Compose preview of the Small 2x2 Weather Widget.
 */
@Composable
fun CompactSquareWidgetPreviewCard(
    snapshot: WeatherSnapshot,
    preferences: WidgetPreferences,
    onWeatherClick: () -> Unit,
    onRefreshClick: () -> Unit,
    isRefreshing: Boolean = false,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidTokens.current
    val cdForecast = stringResource(R.string.cd_open_forecast)
    val cdRefresh = stringResource(R.string.cd_refresh_weather)

    val spinAngleState: State<Float>? = if (isRefreshing) {
        val spin = rememberInfiniteTransition(label = "sq_widget_spin")
        spin.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(850, easing = LinearEasing), RepeatMode.Restart),
            label = "sq_refresh_angle"
        )
    } else null

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(196.dp)
                .height(196.dp)
                .liquidFrostedGlass(
                    cornerRadius = 26.dp,
                    opacity = preferences.glassOpacity,
                    tint = preferences.glassTint,
                    condition = snapshot.conditionType,
                    dynamicWeatherAppearance = preferences.dynamicWeatherAppearance,
                    isWindy = snapshot.isWindy,
                    elevated = true,
                    animatedSheen = true
                )
                .testTag("compact_2x2_widget_preview")
        ) {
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
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = snapshot.cityName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = tokens.primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .liquidClickable(cornerRadius = 14.dp, onClick = onRefreshClick)
                            .semantics { contentDescription = cdRefresh },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(tokens.pillBackground, RoundedCornerShape(11.dp))
                                .border(0.8.dp, tokens.pillBorder, RoundedCornerShape(11.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = if (isRefreshing) tokens.accentHighlight else tokens.primaryText,
                                modifier = Modifier
                                    .size(17.dp)
                                    .graphicsLayer { rotationZ = spinAngleState?.value ?: 0f }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidClickable(cornerRadius = 14.dp, onClick = onWeatherClick)
                        .semantics { contentDescription = cdForecast },
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = WeatherFormatters.formatCompactTemp(snapshot.currentTempF, preferences.unitMode),
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 40.sp
                            ),
                            color = tokens.primaryText
                        )
                        VolumetricWeatherArtwork(
                            condition = snapshot.conditionType,
                            liveMotion = true,
                            modifier = Modifier.size(54.dp)
                        )
                    }
                    Text(
                        text = snapshot.conditionLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = tokens.secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val hi = WeatherFormatters.formatCompactTemp(snapshot.highF, preferences.unitMode)
                    val lo = WeatherFormatters.formatCompactTemp(snapshot.lowF, preferences.unitMode)
                    val fl = WeatherFormatters.formatCompactTemp(snapshot.feelsLikeF, preferences.unitMode)
                    Text(
                        text = "↑$hi ↓$lo • Feels $fl",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = tokens.accentHighlight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
