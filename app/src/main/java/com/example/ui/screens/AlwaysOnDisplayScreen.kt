package com.example.ui.screens

import android.app.Activity
import android.graphics.Bitmap
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ClockSettings
import com.example.model.ClockThemePreset
import com.example.ui.components.LiveAnalogClock
import com.example.ui.theme.HindSiliguriFont
import com.example.util.BatteryStatus
import com.example.util.BengaliCalendar
import kotlinx.coroutines.delay
import java.util.Calendar

/**
 * Fullscreen Always-On / Night Mode clock with ultra-low OLED black background,
 * subtle burn-in pixel drift, live brightness slider, battery readout, and keep-screen-on flag.
 */
@Composable
fun AlwaysOnDisplayScreen(
    settings: ClockSettings,
    dialBitmap: Bitmap?,
    battery: BatteryStatus,
    onBrightnessChange: (Float) -> Unit,
    onExit: () -> Unit,
) {
    BackHandler { onExit() }

    val view = LocalView.current
    var showControls by remember { mutableStateOf(true) }
    var brightness by remember { mutableFloatStateOf(settings.aodBrightness.coerceIn(0.08f, 1.0f)) }
    var driftStep by remember { mutableIntStateOf(0) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Keep screen on & apply user-selected night brightness while in AOD mode
    DisposableEffect(Unit) {
        val window = (view.context as? Activity)?.window
        val previousBrightness = window?.attributes?.screenBrightness ?: -1f
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            window?.attributes = window?.attributes?.apply {
                screenBrightness = previousBrightness
            }
        }
    }

    LaunchedEffect(brightness) {
        val window = (view.context as? Activity)?.window
        window?.attributes = window?.attributes?.apply {
            screenBrightness = brightness.coerceIn(0.05f, 1f)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            driftStep = (driftStep + 1) % 60
            delay(1000L)
        }
    }

    // Subtle pixel shift every minute to protect OLED displays
    val driftOffsets = remember {
        listOf(0 to 0, 8 to 6, -6 to 10, -10 to -4, 6 to -8, 4 to 4)
    }
    val (dx, dy) = driftOffsets[(driftStep / 10) % driftOffsets.size]

    val aodClockSettings = remember(settings) {
        settings.applyPreset(ClockThemePreset.OBSIDIAN_NIGHT).copy(
            smoothSecondHand = false,
            showSecondHand = false,
            showShadow = false,
            marqueeEnabled = settings.marqueeEnabled,
            marqueeText = settings.marqueeText,
            marqueeIsMoving = false,
            photoSource = settings.photoSource,
            photoAlpha = 0.12f,
        )
    }

    val cal = remember(nowMillis) { Calendar.getInstance().apply { timeInMillis = nowMillis } }
    val date = remember(cal.get(Calendar.DAY_OF_YEAR), settings.banglaCalendarMode) {
        BengaliCalendar.getFullDate(cal, settings.banglaCalendarMode)
    }
    val digital = BengaliCalendar.formatDigitalTime(cal, settings.is24Hour, useBengaliDigits = true, includeSeconds = false)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { showControls = !showControls }
            .testTag("aod_fullscreen_container"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .offset(x = dx.dp, y = dy.dp)
                .alpha(brightness.coerceIn(0.32f, 1f))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            LiveAnalogClock(
                settings = aodClockSettings,
                dialBitmap = dialBitmap,
                showSecondHand = false,
                animateLive = true,
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .widthIn(max = 310.dp)
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = digital,
                fontFamily = HindSiliguriFont,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF59E0B)
            )
            Text(
                text = "${date.weekdayBn} • ${date.banglaShortLine()}",
                fontFamily = HindSiliguriFont,
                fontSize = 16.sp,
                color = Color(0xFFFDE68A).copy(alpha = 0.85f)
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Rounded.BatteryStd, contentDescription = "Battery", tint = Color(0xFF9CA3AF), modifier = Modifier.size(16.dp))
                Text(
                    text = "${BengaliCalendar.toBengaliDigits(battery.percentage)}%",
                    fontFamily = HindSiliguriFont,
                    fontSize = 13.sp,
                    color = Color(0xFF9CA3AF)
                )
            }
        }

        if (showControls) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 42.dp, end = 16.dp),
                shape = RoundedCornerShape(50),
                color = Color(0xFF1F2937).copy(alpha = 0.82f)
            ) {
                IconButton(onClick = onExit, modifier = Modifier.testTag("aod_close_button")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Exit AOD", tint = Color.White)
                }
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 40.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF111827).copy(alpha = 0.86f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.BrightnessLow, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(18.dp))
                        Text(
                            text = "নাইট / AOD উজ্জ্বলতা: ${(brightness * 100).toInt()}%",
                            fontFamily = HindSiliguriFont,
                            color = Color.White,
                            fontSize = 13.sp
                        )
                    }
                    Slider(
                        value = brightness,
                        onValueChange = {
                            brightness = it
                            onBrightnessChange(it)
                        },
                        valueRange = 0.08f..1.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFFF59E0B),
                            activeTrackColor = Color(0xFFF59E0B)
                        )
                    )
                    Text(
                        text = "স্ক্রিনে ট্যাপ করে কন্ট্রোল লুকান/দেখান। Android OS সীমাবদ্ধতার কারণে সত্যিকারের Screen-Off AOD শুধু নির্মাতার সমর্থিত ডিভাইসেই পাওয়া যায়।",
                        fontFamily = HindSiliguriFont,
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
