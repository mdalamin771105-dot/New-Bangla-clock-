package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.ClockPreferencesRepository
import com.example.renderer.ClockBitmapRenderer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

const val ACTION_CLOCK_WIDGET_TICK = "com.example.ACTION_CLOCK_WIDGET_TICK"

object ClockWidgetUpdater {

    fun updateAllWidgets(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val providers = listOf(
            ClockWidget2x2Provider::class.java to "2x2",
            ClockWidget4x2Provider::class.java to "4x2",
            ClockWidget4x4Provider::class.java to "4x4",
        )
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = ClockPreferencesRepository(context).getSettingsSnapshot()
                for ((cls, gridType) in providers) {
                    val ids = manager.getAppWidgetIds(ComponentName(context, cls))
                    for (id in ids) {
                        val options = manager.getAppWidgetOptions(id)
                        updateSingleWidget(context, manager, id, gridType, options, settings)
                    }
                }
            } catch (_: Exception) { }
        }
    }

    fun updateProvider(
        context: Context,
        manager: AppWidgetManager,
        appWidgetIds: IntArray,
        gridType: String,
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = ClockPreferencesRepository(context).getSettingsSnapshot()
                for (id in appWidgetIds) {
                    val options = manager.getAppWidgetOptions(id)
                    updateSingleWidget(context, manager, id, gridType, options, settings)
                }
            } catch (_: Exception) { }
        }
    }

    private fun updateSingleWidget(
        context: Context,
        manager: AppWidgetManager,
        appWidgetId: Int,
        gridType: String,
        options: Bundle?,
        settings: com.example.model.ClockSettings,
    ) {
        val density = context.resources.displayMetrics.density
        val defaultW = if (gridType == "2x2") 160 else 310
        val defaultH = if (gridType == "4x4") 310 else 160
        val minW = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, defaultW)?.takeIf { it > 0 } ?: defaultW
        val minH = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, defaultH)?.takeIf { it > 0 } ?: defaultH

        val wPx = (minW * density).toInt().coerceIn(220, 960)
        val hPx = (minH * density).toInt().coerceIn(220, 960)

        val bmp = ClockBitmapRenderer.renderWidgetBitmap(
            context = context,
            widthPx = wPx,
            heightPx = hPx,
            settings = settings,
            gridType = gridType
        )

        val views = RemoteViews(context.packageName, R.layout.widget_clock)
        views.setImageViewBitmap(R.id.widget_clock_image, bmp)

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context, appWidgetId, launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, pi)

        manager.updateAppWidget(appWidgetId, views)
    }
}

open class BaseClockWidgetProvider(private val gridType: String) : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        ClockWidgetUpdater.updateProvider(context, appWidgetManager, appWidgetIds, gridType)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        ClockWidgetUpdater.updateProvider(context, appWidgetManager, intArrayOf(appWidgetId), gridType)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_CLOCK_WIDGET_TICK ||
            intent.action == Intent.ACTION_TIME_CHANGED ||
            intent.action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            ClockWidgetUpdater.updateAllWidgets(context)
        }
    }
}

class ClockWidget2x2Provider : BaseClockWidgetProvider("2x2")
class ClockWidget4x2Provider : BaseClockWidgetProvider("4x2")
class ClockWidget4x4Provider : BaseClockWidgetProvider("4x4")
