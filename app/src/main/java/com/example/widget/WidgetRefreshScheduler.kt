package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import com.example.model.WidgetRefreshInterval

/**
 * Battery-friendly periodic widget refresh scheduler powered by AlarmManager.setInexactRepeating
 * (non-waking ELAPSED_REALTIME — requires zero extra permissions and complies with Play policies).
 */
object WidgetRefreshScheduler {

    private const val REQUEST_CODE_AUTO_REFRESH = 4021

    fun schedule(context: Context, interval: WidgetRefreshInterval) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val refreshIntent = Intent(appContext, WeatherClockWidgetProvider::class.java).apply {
            action = WeatherClockWidgetProvider.ACTION_WIDGET_REFRESH
        }
        val pendingIntent = PendingIntent.getBroadcast(
            appContext,
            REQUEST_CODE_AUTO_REFRESH,
            refreshIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)

        val intervalMs = interval.intervalMinutes * 60_000L
        if (intervalMs <= 0L) {
            return
        }

        val triggerAt = SystemClock.elapsedRealtime() + intervalMs
        alarmManager.setInexactRepeating(
            AlarmManager.ELAPSED_REALTIME,
            triggerAt,
            intervalMs,
            pendingIntent
        )
    }
}
