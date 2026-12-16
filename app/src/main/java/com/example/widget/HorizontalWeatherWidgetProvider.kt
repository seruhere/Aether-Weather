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
import android.widget.RemoteViews
import com.example.R
import com.example.data.WeatherRepository
import com.example.model.AppThemeMode
import com.example.model.WeatherFormatters
import com.example.model.WeatherSnapshot
import com.example.model.WidgetPreferences
import com.example.util.DeviceIntentLauncher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class HorizontalWeatherWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                updateWidgets(context, appWidgetManager, appWidgetIds, forceNetwork = true)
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
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                updateWidgets(context, appWidgetManager, intArrayOf(appWidgetId), forceNetwork = false)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == WeatherClockWidgetProvider.ACTION_WIDGET_REFRESH) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, HorizontalWeatherWidgetProvider::class.java))
            if (ids.isNotEmpty()) {
                val pendingResult = goAsync()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    try {
                        updateWidgets(context, manager, ids, forceNetwork = true)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }

    companion object {
        fun requestPinWidget(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            val manager = AppWidgetManager.getInstance(context)
            if (!manager.isRequestPinAppWidgetSupported) return false
            val provider = ComponentName(context, HorizontalWeatherWidgetProvider::class.java)
            return manager.requestPinAppWidget(provider, null, null)
        }

        suspend fun updateAll(
            context: Context,
            snapshot: WeatherSnapshot?,
            prefs: WidgetPreferences
        ) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, HorizontalWeatherWidgetProvider::class.java))
            if (ids.isEmpty()) return
            for (widgetId in ids) {
                val options = manager.getAppWidgetOptions(widgetId)
                manager.updateAppWidget(widgetId, buildRemoteViews(context, snapshot, prefs, options))
            }
        }

        private suspend fun updateWidgets(
            context: Context,
            manager: AppWidgetManager,
            widgetIds: IntArray,
            forceNetwork: Boolean
        ) {
            val repo = WeatherRepository.getInstance(context)
            val (snapshot, prefs) = repo.fetchWidgetWeather(forceNetwork = forceNetwork)
            for (widgetId in widgetIds) {
                val options = manager.getAppWidgetOptions(widgetId)
                manager.updateAppWidget(widgetId, buildRemoteViews(context, snapshot, prefs, options))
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
            val views = RemoteViews(context.packageName, R.layout.widget_horizontal_weather)
            val isDark = resolveIsDark(context, prefs.themeMode)

            // Left: Date & Day -> Opens Calendar
            views.setOnClickPendingIntent(
                R.id.widget_h_date_zone,
                DeviceIntentLauncher.createCalendarPendingIntent(context)
            )
            // Right: Current Weather -> Opens Weather App
            views.setOnClickPendingIntent(
                R.id.widget_h_weather_zone,
                DeviceIntentLauncher.createForecastPendingIntent(context)
            )
            // Refresh Button -> Refreshes all widgets
            val refreshIntent = Intent(context, WeatherClockWidgetProvider::class.java).apply {
                action = WeatherClockWidgetProvider.ACTION_WIDGET_REFRESH
            }
            val refreshPending = PendingIntent.getBroadcast(
                context,
                1012,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_h_refresh_button, refreshPending)

            val widthDp = (options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH) ?: 0)
                .takeIf { it > 120 } ?: 320
            val heightDp = (options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT) ?: 0)
                .takeIf { it > 48 } ?: 82
            val scale = (760f / maxOf(widthDp, heightDp).toFloat()).coerceIn(1.6f, 2.4f)
            val bmpW = (widthDp * scale).roundToInt()
            val bmpH = (heightDp * scale).roundToInt().coerceAtLeast(180)
            val cornerPx = 22f * scale

            views.setImageViewBitmap(
                R.id.widget_h_bg,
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

            val pillBgRes = if (isDark) R.drawable.widget_mini_pill_dark else R.drawable.widget_mini_pill
            views.setInt(R.id.widget_h_weather_zone, "setBackgroundResource", pillBgRes)
            views.setInt(R.id.widget_h_refresh_button, "setBackgroundResource", pillBgRes)
            views.setImageViewResource(
                R.id.widget_h_refresh_button,
                if (isDark) R.drawable.ic_widget_refresh else R.drawable.ic_widget_refresh_dark
            )

            val primaryColor = if (isDark) Color.parseColor("#F3FAFF") else Color.parseColor("#082438")
            val secondaryColor = if (isDark) Color.parseColor("#B2D5EB") else Color.parseColor("#2A5270")
            val accentColor = if (isDark) Color.parseColor("#6BD4FF") else Color.parseColor("#0B6399")

            views.setTextColor(R.id.widget_h_day_clock, primaryColor)
            views.setTextColor(R.id.widget_h_date_clock, secondaryColor)
            views.setTextColor(R.id.widget_h_city, accentColor)
            views.setTextColor(R.id.widget_h_temp, primaryColor)
            views.setTextColor(R.id.widget_h_condition, secondaryColor)

            if (snapshot != null) {
                views.setTextViewText(R.id.widget_h_city, snapshot.cityName)
                views.setTextViewText(
                    R.id.widget_h_temp,
                    WeatherFormatters.formatPrimaryTemp(snapshot.currentTempF, prefs.unitMode)
                )
                views.setTextViewText(R.id.widget_h_condition, snapshot.conditionLabel)
                views.setImageViewBitmap(
                    R.id.widget_h_weather_art,
                    WidgetArtRenderer.renderWeatherIcon(snapshot.conditionType, 120)
                )
            }

            return views
        }
    }
}
