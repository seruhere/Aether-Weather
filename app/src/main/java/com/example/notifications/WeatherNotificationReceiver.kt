package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.WeatherRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class WeatherNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != WeatherNotificationHelper.ACTION_DAILY_WEATHER_NOTIFICATION) return

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val repo = WeatherRepository.getInstance(context)
                val (snapshot, prefs) = repo.fetchWidgetWeather(forceNetwork = true)
                if (snapshot != null) {
                    if (prefs.dailyNotificationEnabled) {
                        WeatherNotificationHelper.postDailyWeatherNotification(context, snapshot, prefs)
                    }
                    WeatherNotificationHelper.maybeNotifyExtremeWeather(
                        context = context,
                        snapshot = snapshot,
                        prefs = prefs,
                        prefsManager = repo.preferencesManager
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
