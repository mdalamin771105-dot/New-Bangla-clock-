package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.ClockPreferencesRepository
import com.example.util.VoiceSpeaker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar

class VoiceAnnouncementReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = ClockPreferencesRepository(context)
                val settings = repo.getSettingsSnapshot()
                if (!settings.voiceEnabled) return@launch

                // Always reschedule next tick first so chain never breaks
                AlarmScheduler.scheduleNextVoiceAnnouncement(context, settings)
                com.example.widget.ClockWidgetUpdater.updateAllWidgets(context)

                // Respect optional quiet/active hours window
                val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                val inWindow = if (!settings.voiceSpecificWindowEnabled) {
                    true
                } else if (settings.voiceStartHour <= settings.voiceEndHour) {
                    currentHour in settings.voiceStartHour..settings.voiceEndHour
                } else {
                    currentHour >= settings.voiceStartHour || currentHour <= settings.voiceEndHour
                }

                if (inWindow) {
                    val speaker = VoiceSpeaker(context)
                    speaker.speakCurrentTime(settings)
                    delay(5000L)
                    speaker.shutdown()
                }
            } catch (_: Exception) {
            } finally {
                pendingResult.finish()
            }
        }
    }
}
