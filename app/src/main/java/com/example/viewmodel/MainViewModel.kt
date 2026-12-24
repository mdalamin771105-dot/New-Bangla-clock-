package com.example.viewmodel

import android.app.Application
import android.app.WallpaperManager
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ClockPreferencesRepository
import com.example.model.AlarmItem
import com.example.model.ClockSettings
import com.example.model.ClockThemePreset
import com.example.model.DialPhotoSource
import com.example.model.SavedDesign
import com.example.model.WallpaperTarget
import com.example.receiver.AlarmScheduler
import com.example.renderer.ClockBitmapRenderer
import com.example.util.BatteryHelper
import com.example.util.BatteryStatus
import com.example.util.PhotoStorage
import com.example.util.VoiceSpeaker
import com.example.wallpaper.ClockWallpaperService
import com.example.widget.ClockWidget2x2Provider
import com.example.widget.ClockWidget4x2Provider
import com.example.widget.ClockWidget4x4Provider
import com.example.widget.ClockWidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext: Context = application.applicationContext
    private val repo = ClockPreferencesRepository(appContext)
    private val voiceSpeaker = VoiceSpeaker(appContext) { ready, note ->
        _ttsReady.value = ready
        _ttsNote.value = note
    }

    private val _settings = MutableStateFlow(ClockSettings())
    val settings: StateFlow<ClockSettings> = _settings.asStateFlow()

    private val _savedDesigns = MutableStateFlow<List<SavedDesign>>(emptyList())
    val savedDesigns: StateFlow<List<SavedDesign>> = _savedDesigns.asStateFlow()

    private val _alarms = MutableStateFlow<List<AlarmItem>>(emptyList())
    val alarms: StateFlow<List<AlarmItem>> = _alarms.asStateFlow()

    private val _dialBitmap = MutableStateFlow<Bitmap?>(null)
    val dialBitmap: StateFlow<Bitmap?> = _dialBitmap.asStateFlow()

    private val _batteryStatus = MutableStateFlow(BatteryHelper.getBatteryStatus(appContext))
    val batteryStatus: StateFlow<BatteryStatus> = _batteryStatus.asStateFlow()

    private val _ttsReady = MutableStateFlow(false)
    val ttsReady: StateFlow<Boolean> = _ttsReady.asStateFlow()

    private val _ttsNote = MutableStateFlow<String?>(null)
    val ttsNote: StateFlow<String?> = _ttsNote.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private var lastPhotoKey: String = ""

    init {
        viewModelScope.launch {
            repo.settingsFlow.collectLatest { loaded ->
                _settings.value = loaded
                reloadDialPhotoIfNeeded(loaded)
            }
        }
        viewModelScope.launch {
            repo.savedDesignsFlow.collectLatest { _savedDesigns.value = it }
        }
        viewModelScope.launch {
            repo.alarmsFlow.collectLatest { _alarms.value = it }
        }
        viewModelScope.launch {
            while (true) {
                _batteryStatus.value = BatteryHelper.getBatteryStatus(appContext)
                delay(15_000L)
            }
        }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    private fun postMessage(msg: String) {
        _statusBanner.value = msg
    }

    fun updateSettings(transform: (ClockSettings) -> ClockSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        reloadDialPhotoIfNeeded(next)
        viewModelScope.launch {
            repo.replaceSettings(next)
            if (next.voiceEnabled) {
                AlarmScheduler.scheduleNextVoiceAnnouncement(appContext, next)
            } else {
                AlarmScheduler.cancelVoiceAnnouncement(appContext)
            }
        }
    }

    fun applyThemePreset(preset: ClockThemePreset) {
        updateSettings { it.applyPreset(preset) }
        postMessage("${preset.labelBn} থিম প্রয়োগ হয়েছে")
    }

    fun resetToDefault() {
        updateSettings { ClockSettings(language = it.language) }
        postMessage("ডিফল্ট ডিজাইন ফিরিয়ে আনা হয়েছে")
    }

    private fun reloadDialPhotoIfNeeded(s: ClockSettings) {
        val key = "${s.photoSource.name}|${s.customPhotoPath}|${s.photoBrightness}|${s.photoBlurDp}|${s.photoAlpha}"
        if (key == lastPhotoKey) return
        lastPhotoKey = key
        viewModelScope.launch(Dispatchers.IO) {
            val bmp = ClockBitmapRenderer.prepareDialBitmap(appContext, s, maxSize = 800)
            _dialBitmap.value = bmp
        }
    }

    fun onPhotoPicked(uri: Uri) {
        viewModelScope.launch {
            val path = PhotoStorage.savePickedPhoto(appContext, uri)
            if (path != null) {
                lastPhotoKey = ""
                updateSettings {
                    it.copy(
                        photoSource = DialPhotoSource.CUSTOM_GALLERY,
                        customPhotoPath = path,
                        photoAlpha = if (it.photoAlpha < 0.2f) 0.72f else it.photoAlpha
                    )
                }
                postMessage("ছবি সফলভাবে ঘড়ির ডায়ালে যুক্ত হয়েছে")
            } else {
                postMessage("ছবিটি লোড করা যায়নি, অনুগ্রহ করে অন্য ছবি নির্বাচন করুন")
            }
        }
    }

    fun clearCustomPhoto() {
        PhotoStorage.deleteCustomPhoto(appContext)
        lastPhotoKey = ""
        updateSettings {
            it.copy(photoSource = DialPhotoSource.NONE, customPhotoPath = null)
        }
        postMessage("ডায়ালের ছবি সরানো হয়েছে")
    }

    // Voice Announcement Actions
    fun speakTimeNow() {
        voiceSpeaker.speakCurrentTime(_settings.value) { spoken ->
            postMessage("ঘোষণা: $spoken")
        }
    }

    fun stopSpeaking() {
        voiceSpeaker.stop()
    }

    // Saved Designs / Favorites
    fun saveCurrentDesign(name: String) {
        val trimmed = name.trim().ifEmpty { "কাস্টম ডিজাইন #${_savedDesigns.value.size + 1}" }
        val newItem = SavedDesign(
            id = UUID.randomUUID().toString(),
            name = trimmed,
            isFavorite = false,
            savedAtMillis = System.currentTimeMillis(),
            settingsJson = _settings.value.toJson().toString(),
        )
        val updated = listOf(newItem) + _savedDesigns.value
        _savedDesigns.value = updated
        viewModelScope.launch { repo.saveDesigns(updated) }
        postMessage("\"$trimmed\" সংরক্ষিত হয়েছে")
    }

    fun toggleFavoriteDesign(id: String) {
        val updated = _savedDesigns.value.map {
            if (it.id == id) it.copy(isFavorite = !it.isFavorite) else it
        }
        _savedDesigns.value = updated
        viewModelScope.launch { repo.saveDesigns(updated) }
    }

    fun restoreDesign(design: SavedDesign) {
        val restored = ClockSettings.fromJson(design.settingsJson)
        lastPhotoKey = ""
        updateSettings { restored }
        postMessage("\"${design.name}\" পুনরুদ্ধার হয়েছে")
    }

    fun deleteDesign(id: String) {
        val updated = _savedDesigns.value.filterNot { it.id == id }
        _savedDesigns.value = updated
        viewModelScope.launch { repo.saveDesigns(updated) }
        postMessage("ডিজাইন মুছে ফেলা হয়েছে")
    }

    // Alarm CRUD
    fun addOrUpdateAlarm(alarm: AlarmItem) {
        val existing = _alarms.value.toMutableList()
        val idx = existing.indexOfFirst { it.id == alarm.id }
        if (idx >= 0) existing[idx] = alarm else existing.add(alarm)
        val sorted = existing.sortedWith(compareBy({ it.hour }, { it.minute }))
        _alarms.value = sorted
        viewModelScope.launch { repo.saveAlarms(sorted) }
        if (alarm.isEnabled) {
            AlarmScheduler.scheduleAlarm(appContext, alarm)
            postMessage("অ্যালার্ম সেট হয়েছে (%02d:%02d)".format(alarm.hour, alarm.minute))
        } else {
            AlarmScheduler.cancelAlarm(appContext, alarm.id)
        }
    }

    fun toggleAlarm(alarmId: Int, enabled: Boolean) {
        val updated = _alarms.value.map {
            if (it.id == alarmId) it.copy(isEnabled = enabled) else it
        }
        _alarms.value = updated
        viewModelScope.launch { repo.saveAlarms(updated) }
        updated.firstOrNull { it.id == alarmId }?.let { alarm ->
            if (enabled) {
                AlarmScheduler.scheduleAlarm(appContext, alarm)
            } else {
                AlarmScheduler.cancelAlarm(appContext, alarmId)
            }
        }
    }

    fun deleteAlarm(alarmId: Int) {
        AlarmScheduler.cancelAlarm(appContext, alarmId)
        val updated = _alarms.value.filterNot { it.id == alarmId }
        _alarms.value = updated
        viewModelScope.launch { repo.saveAlarms(updated) }
        postMessage("অ্যালার্ম মুছে ফেলা হয়েছে")
    }

    // Wallpaper Actions
    fun applyStaticWallpaper(target: WallpaperTarget) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val dm = appContext.resources.displayMetrics
                val w = dm.widthPixels.coerceAtLeast(1080)
                val h = dm.heightPixels.coerceAtLeast(2200)
                val bmp = ClockBitmapRenderer.renderWallpaperBitmap(
                    context = appContext,
                    width = w,
                    height = h,
                    settings = _settings.value
                )
                val wm = WallpaperManager.getInstance(appContext)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    val flags = when (target) {
                        WallpaperTarget.HOME_ONLY -> WallpaperManager.FLAG_SYSTEM
                        WallpaperTarget.LOCK_ONLY -> WallpaperManager.FLAG_LOCK
                        WallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                    }
                    wm.setBitmap(bmp, null, true, flags)
                } else {
                    wm.setBitmap(bmp)
                }
                bmp.recycle()
                withContext(Dispatchers.Main) {
                    postMessage("ওয়ালপেপার সফলভাবে সেট হয়েছে (${target.labelBn})")
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    postMessage("ওয়ালপেপার সেট করা যায়নি: ${e.localizedMessage ?: "ডিভাইস সীমাবদ্ধতা"}")
                }
            }
        }
    }

    fun openLiveWallpaperPicker(activityContext: Context) {
        try {
            val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                putExtra(
                    WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    ComponentName(appContext, ClockWallpaperService::class.java)
                )
            }
            activityContext.startActivity(intent)
        } catch (_: Exception) {
            try {
                activityContext.startActivity(Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER))
            } catch (_: Exception) {
                Toast.makeText(activityContext, "এই ডিভাইসে লাইভ ওয়ালপেপার পিকার পাওয়া যায়নি", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun requestPinWidget(gridType: String) {
        val manager = AppWidgetManager.getInstance(appContext)
        val cls = when (gridType) {
            "2x2" -> ClockWidget2x2Provider::class.java
            "4x2" -> ClockWidget4x2Provider::class.java
            else -> ClockWidget4x4Provider::class.java
        }
        val provider = ComponentName(appContext, cls)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager.isRequestPinAppWidgetSupported) {
            try {
                manager.requestPinAppWidget(provider, null, null)
                postMessage("$gridType উইজেট হোম স্ক্রিনে পিন করতে অনুমোদন দিন")
            } catch (_: Exception) {
                postMessage("হোম স্ক্রিনে দীর্ঘক্ষণ চেপে ধরে \"বাংলা ঘড়ি\" উইজেট যুক্ত করুন")
            }
        } else {
            postMessage("হোম স্ক্রিনে দীর্ঘক্ষণ চেপে ধরে \"বাংলা ঘড়ি ($gridType)\" উইজেট যুক্ত করুন")
        }
    }

    fun refreshAllWidgets() {
        ClockWidgetUpdater.updateAllWidgets(appContext)
        postMessage("সকল উইজেট আপডেট করা হয়েছে")
    }

    override fun onCleared() {
        super.onCleared()
        voiceSpeaker.shutdown()
    }
}
