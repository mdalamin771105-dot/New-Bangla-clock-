package com.example.util

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import com.example.model.AppLanguage
import com.example.model.ClockSettings
import com.example.model.VoiceGender
import java.util.Calendar
import java.util.Locale

class VoiceSpeaker(
    context: Context,
    private val onReadyChanged: (Boolean, String?) -> Unit = { _, _ -> }
) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    @Volatile private var isReady = false
    private var pendingUtterance: (() -> Unit)? = null

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isReady = true
            val bnSupported = checkBengaliAvailable()
            val note = if (bnSupported) null else "বাংলা TTS ভয়েস ইন্সটল নেই — ডিভাইসের Speech সেটিংস থেকে বাংলা ডাউনলোড করুন।"
            onReadyChanged(true, note)
            pendingUtterance?.invoke()
            pendingUtterance = null
        } else {
            isReady = false
            onReadyChanged(false, "Text-to-Speech চালু করা যায়নি।")
        }
    }

    fun checkBengaliAvailable(): Boolean {
        val engine = tts ?: return false
        val resBD = engine.isLanguageAvailable(Locale.forLanguageTag("bn-BD"))
        val resIN = engine.isLanguageAvailable(Locale.forLanguageTag("bn-IN"))
        return resBD >= TextToSpeech.LANG_AVAILABLE || resIN >= TextToSpeech.LANG_AVAILABLE
    }

    fun speakCurrentTime(settings: ClockSettings, onResult: ((String) -> Unit)? = null) {
        val text = VoiceTimeFormatter.formatAnnouncement(
            calendar = Calendar.getInstance(),
            language = settings.voiceLanguage,
            is24Hour = settings.is24Hour
        )
        speakText(text, settings)
        onResult?.invoke(text)
    }

    fun speakText(text: String, settings: ClockSettings) {
        val action = {
            val engine = tts
            if (engine != null) {
                val targetLocale = if (settings.voiceLanguage == AppLanguage.BENGALI) {
                    val bd = Locale.forLanguageTag("bn-BD")
                    if (engine.isLanguageAvailable(bd) >= TextToSpeech.LANG_AVAILABLE) bd
                    else Locale.forLanguageTag("bn-IN")
                } else {
                    Locale.US
                }
                val langResult = engine.setLanguage(targetLocale)
                if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.setLanguage(Locale.US)
                }

                // Best-effort voice gender selection when the device TTS engine provides multiple voices
                try {
                    val voices = engine.voices?.filter {
                        it.locale.language.equals(targetLocale.language, ignoreCase = true)
                    }.orEmpty()
                    if (voices.isNotEmpty()) {
                        val preferred = selectVoiceByGender(voices, settings.voiceGender)
                        if (preferred != null) {
                            engine.voice = preferred
                        }
                    }
                } catch (_: Exception) { }

                // Adjust pitch subtly to reinforce gender preference when TTS only ships one voice
                val pitch = if (settings.voiceGender == VoiceGender.FEMALE) 1.06f else 0.88f
                engine.setPitch(pitch)
                engine.setSpeechRate(settings.voiceSpeed.coerceIn(0.5f, 1.6f))

                val params = Bundle().apply {
                    putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, settings.voiceVolume.coerceIn(0.1f, 1.0f))
                }
                engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, "smart_clock_tts_${System.currentTimeMillis()}")
            }
        }
        if (isReady) {
            action()
        } else {
            pendingUtterance = action
        }
    }

    private fun selectVoiceByGender(voices: List<Voice>, gender: VoiceGender): Voice? {
        val keywords = if (gender == VoiceGender.FEMALE) {
            listOf("female", "woman", "-b", "-d", "-sfg", "bn-bd-x-ban", "bn-in-x-bnd")
        } else {
            listOf("male", "man", "-a", "-c", "-e", "bn-in-x-bna", "bn-in-x-bnc")
        }
        return voices.firstOrNull { voice ->
            val lower = voice.name.lowercase(Locale.US)
            keywords.any { kw -> lower.contains(kw) }
        } ?: voices.firstOrNull()
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) { }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) { }
        tts = null
        isReady = false
    }
}
