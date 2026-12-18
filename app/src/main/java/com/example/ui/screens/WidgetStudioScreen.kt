package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.model.GlassTintPreset
import com.example.model.UnitDisplayMode
import com.example.model.WeatherModelOption
import com.example.model.WidgetRefreshInterval
import com.example.notifications.WeatherNotificationHelper
import com.example.ui.WeatherUiState
import com.example.ui.components.CompactSquareWidgetPreviewCard
import com.example.ui.components.FrostedWeatherWidgetCard
import com.example.ui.components.HorizontalWidgetPreviewCard
import com.example.ui.components.StaggeredGlassEntrance
import com.example.ui.components.frostedGlassSurface
import com.example.ui.components.liquidClickable
import com.example.ui.theme.LocalLiquidTokens
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TwilightDeep
import kotlin.math.roundToInt

private enum class WidgetPreviewStyle(val label: String, val tag: String) {
    FULL("Full Dashboard", "full"),
    HORIZONTAL("Horizontal Bar", "horizontal"),
    COMPACT_2X2("Small 2×2", "compact_2x2")
}

private data class WeatherPreviewScenario(
    val label: String,
    val wmoCode: Int?,
    val isDay: Boolean = true,
    val precipProb: Int = 0,
    val windMph: Double? = null
)

private val PREVIEW_SCENARIOS = listOf(
    WeatherPreviewScenario("Live", null),
    WeatherPreviewScenario("Windy", 2, true, 15, windMph = 24.0),
    WeatherPreviewScenario("Rain", 63, true, 85, windMph = 14.0),
    WeatherPreviewScenario("Snow", 73, true, 70, windMph = 10.0),
    WeatherPreviewScenario("Storm", 95, false, 90, windMph = 22.0),
    WeatherPreviewScenario("Sunny", 0, true, 0, windMph = 6.0),
    WeatherPreviewScenario("Night", 0, false, 0, windMph = 5.0)
)

private val DAILY_NOTIFY_PRESET_TIMES = listOf(
    6 to 0,
    7 to 0,
    8 to 0,
    9 to 0,
    18 to 0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetStudioScreen(
    uiState: WeatherUiState,
    hasNotificationPermission: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onToggleExtremeAlerts: (Boolean) -> Unit,
    onToggleDailyNotification: (Boolean) -> Unit,
    onSelectDailyNotificationTime: (Int, Int) -> Unit,
    onClockClick: () -> Unit,
    onDateClick: () -> Unit,
    onWeatherClick: () -> Unit,
    onLocationClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onPinWidgetClick: () -> Unit,
    onPinHorizontalWidgetClick: () -> Unit,
    onPinCompactWidgetClick: () -> Unit,
    onSelectModel: (WeatherModelOption) -> Unit,
    onSelectUnitMode: (UnitDisplayMode) -> Unit,
    onToggle24HourClock: (Boolean) -> Unit,
    onGlassOpacityChange: (Float) -> Unit,
    onGlassTintSelect: (GlassTintPreset) -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onToggleDynamicWeather: (Boolean) -> Unit,
    onSelectRefreshInterval: (WidgetRefreshInterval) -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = uiState.preferences
    val tokens = LocalLiquidTokens.current
    var previewScenario by remember { mutableStateOf(PREVIEW_SCENARIOS.first()) }
    var selectedWidgetStyle by remember { mutableStateOf(WidgetPreviewStyle.FULL) }
    var showTimePickerDialog by remember { mutableStateOf(false) }

    val previewSnapshot = remember(uiState.snapshot, previewScenario) {
        val base = uiState.snapshot ?: return@remember null
        val overrideCode = previewScenario.wmoCode ?: return@remember base
        base.copy(
            weatherCode = overrideCode,
            isDay = previewScenario.isDay,
            precipProbability = previewScenario.precipProb,
            windMph = previewScenario.windMph ?: base.windMph
        )
    }
    val activeCondition = previewSnapshot?.conditionType
    val activeIsWindy = previewSnapshot?.isWindy ?: false

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "studio_header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.studio_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = tokens.primaryText
                    )
                    Text(
                        text = stringResource(R.string.studio_pin_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.secondaryText
                    )
                }
            }

            // Widget Layout Style Selector (Full Dashboard / Horizontal Date & Weather / Small 2x2)
            item(key = "widget_style_selector") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(tokens.pillBackground)
                        .border(0.8.dp, tokens.pillBorder, RoundedCornerShape(16.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    WidgetPreviewStyle.entries.forEach { style ->
                        val selected = selectedWidgetStyle == style
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .liquidClickable(cornerRadius = 12.dp) { selectedWidgetStyle = style }
                                .background(
                                    if (selected) tokens.accentHighlight.copy(alpha = 0.24f)
                                    else androidx.compose.ui.graphics.Color.Transparent
                                )
                                .then(
                                    if (selected) {
                                        Modifier.border(
                                            1.dp,
                                            tokens.accentHighlight.copy(alpha = 0.78f),
                                            RoundedCornerShape(12.dp)
                                        )
                                    } else Modifier
                                )
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 6.dp, vertical = 6.dp)
                                .testTag("widget_style_${style.tag}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = style.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) tokens.accentHighlight else tokens.primaryText,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Live Interactive Home Screen Widget Preview
            if (previewSnapshot != null) {
                item(key = "live_widget_preview") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        AnimatedContent(
                            targetState = selectedWidgetStyle,
                            transitionSpec = {
                                (fadeIn(tween(240)) + slideInHorizontally { it / 8 }) togetherWith
                                    (fadeOut(tween(180)) + slideOutHorizontally { -it / 8 })
                            },
                            label = "widget_style_preview_anim"
                        ) { style ->
                            when (style) {
                                WidgetPreviewStyle.FULL -> FrostedWeatherWidgetCard(
                                    snapshot = previewSnapshot,
                                    preferences = prefs,
                                    onClockClick = onClockClick,
                                    onDateClick = onDateClick,
                                    onWeatherClick = onWeatherClick,
                                    onLocationClick = onLocationClick,
                                    onRefreshClick = onRefreshClick,
                                    isRefreshing = uiState.isRefreshing
                                )

                                WidgetPreviewStyle.HORIZONTAL -> HorizontalWidgetPreviewCard(
                                    snapshot = previewSnapshot,
                                    preferences = prefs,
                                    onDateClick = onDateClick,
                                    onWeatherClick = onWeatherClick,
                                    onRefreshClick = onRefreshClick,
                                    isRefreshing = uiState.isRefreshing
                                )

                                WidgetPreviewStyle.COMPACT_2X2 -> CompactSquareWidgetPreviewCard(
                                    snapshot = previewSnapshot,
                                    preferences = prefs,
                                    onWeatherClick = onWeatherClick,
                                    onRefreshClick = onRefreshClick,
                                    isRefreshing = uiState.isRefreshing
                                )
                            }
                        }

                        // Interactive Dynamic Weather Preview Chips (test live weather adaptation instantly!)
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp)
                        ) {
                            items(PREVIEW_SCENARIOS) { scenario ->
                                val selected = previewScenario == scenario
                                Box(
                                    modifier = Modifier
                                        .liquidClickable(cornerRadius = 12.dp) { previewScenario = scenario }
                                        .background(
                                            if (selected) tokens.accentHighlight.copy(alpha = 0.24f)
                                            else tokens.pillBackground
                                        )
                                        .border(
                                            width = if (selected) 1.1.dp else 0.7.dp,
                                            color = if (selected) tokens.accentHighlight else tokens.pillBorder,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                        .testTag("preview_scenario_${scenario.label.lowercase()}")
                                ) {
                                    Text(
                                        text = scenario.label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) tokens.accentHighlight else tokens.primaryText
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Pin to Home Screen CTA for currently selected widget layout
            item(key = "pin_widget_cta") {
                val (pinLabel, pinAction) = when (selectedWidgetStyle) {
                    WidgetPreviewStyle.FULL -> stringResource(R.string.studio_pin_full) to onPinWidgetClick
                    WidgetPreviewStyle.HORIZONTAL -> stringResource(R.string.studio_pin_horizontal) to onPinHorizontalWidgetClick
                    WidgetPreviewStyle.COMPACT_2X2 -> stringResource(R.string.studio_pin_compact) to onPinCompactWidgetClick
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidClickable(cornerRadius = 18.dp, onClick = pinAction)
                        .background(SolarAmber)
                        .heightIn(min = 54.dp)
                        .padding(horizontal = 18.dp)
                        .testTag("pin_widget_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddToHomeScreen,
                        contentDescription = null,
                        tint = TwilightDeep,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = pinLabel,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TwilightDeep
                    )
                }
            }

            // Auto-Refresh Frequency Section for Home Screen Widgets
            item(key = "refresh_frequency_section") {
                StaggeredGlassEntrance(index = 1) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .frostedGlassSurface(
                                cornerRadius = 24.dp,
                                opacity = prefs.glassOpacity,
                                tint = prefs.glassTint,
                                condition = activeCondition,
                                isWindy = activeIsWindy,
                                dynamicWeatherAppearance = prefs.dynamicWeatherAppearance
                            )
                            .padding(16.dp)
                            .testTag("refresh_frequency_section"),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                text = stringResource(R.string.studio_refresh_section),
                                style = MaterialTheme.typography.titleMedium,
                                color = tokens.primaryText
                            )
                        }
                        Text(
                            text = stringResource(R.string.studio_refresh_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.secondaryText
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            WidgetRefreshInterval.entries.chunked(3).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowItems.forEach { interval ->
                                        val selected = prefs.refreshInterval == interval
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .liquidClickable(cornerRadius = 14.dp) {
                                                    onSelectRefreshInterval(interval)
                                                }
                                                .background(
                                                    if (selected) tokens.accentHighlight.copy(alpha = 0.24f)
                                                    else tokens.pillBackground
                                                )
                                                .border(
                                                    width = if (selected) 1.2.dp else 0.7.dp,
                                                    color = if (selected) tokens.accentHighlight else tokens.pillBorder,
                                                    shape = RoundedCornerShape(14.dp)
                                                )
                                                .heightIn(min = 48.dp)
                                                .padding(horizontal = 6.dp)
                                                .testTag("refresh_interval_${interval.name.lowercase()}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = interval.label,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = if (selected) tokens.accentHighlight else tokens.primaryText,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Extreme Weather Alerts & Scheduled Daily Briefing Notifications
            item(key = "notifications_section") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .frostedGlassSurface(
                            cornerRadius = 24.dp,
                            opacity = prefs.glassOpacity,
                            tint = prefs.glassTint,
                            condition = activeCondition,
                            isWindy = activeIsWindy,
                            dynamicWeatherAppearance = prefs.dynamicWeatherAppearance
                        )
                        .padding(16.dp)
                        .testTag("notifications_section"),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = tokens.accentHighlight,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.studio_notifications_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.primaryText
                        )
                    }

                    if (!hasNotificationPermission) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidClickable(cornerRadius = 16.dp, onClick = onRequestNotificationPermission)
                                .background(SolarAmber.copy(alpha = 0.18f))
                                .border(1.dp, SolarAmber.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("notification_permission_banner"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsOff,
                                contentDescription = null,
                                tint = SolarAmber,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.studio_notification_permission_needed),
                                style = MaterialTheme.typography.labelLarge,
                                color = tokens.primaryText
                            )
                        }
                    }

                    // Extreme Weather Alerts Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(tokens.pillBackground)
                            .border(0.7.dp, tokens.pillBorder, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.studio_extreme_alerts_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = tokens.primaryText
                            )
                            Text(
                                text = stringResource(R.string.studio_extreme_alerts_desc),
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.secondaryText
                            )
                        }
                        Spacer(modifier = Modifier.size(8.dp))
                        Switch(
                            checked = prefs.extremeAlertsEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled && !hasNotificationPermission) {
                                    onRequestNotificationPermission()
                                }
                                onToggleExtremeAlerts(enabled)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = TwilightDeep,
                                checkedTrackColor = tokens.accentHighlight
                            ),
                            modifier = Modifier.testTag("extreme_alerts_switch")
                        )
                    }

                    // Scheduled Daily Briefing Header + Current Schedule Pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.studio_daily_notify_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = tokens.primaryText
                        )
                        val scheduleSummary = if (prefs.dailyNotificationEnabled) {
                            "Daily at ${
                                WeatherNotificationHelper.formatTimeLabel(
                                    prefs.dailyNotificationHour,
                                    prefs.dailyNotificationMinute,
                                    prefs.use24HourClock
                                )
                            }"
                        } else {
                            "Off"
                        }
                        Text(
                            text = scheduleSummary,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (prefs.dailyNotificationEnabled) tokens.accentHighlight else tokens.mutedText
                        )
                    }

                    // Off option ("Don't notify")
                    val isOffSelected = !prefs.dailyNotificationEnabled
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidClickable(cornerRadius = 14.dp) {
                                onToggleDailyNotification(false)
                            }
                            .background(
                                if (isOffSelected) tokens.accentHighlight.copy(alpha = 0.22f)
                                else tokens.pillBackground
                            )
                            .border(
                                width = if (isOffSelected) 1.2.dp else 0.7.dp,
                                color = if (isOffSelected) tokens.accentHighlight else tokens.pillBorder,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsOff,
                                contentDescription = null,
                                tint = if (isOffSelected) tokens.accentHighlight else tokens.secondaryText,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.studio_daily_notify_off),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (isOffSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isOffSelected) tokens.accentHighlight else tokens.primaryText
                            )
                        }
                        if (isOffSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Selected",
                                tint = tokens.accentHighlight,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Daily Time Presets (6 AM, 7 AM, 8 AM, 9 AM, 6 PM) + Custom Time Picker
                    val timeChips: List<Pair<Int, Int>?> = DAILY_NOTIFY_PRESET_TIMES + listOf(null)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        timeChips.chunked(3).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { slot ->
                                    if (slot != null) {
                                        val (h, m) = slot
                                        val selected = prefs.dailyNotificationEnabled &&
                                            prefs.dailyNotificationHour == h &&
                                            prefs.dailyNotificationMinute == m
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .liquidClickable(cornerRadius = 14.dp) {
                                                    if (!hasNotificationPermission) {
                                                        onRequestNotificationPermission()
                                                    }
                                                    onSelectDailyNotificationTime(h, m)
                                                }
                                                .background(
                                                    if (selected) tokens.accentHighlight.copy(alpha = 0.24f)
                                                    else tokens.pillBackground
                                                )
                                                .border(
                                                    width = if (selected) 1.2.dp else 0.7.dp,
                                                    color = if (selected) tokens.accentHighlight else tokens.pillBorder,
                                                    shape = RoundedCornerShape(14.dp)
                                                )
                                                .heightIn(min = 48.dp)
                                                .padding(horizontal = 6.dp)
                                                .testTag("daily_notify_${h}_${m}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = WeatherNotificationHelper.formatTimeLabel(
                                                    hour = h,
                                                    minute = m,
                                                    use24Hour = prefs.use24HourClock
                                                ),
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = if (selected) tokens.accentHighlight else tokens.primaryText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    } else {
                                        val isCustomActive = prefs.dailyNotificationEnabled &&
                                            DAILY_NOTIFY_PRESET_TIMES.none {
                                                it.first == prefs.dailyNotificationHour &&
                                                    it.second == prefs.dailyNotificationMinute
                                            }
                                        Row(
                                            modifier = Modifier
                                                .weight(1f)
                                                .liquidClickable(cornerRadius = 14.dp) {
                                                    if (!hasNotificationPermission) {
                                                        onRequestNotificationPermission()
                                                    }
                                                    showTimePickerDialog = true
                                                }
                                                .background(
                                                    if (isCustomActive) tokens.accentHighlight.copy(alpha = 0.24f)
                                                    else tokens.pillBackground
                                                )
                                                .border(
                                                    width = if (isCustomActive) 1.2.dp else 0.7.dp,
                                                    color = if (isCustomActive) tokens.accentHighlight else tokens.pillBorder,
                                                    shape = RoundedCornerShape(14.dp)
                                                )
                                                .heightIn(min = 48.dp)
                                                .padding(horizontal = 6.dp)
                                                .testTag("daily_notify_custom_button"),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.AccessTime,
                                                contentDescription = null,
                                                tint = if (isCustomActive) tokens.accentHighlight else tokens.secondaryText,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.size(4.dp))
                                            Text(
                                                text = if (isCustomActive) {
                                                    WeatherNotificationHelper.formatTimeLabel(
                                                        prefs.dailyNotificationHour,
                                                        prefs.dailyNotificationMinute,
                                                        prefs.use24HourClock
                                                    )
                                                } else {
                                                    stringResource(R.string.studio_daily_notify_custom)
                                                },
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = if (isCustomActive) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = if (isCustomActive) tokens.accentHighlight else tokens.primaryText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Theme (Dark / Light / Auto) & Dynamic Weather Reporting Section
            item(key = "theme_and_dynamic_section") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .frostedGlassSurface(
                            cornerRadius = 24.dp,
                            opacity = prefs.glassOpacity,
                            tint = prefs.glassTint,
                            condition = activeCondition,
                            isWindy = activeIsWindy,
                            dynamicWeatherAppearance = prefs.dynamicWeatherAppearance
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = tokens.accentHighlight,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Theme & Dynamic Reporting",
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.primaryText
                        )
                    }

                    // Dynamic Weather Reporting Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(tokens.pillBackground)
                            .border(0.7.dp, tokens.pillBorder, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Dynamic Weather Appearance",
                                style = MaterialTheme.typography.titleSmall,
                                color = tokens.primaryText
                            )
                            Text(
                                text = "Automatically adapt liquid glass colors, particles & live report to current weather",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.secondaryText
                            )
                        }
                        Spacer(modifier = Modifier.size(8.dp))
                        Switch(
                            checked = prefs.dynamicWeatherAppearance,
                            onCheckedChange = onToggleDynamicWeather,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = TwilightDeep,
                                checkedTrackColor = SolarAmber
                            ),
                            modifier = Modifier.testTag("dynamic_weather_switch")
                        )
                    }

                    // Dark / Light / Auto Theme Selector
                    Text(
                        text = "App & Widget Theme",
                        style = MaterialTheme.typography.titleSmall,
                        color = tokens.primaryText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppThemeMode.entries.forEach { mode ->
                            val selected = prefs.themeMode == mode
                            val icon = when (mode) {
                                AppThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                                AppThemeMode.LIGHT -> Icons.Rounded.LightMode
                                AppThemeMode.DARK -> Icons.Rounded.DarkMode
                            }
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .liquidClickable(cornerRadius = 14.dp) { onSelectThemeMode(mode) }
                                    .background(
                                        if (selected) tokens.accentHighlight.copy(alpha = 0.24f)
                                        else tokens.pillBackground
                                    )
                                    .border(
                                        width = if (selected) 1.2.dp else 0.7.dp,
                                        color = if (selected) tokens.accentHighlight else tokens.pillBorder,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .heightIn(min = 48.dp)
                                    .padding(horizontal = 8.dp)
                                    .testTag("theme_mode_${mode.name.lowercase()}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) tokens.accentHighlight else tokens.secondaryText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(5.dp))
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) tokens.accentHighlight else tokens.primaryText
                                )
                            }
                        }
                    }
                }
            }

            // Liquid Frosted Glass Appearance Controls
            item(key = "glass_appearance_section") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .frostedGlassSurface(
                            cornerRadius = 24.dp,
                            opacity = prefs.glassOpacity,
                            tint = prefs.glassTint,
                            condition = activeCondition,
                            isWindy = activeIsWindy,
                            dynamicWeatherAppearance = prefs.dynamicWeatherAppearance
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = tokens.accentHighlight,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.studio_appearance_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.primaryText
                        )
                    }

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.studio_glass_opacity),
                                style = MaterialTheme.typography.titleSmall,
                                color = tokens.primaryText
                            )
                            Text(
                                text = "${(prefs.glassOpacity * 100f).roundToInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = tokens.accentHighlight
                            )
                        }
                        Slider(
                            value = prefs.glassOpacity,
                            onValueChange = onGlassOpacityChange,
                            valueRange = 0.12f..0.46f,
                            colors = SliderDefaults.colors(
                                thumbColor = tokens.accentHighlight,
                                activeTrackColor = SolarAmber,
                                inactiveTrackColor = tokens.pillBorder
                            ),
                            modifier = Modifier.testTag("glass_opacity_slider")
                        )
                    }

                    Text(
                        text = stringResource(R.string.studio_glass_tint),
                        style = MaterialTheme.typography.titleSmall,
                        color = tokens.primaryText
                    )
                    // 2x2 grid of 4 Glass Tint Presets including Liquid Glass
                    val presets = GlassTintPreset.entries
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        presets.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { preset ->
                                    val selected = prefs.glassTint == preset
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .liquidClickable(cornerRadius = 14.dp) { onGlassTintSelect(preset) }
                                            .background(
                                                if (selected) tokens.accentHighlight.copy(alpha = 0.24f)
                                                else tokens.pillBackground
                                            )
                                            .border(
                                                width = if (selected) 1.2.dp else 0.7.dp,
                                                color = if (selected) tokens.accentHighlight else tokens.pillBorder,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .heightIn(min = 48.dp)
                                            .padding(horizontal = 10.dp)
                                            .testTag("glass_tint_${preset.name.lowercase()}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = preset.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) tokens.accentHighlight else tokens.primaryText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Weather Forecast Model Switcher
            item(key = "weather_model_section") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .frostedGlassSurface(
                            cornerRadius = 24.dp,
                            opacity = prefs.glassOpacity,
                            tint = prefs.glassTint,
                            condition = activeCondition,
                            isWindy = activeIsWindy,
                            dynamicWeatherAppearance = prefs.dynamicWeatherAppearance
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = tokens.accentHighlight,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.studio_model_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.primaryText
                        )
                    }

                    WeatherModelOption.entries.forEach { option ->
                        val selected = prefs.weatherModel == option
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidClickable(cornerRadius = 16.dp) { onSelectModel(option) }
                                .background(
                                    if (selected) tokens.accentHighlight.copy(alpha = 0.22f)
                                    else tokens.pillBackground
                                )
                                .border(
                                    width = if (selected) 1.2.dp else 0.7.dp,
                                    color = if (selected) tokens.accentHighlight else tokens.pillBorder,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .padding(12.dp)
                                .testTag("model_option_${option.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = option.displayName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = tokens.primaryText
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(tokens.accentHighlight.copy(alpha = 0.16f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = option.resolution,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = tokens.accentHighlight
                                        )
                                    }
                                }
                                Text(
                                    text = "${option.provider} • ${option.description}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.secondaryText
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = tokens.accentHighlight,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Units & Clock Format
            item(key = "units_clock_section") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .frostedGlassSurface(
                            cornerRadius = 24.dp,
                            opacity = prefs.glassOpacity,
                            tint = prefs.glassTint,
                            condition = activeCondition,
                            isWindy = activeIsWindy,
                            dynamicWeatherAppearance = prefs.dynamicWeatherAppearance
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.studio_units_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = tokens.primaryText
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(tokens.pillBackground)
                            .border(0.7.dp, tokens.pillBorder, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.studio_clock_24h),
                                style = MaterialTheme.typography.titleSmall,
                                color = tokens.primaryText
                            )
                            Text(
                                text = stringResource(R.string.studio_clock_24h_desc),
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.mutedText
                            )
                        }
                        Switch(
                            checked = prefs.use24HourClock,
                            onCheckedChange = onToggle24HourClock,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = TwilightDeep,
                                checkedTrackColor = SolarAmber
                            ),
                            modifier = Modifier.testTag("clock_24h_switch")
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        UnitDisplayMode.entries.forEach { mode ->
                            val selected = prefs.unitMode == mode
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidClickable(cornerRadius = 14.dp) { onSelectUnitMode(mode) }
                                    .background(
                                        if (selected) tokens.accentHighlight.copy(alpha = 0.22f)
                                        else tokens.pillBackground
                                    )
                                    .border(
                                        width = if (selected) 1.2.dp else 0.7.dp,
                                        color = if (selected) tokens.accentHighlight else tokens.pillBorder,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .heightIn(min = 50.dp)
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .testTag("unit_mode_${mode.name.lowercase()}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = tokens.primaryText
                                    )
                                    Text(
                                        text = mode.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.secondaryText
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = tokens.accentHighlight,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTimePickerDialog) {
        val pickerState = rememberTimePickerState(
            initialHour = prefs.dailyNotificationHour,
            initialMinute = prefs.dailyNotificationMinute,
            is24Hour = prefs.use24HourClock
        )
        AlertDialog(
            onDismissRequest = { showTimePickerDialog = false },
            title = { Text(stringResource(R.string.studio_daily_notify_title)) },
            text = { TimePicker(state = pickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSelectDailyNotificationTime(pickerState.hour, pickerState.minute)
                        showTimePickerDialog = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Save Time")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showTimePickerDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
