package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.ClockPreferencesRepository
import com.example.widget.ClockWidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val repo = ClockPreferencesRepository(context)
                    val settings = repo.getSettingsSnapshot()
                    if (settings.voiceEnabled) {
                        AlarmScheduler.scheduleNextVoiceAnnouncement(context, settings)
                    }
                    repo.getAlarmsSnapshot().filter { it.isEnabled }.forEach { alarm ->
                        AlarmScheduler.scheduleAlarm(context, alarm)
                    }
                    ClockWidgetUpdater.updateAllWidgets(context)
                } catch (_: Exception) {
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
