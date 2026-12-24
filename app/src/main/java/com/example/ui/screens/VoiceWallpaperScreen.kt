package com.example.ui.screens

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.ClockSettings
import com.example.model.VoiceGender
import com.example.model.WallpaperTarget
import com.example.model.WidgetClockMode
import com.example.renderer.ClockBitmapRenderer
import com.example.ui.components.GlassCard
import com.example.ui.components.LiveAnalogClock
import com.example.util.BengaliCalendar
import com.example.util.VoiceTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import kotlin.math.roundToInt

@Composable
fun VoiceWallpaperScreen(
    settings: ClockSettings,
    dialBitmap: Bitmap?,
    ttsNote: String?,
    onUpdateSettings: ((ClockSettings) -> ClockSettings) -> Unit,
    onSpeakTimeNow: () -> Unit,
    onStopSpeaking: () -> Unit,
    onApplyStaticWallpaper: (WallpaperTarget) -> Unit,
    onOpenLiveWallpaperPicker: () -> Unit,
    onPinWidget: (String) -> Unit,
    onRefreshWidgets: () -> Unit,
    onEnterAod: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isBn = settings.language == AppLanguage.BENGALI
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = if (isBn) {
        listOf("ভয়েস ঘোষণা", "ওয়ালপেপার ও লক", "উইজেট", "ডিসপ্লে ও AOD")
    } else {
        listOf("Voice", "Wallpaper", "Widgets", "AOD & Display")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label) },
                    modifier = Modifier.testTag("vw_tab_$idx")
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (selectedTab) {
                0 -> VoiceAnnouncementTab(settings, isBn, ttsNote, onUpdateSettings, onSpeakTimeNow, onStopSpeaking)
                1 -> WallpaperStudioTab(settings, dialBitmap, isBn, onUpdateSettings, onApplyStaticWallpaper, onOpenLiveWallpaperPicker)
                2 -> WidgetStudioTab(settings, isBn, onUpdateSettings, onPinWidget, onRefreshWidgets)
                3 -> DisplayAodTab(settings, isBn, onUpdateSettings, onEnterAod)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VoiceAnnouncementTab(
    settings: ClockSettings,
    isBn: Boolean,
    ttsNote: String?,
    onUpdateSettings: ((ClockSettings) -> ClockSettings) -> Unit,
    onSpeakTimeNow: () -> Unit,
    onStopSpeaking: () -> Unit,
) {
    val context = LocalContext.current
    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { }
    )
    val canScheduleExact = remember(settings.voiceEnabled) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            am.canScheduleExactAlarms()
        } else true
    }
    val samplePhrase = remember(settings.voiceLanguage, settings.is24Hour) {
        VoiceTimeFormatter.formatAnnouncement(Calendar.getInstance(), settings.voiceLanguage, settings.is24Hour)
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(Icons.Rounded.RecordVoiceOver, if (isBn) "ভয়েস সময় ঘোষণা" else "Voice Time Announcement")
        SettingSwitchRow(
            title = if (isBn) "স্বয়ংক্রিয় সময় ঘোষণা চালু" else "Auto Time Announcement",
            subtitle = if (isBn) "নির্বাচিত সময় অন্তর ঘড়ি নিজে থেকেই সময় বলে শোনাবে" else "Automatically speaks current time at chosen interval",
            checked = settings.voiceEnabled,
            onCheckedChange = { v ->
                if (v && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val granted = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!granted) notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                onUpdateSettings { it.copy(voiceEnabled = v) }
            }
        )
        if (!canScheduleExact && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Spacer(Modifier.height(6.dp))
            OutlinedButton(
                onClick = {
                    try {
                        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                            data = Uri.parse("package:${context.packageName}")
                        }
                        context.startActivity(intent)
                    } catch (_: Exception) { }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isBn) "সঠিক সময়ে ঘোষণার জন্য Exact Alarm অনুমতি দিন" else "Allow Exact Alarms for Precise Chimes")
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Text(
                text = "“$samplePhrase”",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(12.dp)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onSpeakTimeNow,
                modifier = Modifier.weight(1f).testTag("voice_test_speak_button")
            ) {
                Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isBn) "এখনই শোনান" else "Speak Now")
            }
            OutlinedButton(onClick = onStopSpeaking) {
                Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (isBn) "থামান" else "Stop")
            }
        }

        if (ttsNote != null) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                Text(ttsNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(if (isBn) "ঘোষণার বিরতি (Interval)" else "Announcement Interval", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(1, 5, 15, 30, 60).forEach { min ->
                FilterChip(
                    selected = settings.voiceIntervalMinutes == min,
                    onClick = { onUpdateSettings { it.copy(voiceIntervalMinutes = min) } },
                    label = {
                        Text(
                            if (isBn) {
                                if (min == 60) "১ ঘণ্টা" else "${BengaliCalendar.toBengaliDigits(min)} মিনিট"
                            } else {
                                if (min == 60) "1 hour" else "$min min"
                            }
                        )
                    }
                )
            }
        }
        LabeledSlider(
            label = if (isBn) "কাস্টম বিরতি: ${BengaliCalendar.toBengaliDigits(settings.voiceIntervalMinutes)} মিনিট"
            else "Custom Interval: ${settings.voiceIntervalMinutes} min",
            value = settings.voiceIntervalMinutes.toFloat(),
            range = 1f..120f,
            onValueChange = { v -> onUpdateSettings { it.copy(voiceIntervalMinutes = v.roundToInt()) } }
        )

        Spacer(Modifier.height(10.dp))
        Text(if (isBn) "ঘোষণার ভাষা ও কণ্ঠ" else "Voice Language & Gender", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppLanguage.entries.forEach { lang ->
                FilterChip(
                    selected = settings.voiceLanguage == lang,
                    onClick = { onUpdateSettings { it.copy(voiceLanguage = lang) } },
                    label = { Text(if (isBn) lang.labelBn else lang.labelEn) }
                )
            }
            VoiceGender.entries.forEach { g ->
                FilterChip(
                    selected = settings.voiceGender == g,
                    onClick = { onUpdateSettings { it.copy(voiceGender = g) } },
                    label = { Text(if (isBn) g.labelBn else g.labelEn) }
                )
            }
        }

        LabeledSlider(
            label = if (isBn) "কণ্ঠের গতি (Speed): ${String.format("%.2f", settings.voiceSpeed)}×"
            else "Speech Speed: ${String.format("%.2f", settings.voiceSpeed)}×",
            value = settings.voiceSpeed,
            range = 0.5f..1.6f,
            onValueChange = { v -> onUpdateSettings { it.copy(voiceSpeed = v) } }
        )
        LabeledSlider(
            label = if (isBn) "ভলিউম (Volume): ${(settings.voiceVolume * 100).roundToInt()}%"
            else "Volume: ${(settings.voiceVolume * 100).roundToInt()}%",
            value = settings.voiceVolume,
            range = 0.1f..1.0f,
            onValueChange = { v -> onUpdateSettings { it.copy(voiceVolume = v) } }
        )

        Spacer(Modifier.height(8.dp))
        SettingSwitchRow(
            title = if (isBn) "নির্দিষ্ট সময়সীমায় ঘোষণা" else "Active Hours Window",
            subtitle = if (isBn) "${BengaliCalendar.toBengaliDigits(settings.voiceStartHour)}:০০ – ${BengaliCalendar.toBengaliDigits(settings.voiceEndHour)}:০০"
            else "${settings.voiceStartHour}:00 – ${settings.voiceEndHour}:00",
            checked = settings.voiceSpecificWindowEnabled,
            onCheckedChange = { v -> onUpdateSettings { it.copy(voiceSpecificWindowEnabled = v) } }
        )
        if (settings.voiceSpecificWindowEnabled) {
            LabeledSlider(
                label = if (isBn) "শুরুর ঘণ্টা: ${BengaliCalendar.toBengaliDigits(settings.voiceStartHour)}:০০" else "Start Hour: ${settings.voiceStartHour}:00",
                value = settings.voiceStartHour.toFloat(),
                range = 0f..23f,
                onValueChange = { v -> onUpdateSettings { it.copy(voiceStartHour = v.roundToInt()) } }
            )
            LabeledSlider(
                label = if (isBn) "শেষের ঘণ্টা: ${BengaliCalendar.toBengaliDigits(settings.voiceEndHour)}:০০" else "End Hour: ${settings.voiceEndHour}:00",
                value = settings.voiceEndHour.toFloat(),
                range = 0f..23f,
                onValueChange = { v -> onUpdateSettings { it.copy(voiceEndHour = v.roundToInt()) } }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WallpaperStudioTab(
    settings: ClockSettings,
    dialBitmap: Bitmap?,
    isBn: Boolean,
    onUpdateSettings: ((ClockSettings) -> ClockSettings) -> Unit,
    onApplyStaticWallpaper: (WallpaperTarget) -> Unit,
    onOpenLiveWallpaperPicker: () -> Unit,
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(Icons.Rounded.Wallpaper, if (isBn) "ওয়ালপেপার প্রিভিউ (হোম ও লক স্ক্রিন)" else "Wallpaper Preview")
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(settings.bgStartColor.toInt()), Color(settings.bgEndColor.toInt()))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            dialBitmap?.let { bmp ->
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "Wallpaper backdrop",
                    contentScale = ContentScale.Crop,
                    alpha = 0.35f,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LiveAnalogClock(
                    settings = settings,
                    dialBitmap = dialBitmap,
                    modifier = Modifier.size(195.dp)
                )
                Spacer(Modifier.height(10.dp))
                val date = BengaliCalendar.getFullDate(mode = settings.banglaCalendarMode)
                Text(
                    text = "${date.weekdayBn} • ${date.banglaLine()}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(settings.bezelColor.toInt())
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(if (isBn) "কোথায় সেট করবেন?" else "Apply Target", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WallpaperTarget.entries.forEach { target ->
                FilterChip(
                    selected = settings.wallpaperTarget == target,
                    onClick = { onUpdateSettings { it.copy(wallpaperTarget = target) } },
                    label = { Text(if (isBn) target.labelBn else target.labelEn) }
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onOpenLiveWallpaperPicker,
            modifier = Modifier.fillMaxWidth().testTag("set_live_wallpaper_button")
        ) {
            Icon(Icons.Rounded.LiveTv, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (isBn) "লাইভ এনালগ ঘড়ি ওয়ালপেপার সেট করুন" else "Set Live Clock Wallpaper")
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = { onApplyStaticWallpaper(settings.wallpaperTarget) },
            modifier = Modifier.fillMaxWidth().testTag("set_static_wallpaper_button")
        ) {
            Icon(Icons.Rounded.Wallpaper, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (isBn) "স্ট্যাটিক ওয়ালপেপার হিসেবে সেট করুন" else "Set Static Wallpaper")
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
            Text(
                text = if (isBn) "লাইভ ওয়ালপেপারের মাধ্যমে আপনার ছবি, চলমান বাংলা লেখা ও বাস্তব সময়ের কাঁটা হোম ও লক স্ক্রিনে চলবে। কিছু ডিভাইস (যেমন Samsung/Xiaomi) লক স্ক্রিন কাস্টমাইজেশনে আলাদা অনুমোদন চাইতে পারে।"
                else "Live Wallpaper animates hands and moving text continuously. Some OEM launchers apply live wallpapers to Home Screen only or prompt separately for Lock Screen.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WidgetStudioTab(
    settings: ClockSettings,
    isBn: Boolean,
    onUpdateSettings: ((ClockSettings) -> ClockSettings) -> Unit,
    onPinWidget: (String) -> Unit,
    onRefreshWidgets: () -> Unit,
) {
    val context = LocalContext.current
    var preview2x2 by remember { mutableStateOf<Bitmap?>(null) }
    var preview4x2 by remember { mutableStateOf<Bitmap?>(null) }
    var preview4x4 by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(settings) {
        withContext(Dispatchers.IO) {
            preview2x2 = ClockBitmapRenderer.renderWidgetBitmap(context, 360, 360, settings, "2x2")
            preview4x2 = ClockBitmapRenderer.renderWidgetBitmap(context, 640, 320, settings, "4x2")
            preview4x4 = ClockBitmapRenderer.renderWidgetBitmap(context, 520, 520, settings, "4x4")
        }
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(Icons.Rounded.Widgets, if (isBn) "উইজেট কাস্টমাইজেশন" else "Widget Options")
        Text(if (isBn) "উইজেটের ধরন" else "Clock Mode", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WidgetClockMode.entries.forEach { mode ->
                FilterChip(
                    selected = settings.widgetClockMode == mode,
                    onClick = { onUpdateSettings { it.copy(widgetClockMode = mode) } },
                    label = { Text(if (isBn) mode.labelBn else mode.labelEn) }
                )
            }
        }
        SettingSwitchRow(
            title = if (isBn) "Transparent ব্যাকগ্রাউন্ড" else "Transparent Background",
            checked = settings.widgetTransparentBg,
            onCheckedChange = { v -> onUpdateSettings { it.copy(widgetTransparentBg = v) } }
        )
        SettingSwitchRow(
            title = if (isBn) "উইজেটে বাংলা বার ও তারিখ দেখাও" else "Show Bangla Date on Widget",
            checked = settings.widgetShowBanglaDate,
            onCheckedChange = { v -> onUpdateSettings { it.copy(widgetShowBanglaDate = v) } }
        )
        SettingSwitchRow(
            title = if (isBn) "উইজেটে নিজের ছবি ব্যবহার" else "Use Custom Photo on Widget",
            checked = settings.widgetUsePhoto,
            onCheckedChange = { v -> onUpdateSettings { it.copy(widgetUsePhoto = v) } }
        )
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onRefreshWidgets,
            modifier = Modifier.fillMaxWidth().testTag("refresh_widgets_button")
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (isBn) "সকল উইজেট আপডেট করুন" else "Refresh All Widgets")
        }
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(if (isBn) "২×২ উইজেট প্রিভিউ" else "2×2 Widget Preview", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        preview2x2?.let { bmp ->
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = "2x2 Widget preview",
                modifier = Modifier
                    .size(150.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }
        Spacer(Modifier.height(10.dp))
        Button(onClick = { onPinWidget("2x2") }, modifier = Modifier.fillMaxWidth().testTag("pin_widget_2x2")) {
            Text(if (isBn) "হোম স্ক্রিনে ২×২ উইজেট বসান" else "Add 2×2 Widget")
        }
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(if (isBn) "৪×২ উইজেট প্রিভিউ" else "4×2 Widget Preview", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        preview4x2?.let { bmp ->
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = "4x2 Widget preview",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Button(onClick = { onPinWidget("4x2") }, modifier = Modifier.fillMaxWidth().testTag("pin_widget_4x2")) {
            Text(if (isBn) "হোম স্ক্রিনে ৪×২ উইজেট বসান" else "Add 4×2 Widget")
        }
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(if (isBn) "৪×৪ উইজেট প্রিভিউ" else "4×4 Widget Preview", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        preview4x4?.let { bmp ->
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = "4x4 Widget preview",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(210.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }
        Spacer(Modifier.height(10.dp))
        Button(onClick = { onPinWidget("4x4") }, modifier = Modifier.fillMaxWidth().testTag("pin_widget_4x4")) {
            Text(if (isBn) "হোম স্ক্রিনে ৪×৪ উইজেট বসান" else "Add 4×4 Widget")
        }
    }
}

@Composable
private fun DisplayAodTab(
    settings: ClockSettings,
    isBn: Boolean,
    onUpdateSettings: ((ClockSettings) -> ClockSettings) -> Unit,
    onEnterAod: () -> Unit,
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(Icons.Rounded.Bedtime, if (isBn) "Always On Display ও নাইট মোড" else "Always On Display & Night Mode")
        Text(
            text = if (isBn) "রাতের অন্ধকারে চোখের আরাম ও OLED ব্যাটারি সাশ্রয়ের জন্য কম আলোয় ফুলস্ক্রিন ঘড়ি ব্যবহার করুন। এতে Burn-in সুরক্ষার জন্য মৃদু Pixel-Shift অ্যানিমেশন রয়েছে।"
            else "Use the ultra-dim OLED fullscreen night clock with subtle pixel-shift drift to protect displays and conserve battery.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        LabeledSlider(
            label = if (isBn) "অ্যাপ ডিসপ্লে উজ্জ্বলতা: ${if (settings.screenBrightness < 0f) "সিস্টেম" else "${(settings.screenBrightness * 100).roundToInt()}%"}"
            else "App Screen Brightness: ${if (settings.screenBrightness < 0f) "System" else "${(settings.screenBrightness * 100).roundToInt()}%"}",
            value = if (settings.screenBrightness < 0f) 0.5f else settings.screenBrightness,
            range = 0.08f..1.0f,
            onValueChange = { v -> onUpdateSettings { it.copy(screenBrightness = v) } }
        )
        if (settings.screenBrightness >= 0f) {
            OutlinedButton(
                onClick = { onUpdateSettings { it.copy(screenBrightness = -1f) } },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isBn) "সিস্টেম উজ্জ্বলতায় ফিরুন" else "Use System Brightness")
            }
        }
        Spacer(Modifier.height(8.dp))
        LabeledSlider(
            label = if (isBn) "AOD / নাইট মোড উজ্জ্বলতা: ${(settings.aodBrightness * 100).roundToInt()}%"
            else "AOD Brightness: ${(settings.aodBrightness * 100).roundToInt()}%",
            value = settings.aodBrightness,
            range = 0.08f..1.0f,
            onValueChange = { v -> onUpdateSettings { it.copy(aodBrightness = v) } }
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = onEnterAod,
            modifier = Modifier.fillMaxWidth().testTag("launch_aod_button")
        ) {
            Icon(Icons.Rounded.Bedtime, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (isBn) "নাইট / Always On Display চালু করুন" else "Open Night / AOD Mode")
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
            Text(
                text = if (isBn) "সীমাবদ্ধতা নোট: Android নিরাপত্তার কারণে সাধারণ অ্যাপ স্ক্রিন পুরোপুরি অফ রেখে Always-On চালাতে পারে না; তাই আমরা ব্যাটারি-সাশ্রয়ী OLED কালো ফুলস্ক্রিন Keep-Screen-On বিকল্প প্রদান করেছি।"
                else "Android OS limitation: Third-party apps cannot draw directly on a powered-off screen. This battery-saving OLED Keep-Screen-On mode provides a safe real-world equivalent.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
