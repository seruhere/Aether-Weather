package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppThemeMode
import com.example.ui.WeatherUiState
import com.example.ui.components.AtmosphericVitalsSection
import com.example.ui.components.FrostedWeatherWidgetCard
import com.example.ui.components.HourlyForecastAndPrecipCard
import com.example.ui.components.StaggeredGlassEntrance
import com.example.ui.components.SunAndMetricsCard
import com.example.ui.components.TenDayOutlookCard
import com.example.ui.components.TodayConditionsTimelineCard
import com.example.ui.components.frostedGlassSurface
import com.example.ui.components.liquidClickable
import com.example.ui.theme.LocalLiquidTokens
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TwilightDeep
import kotlinx.coroutines.launch

@Composable
fun WeatherDashboardScreen(
    uiState: WeatherUiState,
    onClockClick: () -> Unit,
    onDateClick: () -> Unit,
    onLocationClick: () -> Unit,
    onModelBadgeClick: () -> Unit,
    onCycleThemeClick: () -> Unit,
    onRequestGpsClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val tokens = LocalLiquidTokens.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Bar: Active Weather Model Badge + Theme + GPS + Refresh + Settings
            item(key = "top_bar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .liquidClickable(cornerRadius = 20.dp, onClick = onModelBadgeClick)
                            .background(tokens.pillBackground)
                            .border(0.9.dp, tokens.pillBorder, RoundedCornerShape(20.dp))
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("active_model_badge"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = tokens.accentHighlight,
                            modifier = Modifier.size(15.dp)
                        )
                        Column {
                            Text(
                                text = uiState.preferences.weatherModel.shortBadge,
                                style = MaterialTheme.typography.labelLarge,
                                color = tokens.primaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = uiState.preferences.weatherModel.resolution,
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Animated Dark / Light / Auto Theme Toggle Button
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .liquidClickable(cornerRadius = 24.dp, onClick = onCycleThemeClick)
                                .background(tokens.pillBackground)
                                .border(0.9.dp, tokens.pillBorder, CircleShape)
                                .testTag("theme_toggle_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedContent(
                                targetState = uiState.preferences.themeMode,
                                transitionSpec = {
                                    (fadeIn() + scaleIn(initialScale = 0.72f)) togetherWith
                                        (fadeOut() + scaleOut(targetScale = 0.72f))
                                },
                                label = "theme_icon_transition"
                            ) { mode ->
                                val icon = when (mode) {
                                    AppThemeMode.DARK -> Icons.Rounded.DarkMode
                                    AppThemeMode.LIGHT -> Icons.Rounded.LightMode
                                    AppThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                                }
                                Icon(
                                    imageVector = icon,
                                    contentDescription = "Switch theme (${mode.label})",
                                    tint = tokens.accentHighlight,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // GPS Locate Button
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .liquidClickable(cornerRadius = 24.dp, onClick = onRequestGpsClick)
                                .background(tokens.pillBackground)
                                .border(0.9.dp, tokens.pillBorder, CircleShape)
                                .testTag("gps_locate_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (uiState.isLocatingGps) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = tokens.accentHighlight,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = stringResource(R.string.cities_use_gps),
                                    tint = tokens.primaryText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Refresh Button
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .liquidClickable(cornerRadius = 24.dp, onClick = onRefreshClick)
                                .background(tokens.pillBackground)
                                .border(0.9.dp, tokens.pillBorder, CircleShape)
                                .testTag("refresh_weather_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (uiState.isRefreshing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = tokens.accentHighlight,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(R.string.cd_refresh_weather),
                                    tint = tokens.primaryText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Settings Gear Button
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .liquidClickable(cornerRadius = 24.dp, onClick = onOpenSettingsClick)
                                .background(tokens.pillBackground)
                                .border(0.9.dp, tokens.pillBorder, CircleShape)
                                .testTag("settings_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.cd_open_settings),
                                tint = tokens.primaryText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Offline Cache Notice
            if (uiState.isOfflineFallback) {
                item(key = "offline_notice") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(tokens.pillBackground)
                            .border(0.9.dp, SolarAmber.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudOff,
                            contentDescription = null,
                            tint = tokens.accentHighlight,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.msg_offline_cache),
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.primaryText
                        )
                    }
                }
            }

            when {
                uiState.isLoading && uiState.snapshot == null -> {
                    item(key = "loading_skeleton") {
                        FrostedLoadingState(uiState = uiState)
                    }
                }

                uiState.errorMessage != null && uiState.snapshot == null -> {
                    item(key = "error_state") {
                        FrostedErrorState(
                            message = uiState.errorMessage,
                            onRetry = onRefreshClick
                        )
                    }
                }

                uiState.snapshot == null -> {
                    item(key = "empty_location_state") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .frostedGlassSurface(
                                    cornerRadius = 26.dp,
                                    opacity = uiState.preferences.glassOpacity,
                                    tint = uiState.preferences.glassTint
                                )
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = null,
                                tint = tokens.accentHighlight,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "Choose Your Location",
                                style = MaterialTheme.typography.titleLarge,
                                color = tokens.primaryText
                            )
                            Text(
                                text = "Allow location access or enter your city, village, or PIN code manually to see live weather.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.secondaryText
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = onLocationClick,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SolarAmber,
                                        contentColor = TwilightDeep
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("empty_add_city_button")
                                ) {
                                    Text(
                                        text = "Add City Manually",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                                Button(
                                    onClick = onRequestGpsClick,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("empty_allow_gps_button")
                                ) {
                                    Text(
                                        text = "Use GPS",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                }

                uiState.snapshot != null -> {
                    val snapshot = uiState.snapshot

                    item(key = "hero_widget_card") {
                        StaggeredGlassEntrance(index = 0) {
                            FrostedWeatherWidgetCard(
                                snapshot = snapshot,
                                preferences = uiState.preferences,
                                onClockClick = onClockClick,
                                onDateClick = onDateClick,
                                onLocationClick = onLocationClick,
                                onRefreshClick = onRefreshClick,
                                isRefreshing = uiState.isRefreshing,
                                onWeatherClick = {
                                    coroutineScope.launch {
                                        listState.animateScrollToItem(2)
                                    }
                                }
                            )
                        }
                    }

                    item(key = "hourly_chart") {
                        StaggeredGlassEntrance(index = 1) {
                            HourlyForecastAndPrecipCard(
                                hourly = snapshot.hourly,
                                condition = snapshot.conditionType,
                                isWindy = snapshot.isWindy,
                                preferences = uiState.preferences
                            )
                        }
                    }

                    item(key = "atmospheric_vitals") {
                        StaggeredGlassEntrance(index = 2) {
                            AtmosphericVitalsSection(
                                snapshot = snapshot,
                                preferences = uiState.preferences
                            )
                        }
                    }

                    item(key = "sun_metrics") {
                        StaggeredGlassEntrance(index = 3) {
                            SunAndMetricsCard(
                                snapshot = snapshot,
                                preferences = uiState.preferences
                            )
                        }
                    }

                    item(key = "ten_day") {
                        StaggeredGlassEntrance(index = 4) {
                            TenDayOutlookCard(
                                daily = snapshot.daily,
                                condition = snapshot.conditionType,
                                isWindy = snapshot.isWindy,
                                preferences = uiState.preferences
                            )
                        }
                    }

                    item(key = "today_conditions_timeline") {
                        StaggeredGlassEntrance(index = 5) {
                            TodayConditionsTimelineCard(
                                snapshot = snapshot,
                                preferences = uiState.preferences
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FrostedLoadingState(uiState: WeatherUiState) {
    val tokens = LocalLiquidTokens.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .frostedGlassSurface(
                cornerRadius = 26.dp,
                opacity = uiState.preferences.glassOpacity,
                tint = uiState.preferences.glassTint
            )
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        CircularProgressIndicator(
            color = tokens.accentHighlight,
            strokeWidth = 3.dp,
            modifier = Modifier.size(36.dp)
        )
        Text(
            text = "Fetching live ${uiState.preferences.weatherModel.displayName} forecast…",
            style = MaterialTheme.typography.titleSmall,
            color = tokens.primaryText
        )
    }
}

@Composable
private fun FrostedErrorState(
    message: String,
    onRetry: () -> Unit
) {
    val tokens = LocalLiquidTokens.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .frostedGlassSurface(cornerRadius = 24.dp, opacity = 0.24f)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.CloudOff,
            contentDescription = null,
            tint = tokens.accentHighlight,
            modifier = Modifier.size(36.dp)
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = tokens.primaryText
        )
        Spacer(modifier = Modifier.height(4.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = SolarAmber,
                contentColor = TwilightDeep
            ),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("retry_forecast_button")
        ) {
            Text(
                text = stringResource(R.string.action_retry),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}
