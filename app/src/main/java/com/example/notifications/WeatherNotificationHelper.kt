package com.example.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.PreferencesManager
import com.example.model.UnitDisplayMode
import com.example.model.WeatherFormatters
import com.example.model.WeatherSnapshot
import com.example.model.WidgetPreferences
import com.example.util.DeviceIntentLauncher
import java.util.Calendar

data class ExtremeWeatherAlert(
    val key: String,
    val title: String,
    val body: String
)

object WeatherNotificationHelper {

    const val ACTION_DAILY_WEATHER_NOTIFICATION = "com.serma.aetherweather.ACTION_DAILY_WEATHER_NOTIFICATION"

    private const val CHANNEL_EXTREME_ALERTS = "aether_extreme_weather_alerts"
    private const val CHANNEL_DAILY_SUMMARY = "aether_daily_weather_briefing"

    private const val NOTIFICATION_ID_EXTREME = 4101
    private const val NOTIFICATION_ID_DAILY = 4102
    private const val DAILY_ALARM_REQUEST_CODE = 4201
    private const val EXTREME_COOLDOWN_MS = 4 * 60 * 60 * 1000L

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val extremeChannel = NotificationChannel(
            CHANNEL_EXTREME_ALERTS,
            context.getString(R.string.channel_extreme_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_extreme_desc)
            enableVibration(true)
        }

        val dailyChannel = NotificationChannel(
            CHANNEL_DAILY_SUMMARY,
            context.getString(R.string.channel_daily_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.channel_daily_desc)
        }

        manager.createNotificationChannel(extremeChannel)
        manager.createNotificationChannel(dailyChannel)
    }

    fun evaluateExtremeWeather(
        snapshot: WeatherSnapshot,
        unitMode: UnitDisplayMode
    ): ExtremeWeatherAlert? {
        val city = snapshot.cityName
        val tempStr = WeatherFormatters.formatPrimaryTemp(snapshot.currentTempF, unitMode)
        val feelsStr = WeatherFormatters.formatPrimaryTemp(snapshot.feelsLikeF, unitMode)
        val windStr = WeatherFormatters.formatWind(snapshot.windMph, unitMode)
        val currentHourPrecipMm = snapshot.hourly.firstOrNull()?.precipMm ?: 0.0

        return when {
            snapshot.windMph >= 35.0 || snapshot.pressureHpa <= 985.0 -> ExtremeWeatherAlert(
                key = "cyclone_${snapshot.cityId}",
                title = "Cyclone & Gale Warning — $city",
                body = "Strong winds at $windStr (pressure ${snapshot.pressureHpa.toInt()} hPa). Secure loose items and avoid exposed areas."
            )

            snapshot.weatherCode in listOf(95, 96, 99) -> ExtremeWeatherAlert(
                key = "storm_${snapshot.cityId}",
                title = "Severe Thunderstorm Alert — $city",
                body = "${snapshot.conditionLabel} reported in $city with winds at $windStr. Stay indoors until storms pass."
            )

            snapshot.weatherCode in listOf(65, 67, 82) ||
                (snapshot.precipProbability >= 85 && currentHourPrecipMm >= 4.0) -> ExtremeWeatherAlert(
                key = "heavy_rain_${snapshot.cityId}",
                title = "Heavy Rain Alert — $city",
                body = "Intense rainfall expected (${snapshot.precipProbability}% chance, ${"%.1f".format(currentHourPrecipMm)} mm/h). Watch for waterlogging."
            )

            snapshot.weatherCode in listOf(75, 86) -> ExtremeWeatherAlert(
                key = "heavy_snow_${snapshot.cityId}",
                title = "Heavy Snowfall Alert — $city",
                body = "Heavy snow at $tempStr (feels like $feelsStr). Expect slippery roads and reduced visibility."
            )

            snapshot.currentTempF >= 100.0 || snapshot.feelsLikeF >= 104.0 -> ExtremeWeatherAlert(
                key = "extreme_heat_${snapshot.cityId}",
                title = "Extreme Heat Alert — $city",
                body = "Temperature is $tempStr (feels like $feelsStr). Stay hydrated and limit direct sun exposure."
            )

            snapshot.currentTempF <= 23.0 || snapshot.feelsLikeF <= 18.0 -> ExtremeWeatherAlert(
                key = "extreme_cold_${snapshot.cityId}",
                title = "Freeze & Cold Alert — $city",
                body = "Freezing temperature at $tempStr (feels like $feelsStr). Bundle up and protect exposed pipes."
            )

            snapshot.airQuality.usAqi >= 151 -> ExtremeWeatherAlert(
                key = "aqi_${snapshot.cityId}",
                title = "Unhealthy Air Quality — $city",
                body = "$city AQI reached ${snapshot.airQuality.usAqi} (${WeatherFormatters.aqiCategory(snapshot.airQuality.usAqi)}). Consider limiting outdoor exertion."
            )

            snapshot.uvIndex >= 10.5 -> ExtremeWeatherAlert(
                key = "uv_${snapshot.cityId}",
                title = "Extreme UV Warning — $city",
                body = "UV Index is ${"%.1f".format(snapshot.uvIndex)}. Wear sun protection and seek shade during midday hours."
            )

            else -> null
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun maybeNotifyExtremeWeather(
        context: Context,
        snapshot: WeatherSnapshot,
        prefs: WidgetPreferences,
        prefsManager: PreferencesManager
    ) {
        if (!prefs.extremeAlertsEnabled || !hasNotificationPermission(context)) return
        val alert = evaluateExtremeWeather(snapshot, prefs.unitMode) ?: return

        val (lastKey, lastAt) = prefsManager.getLastExtremeAlert()
        val now = System.currentTimeMillis()
        if (lastKey == alert.key && (now - lastAt) < EXTREME_COOLDOWN_MS) {
            return
        }

        ensureChannels(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_EXTREME_ALERTS)
            .setSmallIcon(R.drawable.ic_notification_weather)
            .setContentTitle(alert.title)
            .setContentText(alert.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(alert.body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(createLaunchIntent(context, 4301))
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_EXTREME, notification)
            prefsManager.recordExtremeAlertSent(alert.key, now)
        }
    }

    @SuppressLint("MissingPermission")
    fun postDailyWeatherNotification(
        context: Context,
        snapshot: WeatherSnapshot,
        prefs: WidgetPreferences
    ) {
        if (!prefs.dailyNotificationEnabled || !hasNotificationPermission(context)) return
        ensureChannels(context)

        val temp = WeatherFormatters.formatPrimaryTemp(snapshot.currentTempF, prefs.unitMode)
        val feels = WeatherFormatters.formatPrimaryTemp(snapshot.feelsLikeF, prefs.unitMode)
        val hi = WeatherFormatters.formatCompactTemp(snapshot.highF, prefs.unitMode)
        val lo = WeatherFormatters.formatCompactTemp(snapshot.lowF, prefs.unitMode)
        val wind = WeatherFormatters.formatWind(snapshot.windMph, prefs.unitMode)

        val title = "${snapshot.cityName}: $temp • ${snapshot.conditionLabel}"
        val body = "Feels like $feels • High $hi / Low $lo • Rain ${snapshot.precipProbability}% • Wind $wind. ${snapshot.todaySummary}."

        val notification = NotificationCompat.Builder(context, CHANNEL_DAILY_SUMMARY)
            .setSmallIcon(R.drawable.ic_notification_weather)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(createLaunchIntent(context, 4302))
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_DAILY, notification)
        }
    }

    fun scheduleDailyNotification(
        context: Context,
        enabled: Boolean,
        hour: Int,
        minute: Int
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, WeatherNotificationReceiver::class.java).apply {
            action = ACTION_DAILY_WEATHER_NOTIFICATION
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            DAILY_ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
        if (!enabled) return

        val now = Calendar.getInstance()
        val trigger = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now.timeInMillis) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC,
            trigger.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun formatTimeLabel(hour: Int, minute: Int, use24Hour: Boolean): String {
        val h = hour.coerceIn(0, 23)
        val m = minute.coerceIn(0, 59)
        return if (use24Hour) {
            String.format("%02d:%02d", h, m)
        } else {
            val suffix = if (h >= 12) "PM" else "AM"
            val h12 = when {
                h == 0 -> 12
                h > 12 -> h - 12
                else -> h
            }
            String.format("%d:%02d %s", h12, m, suffix)
        }
    }

    private fun createLaunchIntent(context: Context, requestCode: Int): PendingIntent {
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(DeviceIntentLauncher.EXTRA_OPEN_FORECAST, true)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
