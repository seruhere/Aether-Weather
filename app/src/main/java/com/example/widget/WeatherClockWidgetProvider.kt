package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import com.example.R
import com.example.data.WeatherRepository
import com.example.model.AppThemeMode
import com.example.model.WeatherFormatters
import com.example.model.WeatherSnapshot
import com.example.model.WidgetPreferences
import com.example.notifications.WeatherNotificationHelper
import com.example.util.DeviceIntentLauncher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class WeatherClockWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val appContext = context.applicationContext
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val updated = withTimeoutOrNull(8_500L) {
                    updateWidgets(appContext, appWidgetManager, appWidgetIds, forceNetwork = true)
                    true
                }
                if (updated == null) {
                    updateWidgets(appContext, appWidgetManager, appWidgetIds, forceNetwork = false)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        val appContext = context.applicationContext
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                updateWidgets(appContext, appWidgetManager, intArrayOf(appWidgetId), forceNetwork = false)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_WIDGET_REFRESH) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val ids = manager.getAppWidgetIds(ComponentName(appContext, WeatherClockWidgetProvider::class.java))
            val hIds = manager.getAppWidgetIds(ComponentName(appContext, HorizontalWeatherWidgetProvider::class.java))
            val sqIds = manager.getAppWidgetIds(ComponentName(appContext, CompactSquareWidgetProvider::class.java))
            if (ids.isNotEmpty() || hIds.isNotEmpty() || sqIds.isNotEmpty()) {
                if (ids.isNotEmpty()) {
                    val loadingViews = RemoteViews(appContext.packageName, R.layout.widget_weather_clock).apply {
                        setTextViewText(R.id.widget_updated_label, appContext.getString(R.string.widget_refreshing_label))
                    }
                    manager.partiallyUpdateAppWidget(ids, loadingViews)
                }
                val pendingResult = goAsync()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    try {
                        val completed = withTimeoutOrNull(8_500L) {
                            updateAllWidgetProviders(appContext, forceNetwork = true)
                            true
                        }
                        if (completed == null) {
                            updateAllWidgetProviders(appContext, forceNetwork = false)
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }

    companion object {
        const val ACTION_WIDGET_REFRESH = "com.serma.aetherweather.ACTION_WIDGET_REFRESH"

        fun requestAllWidgetsUpdate(context: Context) {
            val appContext = context.applicationContext
            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                updateAllWidgetProviders(appContext, forceNetwork = false)
            }
        }

        fun requestPinWidget(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            val manager = AppWidgetManager.getInstance(context)
            if (!manager.isRequestPinAppWidgetSupported) return false
            val provider = ComponentName(context, WeatherClockWidgetProvider::class.java)
            return manager.requestPinAppWidget(provider, null, null)
        }

        private suspend fun updateAllWidgetProviders(
            context: Context,
            forceNetwork: Boolean
        ) {
            val manager = AppWidgetManager.getInstance(context)
            val repo = WeatherRepository.getInstance(context)
            val (snapshot, prefs) = repo.fetchWidgetWeather(forceNetwork = forceNetwork)
            if (forceNetwork && snapshot != null) {
                WeatherNotificationHelper.maybeNotifyExtremeWeather(
                    context = context,
                    snapshot = snapshot,
                    prefs = prefs,
                    prefsManager = repo.preferencesManager
                )
            }

            val mainIds = manager.getAppWidgetIds(ComponentName(context, WeatherClockWidgetProvider::class.java))
            for (widgetId in mainIds) {
                val options = manager.getAppWidgetOptions(widgetId)
                val views = buildRemoteViews(context, snapshot, prefs, options)
                manager.updateAppWidget(widgetId, views)
            }

            HorizontalWeatherWidgetProvider.updateAll(context, snapshot, prefs)
            CompactSquareWidgetProvider.updateAll(context, snapshot, prefs)
        }

        private suspend fun updateWidgets(
            context: Context,
            manager: AppWidgetManager,
            widgetIds: IntArray,
            forceNetwork: Boolean
        ) {
            val repo = WeatherRepository.getInstance(context)
            val (snapshot, prefs) = repo.fetchWidgetWeather(forceNetwork = forceNetwork)
            if (forceNetwork && snapshot != null) {
                WeatherNotificationHelper.maybeNotifyExtremeWeather(
                    context = context,
                    snapshot = snapshot,
                    prefs = prefs,
                    prefsManager = repo.preferencesManager
                )
            }

            for (widgetId in widgetIds) {
                val options = manager.getAppWidgetOptions(widgetId)
                val views = buildRemoteViews(context, snapshot, prefs, options)
                manager.updateAppWidget(widgetId, views)
            }
        }

        private fun resolveIsDark(context: Context, mode: AppThemeMode): Boolean {
            return when (mode) {
                AppThemeMode.DARK -> true
                AppThemeMode.LIGHT -> false
                AppThemeMode.SYSTEM -> {
                    val nightFlags = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                    nightFlags == Configuration.UI_MODE_NIGHT_YES
                }
            }
        }

        private fun buildRemoteViews(
            context: Context,
            snapshot: WeatherSnapshot?,
            prefs: WidgetPreferences,
            options: Bundle?
        ): RemoteViews {
            val appContext = context.applicationContext
            val views = RemoteViews(appContext.packageName, R.layout.widget_weather_clock)
            val isDark = resolveIsDark(appContext, prefs.themeMode)

            // 1. Clicking Time -> Opens Device Clock App
            views.setOnClickPendingIntent(
                R.id.widget_clock_zone,
                DeviceIntentLauncher.createClockPendingIntent(appContext)
            )

            // 2. Clicking Full-Width Date & Day Bar -> Opens Device Calendar App
            views.setOnClickPendingIntent(
                R.id.widget_date_zone,
                DeviceIntentLauncher.createCalendarPendingIntent(appContext)
            )

            // 3. Clicking Weather Prediction, Bottom Metrics, 5-Day Strip, or Sun Times -> Opens Full Weather Page
            val forecastPendingIntent = DeviceIntentLauncher.createForecastPendingIntent(appContext)
            views.setOnClickPendingIntent(R.id.widget_weather_zone, forecastPendingIntent)
            views.setOnClickPendingIntent(R.id.widget_bottom_metrics_zone, forecastPendingIntent)
            views.setOnClickPendingIntent(R.id.widget_five_day_zone, forecastPendingIntent)
            views.setOnClickPendingIntent(R.id.widget_sun_times, forecastPendingIntent)

            // Dedicated Refresh Button -> Triggers instant widget refresh broadcast
            val refreshIntent = Intent(appContext, WeatherClockWidgetProvider::class.java).apply {
                action = ACTION_WIDGET_REFRESH
                setPackage(appContext.packageName)
            }
            val refreshPending = PendingIntent.getBroadcast(
                appContext,
                1004,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_refresh_button, refreshPending)

            // Location Pill -> Refreshes when city exists, or opens app to choose city when empty
            val locationPending = if (snapshot != null) {
                PendingIntent.getBroadcast(
                    appContext,
                    1005,
                    refreshIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            } else {
                forecastPendingIntent
            }
            views.setOnClickPendingIntent(R.id.widget_location_pill, locationPending)

            // Compute exact widget dimensions so the backdrop corner radius is always circular with NO sharp turns
            val widthDp = (options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH) ?: 0)
                .takeIf { it > 100 } ?: 340
            val heightDp = (options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT) ?: 0)
                .takeIf { it > 100 } ?: 240
            val maxSideDp = maxOf(widthDp, heightDp).toFloat()
            val scale = (860f / maxSideDp).coerceIn(1.5f, 2.2f)
            val bmpW = (widthDp * scale).roundToInt()
            val bmpH = (heightDp * scale).roundToInt()
            val cornerPx = 26f * scale

            // Render dynamic Cerulean Ocean Blue / Airy Light liquid frosted glass backdrop
            views.setImageViewBitmap(
                R.id.widget_bg_image,
                WidgetArtRenderer.renderDynamicLiquidGlassBackdrop(
                    condition = snapshot?.conditionType,
                    tint = prefs.glassTint,
                    isDark = isDark,
                    dynamicWeather = prefs.dynamicWeatherAppearance,
                    opacity = prefs.glassOpacity,
                    isWindy = snapshot?.isWindy ?: false,
                    widthPx = bmpW,
                    heightPx = bmpH,
                    cornerRadiusPx = cornerPx
                )
            )

            // Apply Dark / Light adaptive glass drawables & high-contrast typography
            val tileBgRes = if (isDark) R.drawable.widget_tile_glass_dark else R.drawable.widget_tile_glass
            val pillBgRes = if (isDark) R.drawable.widget_mini_pill_dark else R.drawable.widget_mini_pill
            val locBgRes = if (isDark) R.drawable.widget_location_pill_dark else R.drawable.widget_location_pill
            val dateBgRes = if (isDark) R.drawable.widget_date_bar_dark else R.drawable.widget_date_bar_light

            views.setInt(R.id.widget_weather_zone, "setBackgroundResource", tileBgRes)
            views.setInt(R.id.widget_location_pill, "setBackgroundResource", locBgRes)
            views.setInt(R.id.widget_date_zone, "setBackgroundResource", dateBgRes)
            views.setImageViewResource(
                R.id.widget_refresh_button,
                if (isDark) R.drawable.ic_widget_refresh else R.drawable.ic_widget_refresh_dark
            )
            intArrayOf(
                R.id.widget_refresh_button,
                R.id.widget_dynamic_report,
                R.id.widget_sun_times,
                R.id.widget_stat_hilo,
                R.id.widget_stat_precip,
                R.id.widget_stat_wind,
                R.id.widget_stat_humidity,
                R.id.widget_day1_card,
                R.id.widget_day2_card,
                R.id.widget_day3_card,
                R.id.widget_day4_card,
                R.id.widget_day5_card
            ).forEach { id ->
                views.setInt(id, "setBackgroundResource", pillBgRes)
            }

            val primaryColor = if (isDark) Color.parseColor("#F3FAFF") else Color.parseColor("#082438")
            val secondaryColor = if (isDark) Color.parseColor("#B8D7EB") else Color.parseColor("#2A5270")
            val mutedColor = if (isDark) Color.parseColor("#8FBDD9") else Color.parseColor("#47708F")
            val accentColor = WidgetArtRenderer.tintAccentColor(prefs.glassTint, isDark)

            views.setTextColor(R.id.widget_city_name, primaryColor)
            views.setTextColor(R.id.widget_updated_label, mutedColor)
            views.setTextColor(R.id.widget_dynamic_report, primaryColor)
            views.setTextColor(R.id.widget_time_12h, primaryColor)
            views.setTextColor(R.id.widget_ampm_12h, secondaryColor)
            views.setTextColor(R.id.widget_time_24h, primaryColor)
            views.setTextColor(R.id.widget_date_clock, primaryColor)
            views.setTextColor(R.id.widget_date_chevron, accentColor)
            views.setTextColor(R.id.widget_today_summary, secondaryColor)
            views.setTextColor(R.id.widget_sun_times, primaryColor)
            views.setTextColor(R.id.widget_primary_temp, primaryColor)
            views.setTextColor(R.id.widget_secondary_condition, secondaryColor)
            views.setTextColor(R.id.widget_feels_like, mutedColor)
            views.setTextColor(R.id.widget_stat_hilo, primaryColor)
            views.setTextColor(R.id.widget_stat_precip, primaryColor)
            views.setTextColor(R.id.widget_stat_wind, primaryColor)
            views.setTextColor(R.id.widget_stat_humidity, primaryColor)

            // Apply 12h vs 24h Clock visibility
            if (prefs.use24HourClock) {
                views.setViewVisibility(R.id.widget_time_12h, View.GONE)
                views.setViewVisibility(R.id.widget_ampm_12h, View.GONE)
                views.setViewVisibility(R.id.widget_time_24h, View.VISIBLE)
            } else {
                views.setViewVisibility(R.id.widget_time_12h, View.VISIBLE)
                views.setViewVisibility(R.id.widget_ampm_12h, View.VISIBLE)
                views.setViewVisibility(R.id.widget_time_24h, View.GONE)
            }

            if (snapshot != null) {
                views.setTextViewText(R.id.widget_city_name, snapshot.displayLocation)
                val timePattern = if (prefs.use24HourClock) "HH:mm" else "h:mm a"
                val timeStamp = SimpleDateFormat(timePattern, Locale.getDefault())
                    .format(Date(snapshot.updatedAtMillis))
                views.setTextViewText(
                    R.id.widget_updated_label,
                    "Updated $timeStamp"
                )

                // Dynamic Weather Live Report Pill
                views.setViewVisibility(
                    R.id.widget_dynamic_report,
                    if (prefs.dynamicWeatherAppearance) View.VISIBLE else View.GONE
                )
                views.setTextViewText(R.id.widget_dynamic_report, "● ${snapshot.dynamicReportBadge}")

                views.setTextViewText(R.id.widget_today_summary, "Today: ${snapshot.todaySummary}")

                // Sunrise & Sunset Times directly on Home Screen Widget
                val sr = WeatherFormatters.formatClockFromIso(snapshot.sunriseIso, prefs.use24HourClock)
                val ss = WeatherFormatters.formatClockFromIso(snapshot.sunsetIso, prefs.use24HourClock)
                views.setTextViewText(R.id.widget_sun_times, "☀ $sr  •  ☾ $ss")

                val primaryTemp = WeatherFormatters.formatPrimaryTemp(snapshot.currentTempF, prefs.unitMode)
                val secondaryTemp = WeatherFormatters.formatSecondaryTemp(snapshot.currentTempF, prefs.unitMode)
                val feelsLikeTemp = WeatherFormatters.formatPrimaryTemp(snapshot.feelsLikeF, prefs.unitMode)
                views.setTextViewText(R.id.widget_primary_temp, primaryTemp)
                views.setTextViewText(
                    R.id.widget_secondary_condition,
                    if (secondaryTemp != null) "$secondaryTemp • ${snapshot.conditionLabel}" else snapshot.conditionLabel
                )
                views.setTextViewText(R.id.widget_feels_like, "Feels like $feelsLikeTemp")

                val hi = WeatherFormatters.formatCompactTemp(snapshot.highF, prefs.unitMode)
                val lo = WeatherFormatters.formatCompactTemp(snapshot.lowF, prefs.unitMode)
                views.setTextViewText(R.id.widget_stat_hilo, "↑$hi  ↓$lo")

                // Bottom Precipitation, Wind, and Humidity metrics
                views.setTextViewText(R.id.widget_stat_precip, "Rain ${snapshot.precipProbability}%")
                views.setTextViewText(
                    R.id.widget_stat_wind,
                    "Wind ${WeatherFormatters.formatWind(snapshot.windMph, prefs.unitMode)}"
                )
                views.setTextViewText(R.id.widget_stat_humidity, "Hum ${snapshot.humidityPercent}%")

                // Render custom volumetric artwork & UV arc gauge
                views.setImageViewBitmap(
                    R.id.widget_weather_art,
                    WidgetArtRenderer.renderWeatherIcon(snapshot.conditionType, 180)
                )
                views.setImageViewBitmap(
                    R.id.widget_uv_gauge,
                    WidgetArtRenderer.renderUvGauge(snapshot.uvIndex, 84)
                )

                // Populate 5-Day Forecast Strip
                val fiveDays = if (snapshot.daily.size >= 6) snapshot.daily.drop(1).take(5) else snapshot.daily.take(5)
                if (fiveDays.isNotEmpty()) {
                    val weekLow = fiveDays.minOf { it.lowF }
                    val weekHigh = fiveDays.maxOf { it.highF }
                    val iconIds = intArrayOf(
                        R.id.widget_day1_icon, R.id.widget_day2_icon, R.id.widget_day3_icon,
                        R.id.widget_day4_icon, R.id.widget_day5_icon
                    )
                    val labelIds = intArrayOf(
                        R.id.widget_day1_label, R.id.widget_day2_label, R.id.widget_day3_label,
                        R.id.widget_day4_label, R.id.widget_day5_label
                    )
                    val barIds = intArrayOf(
                        R.id.widget_day1_bar, R.id.widget_day2_bar, R.id.widget_day3_bar,
                        R.id.widget_day4_bar, R.id.widget_day5_bar
                    )
                    fiveDays.forEachIndexed { idx, day ->
                        val cond = WeatherFormatters.mapWmoToCondition(day.weatherCode, true, day.precipProbability)
                        val isRainy = day.precipProbability >= 40 || day.weatherCode in 51..99
                        views.setImageViewBitmap(iconIds[idx], WidgetArtRenderer.renderWeatherIcon(cond, 48))
                        views.setTextColor(labelIds[idx], primaryColor)
                        views.setTextViewText(
                            labelIds[idx],
                            "${day.dayShort} ${WeatherFormatters.formatCompactTemp(day.highF, prefs.unitMode)}"
                        )
                        views.setImageViewBitmap(
                            barIds[idx],
                            WidgetArtRenderer.renderTempRangeBar(
                                dayLow = day.lowF,
                                dayHigh = day.highF,
                                weekLow = weekLow,
                                weekHigh = weekHigh,
                                isRainy = isRainy,
                                widthPx = 120,
                                heightPx = 14
                            )
                        )
                    }
                }
            } else {
                views.setTextViewText(
                    R.id.widget_city_name,
                    appContext.getString(R.string.widget_no_city_title)
                )
                views.setTextViewText(
                    R.id.widget_updated_label,
                    appContext.getString(R.string.widget_no_city_subtitle)
                )
                views.setViewVisibility(R.id.widget_dynamic_report, View.GONE)
            }

            return views
        }
    }
}
