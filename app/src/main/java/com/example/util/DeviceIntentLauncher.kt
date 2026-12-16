package com.example.util

import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import android.provider.CalendarContract
import com.example.MainActivity

object DeviceIntentLauncher {

    const val EXTRA_OPEN_FORECAST = "extra_open_forecast"
    const val ACTION_OPEN_CLOCK_FROM_WIDGET = "com.serma.aetherweather.ACTION_OPEN_CLOCK"
    const val ACTION_OPEN_CALENDAR_FROM_WIDGET = "com.serma.aetherweather.ACTION_OPEN_CALENDAR"

    fun buildClockIntent(): Intent {
        return Intent(AlarmClock.ACTION_SHOW_ALARMS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun buildCalendarIntent(timeMillis: Long = System.currentTimeMillis()): Intent {
        val builder = CalendarContract.CONTENT_URI.buildUpon()
        builder.appendPath("time")
        ContentUris.appendId(builder, timeMillis)
        return Intent(Intent.ACTION_VIEW).setData(builder.build()).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun buildForecastAppIntent(context: Context): Intent {
        return Intent(context, MainActivity::class.java).apply {
            putExtra(EXTRA_OPEN_FORECAST, true)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
    }

    fun openClockApp(context: Context): Boolean {
        val candidates = listOf(
            Intent(AlarmClock.ACTION_SHOW_ALARMS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) },
            Intent(AlarmClock.ACTION_SHOW_TIMERS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) },
            Intent(AlarmClock.ACTION_SET_ALARM).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) },
            context.packageManager.getLaunchIntentForPackage("com.google.android.deskclock"),
            context.packageManager.getLaunchIntentForPackage("com.android.deskclock"),
            context.packageManager.getLaunchIntentForPackage("com.sec.android.app.clockpackage")
        ).filterNotNull()

        for (intent in candidates) {
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                return true
            } catch (_: ActivityNotFoundException) {
                // Try next candidate
            } catch (_: SecurityException) {
                // Try next candidate
            }
        }
        return false
    }

    fun openCalendarApp(context: Context): Boolean {
        val timeIntent = buildCalendarIntent()
        val selectorIntent = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val candidates = listOfNotNull(
            timeIntent,
            selectorIntent,
            context.packageManager.getLaunchIntentForPackage("com.google.android.calendar"),
            context.packageManager.getLaunchIntentForPackage("com.android.calendar"),
            context.packageManager.getLaunchIntentForPackage("com.samsung.android.calendar")
        )

        for (intent in candidates) {
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                return true
            } catch (_: ActivityNotFoundException) {
                // Try next candidate
            } catch (_: SecurityException) {
                // Try next candidate
            }
        }
        return false
    }

    fun createClockPendingIntent(context: Context): PendingIntent {
        val intent = buildClockIntent()
        return PendingIntent.getActivity(
            context,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun createCalendarPendingIntent(context: Context): PendingIntent {
        val intent = buildCalendarIntent()
        return PendingIntent.getActivity(
            context,
            1002,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun createForecastPendingIntent(context: Context): PendingIntent {
        val intent = buildForecastAppIntent(context)
        return PendingIntent.getActivity(
            context,
            1003,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
