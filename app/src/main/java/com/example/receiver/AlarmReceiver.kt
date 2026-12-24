package com.example.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.ClockPreferencesRepository
import com.example.util.VoiceSpeaker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getIntExtra(EXTRA_ALARM_ID, 1)
        val label = intent.getStringExtra(EXTRA_ALARM_LABEL) ?: "অ্যালার্ম"
        val shouldVibrate = intent.getBooleanExtra(EXTRA_ALARM_VIBRATE, true)
        val shouldSpeak = intent.getBooleanExtra(EXTRA_ALARM_SPEAK, true)
        val isRepeating = intent.getBooleanExtra(EXTRA_ALARM_REPEATING, false)

        showAlarmNotification(context, alarmId, label)

        if (shouldVibrate) {
            vibrateBriefly(context)
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = ClockPreferencesRepository(context)
                val settings = repo.getSettingsSnapshot()
                if (isRepeating) {
                    val alarms = repo.getAlarmsSnapshot()
                    alarms.firstOrNull { it.id == alarmId && it.isEnabled }?.let {
                        AlarmScheduler.scheduleAlarm(context, it)
                    }
                } else {
                    val alarms = repo.getAlarmsSnapshot().map {
                        if (it.id == alarmId) it.copy(isEnabled = false) else it
                    }
                    repo.saveAlarms(alarms)
                }

                if (shouldSpeak) {
                    val timePhrase = com.example.util.VoiceTimeFormatter.formatAnnouncement(
                        calendar = java.util.Calendar.getInstance(),
                        language = settings.voiceLanguage,
                        is24Hour = settings.is24Hour
                    )
                    val speaker = VoiceSpeaker(context)
                    speaker.speakText("$timePhrase $label।", settings)
                    delay(6000L)
                    speaker.shutdown()
                }
            } catch (_: Exception) {
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun showAlarmNotification(context: Context, alarmId: Int, label: String) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.alarm_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.alarm_channel_desc)
                enableVibration(true)
            }
            nm.createNotificationChannel(channel)
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context, alarmId, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(context.getString(R.string.app_name))
            .setContentText(label)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setSound(alarmSound)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        nm.notify(alarmId, notification)
    }

    private fun vibrateBriefly(context: Context) {
        try {
            val pattern = longArrayOf(0, 450, 200, 450, 200, 600)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                val v = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v.vibrate(VibrationEffect.createWaveform(pattern, -1))
                } else {
                    @Suppress("DEPRECATION")
                    v.vibrate(pattern, -1)
                }
            }
        } catch (_: Exception) { }
    }

    companion object {
        const val CHANNEL_ID = "smart_clock_alarm_channel"
        const val EXTRA_ALARM_ID = "extra_alarm_id"
        const val EXTRA_ALARM_LABEL = "extra_alarm_label"
        const val EXTRA_ALARM_VIBRATE = "extra_alarm_vibrate"
        const val EXTRA_ALARM_SPEAK = "extra_alarm_speak"
        const val EXTRA_ALARM_REPEATING = "extra_alarm_repeating"
    }
}
