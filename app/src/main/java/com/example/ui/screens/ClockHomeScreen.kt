package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.ClockSettings
import com.example.model.ClockThemePreset
import com.example.model.DatePosition
import com.example.model.NumeralStyle
import com.example.ui.components.GlassCard
import com.example.ui.components.LiveAnalogClock
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.NotoSerifBengaliFont
import com.example.util.BatteryStatus
import com.example.util.BengaliCalendar
import kotlinx.coroutines.delay
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClockHomeScreen(
    settings: ClockSettings,
    dialBitmap: Bitmap?,
    battery: BatteryStatus,
    onSpeakTime: () -> Unit,
    onOpenCustomize: () -> Unit,
    onOpenTools: () -> Unit,
    onOpenVoiceWallpaper: () -> Unit,
    onEnterAod: () -> Unit,
    onApplyPreset: (ClockThemePreset) -> Unit,
    onToggleLanguage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isBn = settings.language == AppLanguage.BENGALI
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val calendar = remember(nowMillis) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }
    }
    val fullDate = remember(calendar.get(Calendar.DAY_OF_YEAR), calendar.get(Calendar.YEAR), settings.banglaCalendarMode) {
        BengaliCalendar.getFullDate(calendar, settings.banglaCalendarMode)
    }
    val useBnDigits = settings.numeralStyle != NumeralStyle.ENGLISH
    val digitalTime = BengaliCalendar.formatDigitalTime(
        calendar = calendar,
        is24Hour = settings.is24Hour,
        useBengaliDigits = useBnDigits,
        includeSeconds = true
    )

    val bgBrush = Brush.verticalGradient(
        listOf(Color(settings.bgStartColor.toInt()), Color(settings.bgEndColor.toInt()))
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        val isWide = maxWidth >= 700.dp
        val scrollState = rememberScrollState()

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1.1f)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LiveAnalogClock(
                        settings = settings,
                        dialBitmap = dialBitmap,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 420.dp)
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(0.9f)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HomeHeaderRow(settings, battery, onSpeakTime, onToggleLanguage)
                    DigitalAndDateBlock(settings, digitalTime, fullDate, isBn)
                    QuickActionsRow(isBn, onSpeakTime, onEnterAod, onOpenCustomize, onOpenTools, onOpenVoiceWallpaper)
                    ThemePresetStrip(settings, onApplyPreset)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HomeHeaderRow(settings, battery, onSpeakTime, onToggleLanguage)

                Spacer(Modifier.height(10.dp))

                if (settings.showDate && settings.datePosition == DatePosition.ABOVE_CLOCK) {
                    DateSummaryCard(settings, fullDate)
                    Spacer(Modifier.height(12.dp))
                }

                // Hero Live Analog Clock Centerpiece
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Subtle radial accent halo behind clock
                    Box(
                        modifier = Modifier
                            .size(310.dp)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        Color(settings.bezelColor.toInt()).copy(alpha = 0.16f),
                                        Color.Transparent
                                    )
                                ),
                                shape = CircleShape
                            )
                    )
                    LiveAnalogClock(
                        settings = settings,
                        dialBitmap = dialBitmap,
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .widthIn(max = 360.dp)
                            .testTag("main_analog_clock")
                    )
                }

                Spacer(Modifier.height(12.dp))

                DigitalAndDateBlock(settings, digitalTime, fullDate, isBn)

                Spacer(Modifier.height(14.dp))

                QuickActionsRow(isBn, onSpeakTime, onEnterAod, onOpenCustomize, onOpenTools, onOpenVoiceWallpaper)

                Spacer(Modifier.height(16.dp))

                ThemePresetStrip(settings, onApplyPreset)

                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun HomeHeaderRow(
    settings: ClockSettings,
    battery: BatteryStatus,
    onSpeakTime: () -> Unit,
    onToggleLanguage: () -> Unit,
) {
    val isBn = settings.language == AppLanguage.BENGALI
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isBn) "বাংলা ঘড়ি" else "Smart Analog Clock",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isBn) "Smart Analog Clock" else "বাংলা ঘড়ি",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (settings.showBatteryIndicator) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                            contentDescription = "Battery",
                            tint = if (battery.percentage <= 20) MaterialTheme.colorScheme.error else Color(0xFF34D399),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isBn) "${BengaliCalendar.toBengaliDigits(battery.percentage)}%" else "${battery.percentage}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Surface(
                onClick = onToggleLanguage,
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.testTag("toggle_language_chip")
            ) {
                Text(
                    text = if (isBn) "বাং/EN" else "EN/বাং",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }

            FilledTonalIconButton(
                onClick = onSpeakTime,
                modifier = Modifier.testTag("home_speak_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.VolumeUp,
                    contentDescription = if (isBn) "সময় বলুন" else "Speak Time"
                )
            }
        }
    }
}

@Composable
private fun DigitalAndDateBlock(
    settings: ClockSettings,
    digitalTime: String,
    fullDate: com.example.util.FullCalendarDate,
    isBn: Boolean,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (settings.showDigitalReadout) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp, Color(settings.bezelColor.toInt()).copy(alpha = 0.4f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = Color(settings.bezelColor.toInt()),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = digitalTime,
                        fontFamily = if (settings.numeralStyle == NumeralStyle.ENGLISH) JetBrainsMonoFont else MaterialTheme.typography.titleLarge.fontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        if (settings.showDate && settings.datePosition == DatePosition.BELOW_CLOCK) {
            DateSummaryCard(settings, fullDate)
        }
    }
}

@Composable
private fun DateSummaryCard(
    settings: ClockSettings,
    fullDate: com.example.util.FullCalendarDate,
) {
    val lines = fullDate.formatCompact(
        useBengali = settings.numeralStyle != NumeralStyle.ENGLISH,
        showWeekday = settings.showWeekday,
        showBangla = settings.showBanglaDate,
        showEnglish = settings.showEnglishDate,
        showHijri = settings.showHijriDate,
        format = settings.dateFormat
    )
    if (lines.isEmpty()) return

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        contentPadding = 16.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = lines.first(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
            }
            lines.drop(1).forEachIndexed { idx, line ->
                Text(
                    text = line,
                    fontFamily = if (idx == 0) NotoSerifBengaliFont else MaterialTheme.typography.bodyMedium.fontFamily,
                    fontSize = if (idx == 0) 17.sp else 14.sp,
                    fontWeight = if (idx == 0) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (idx == 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickActionsRow(
    isBn: Boolean,
    onSpeakTime: () -> Unit,
    onEnterAod: () -> Unit,
    onOpenCustomize: () -> Unit,
    onOpenTools: () -> Unit,
    onOpenVoiceWallpaper: () -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        AssistChip(
            onClick = onSpeakTime,
            label = { Text(if (isBn) "সময় শোনো" else "Speak Time") },
            leadingIcon = { Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp)) },
            colors = AssistChipDefaults.assistChipColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
            ),
            modifier = Modifier.testTag("quick_speak_chip")
        )
        AssistChip(
            onClick = onEnterAod,
            label = { Text(if (isBn) "নাইট / AOD" else "Night / AOD") },
            leadingIcon = { Icon(Icons.Rounded.Bedtime, contentDescription = null, modifier = Modifier.size(18.dp)) },
            colors = AssistChipDefaults.assistChipColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
            ),
            modifier = Modifier.testTag("quick_aod_chip")
        )
        AssistChip(
            onClick = onOpenCustomize,
            label = { Text(if (isBn) "ডিজাইন" else "Customize") },
            leadingIcon = { Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(18.dp)) },
            colors = AssistChipDefaults.assistChipColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
            ),
            modifier = Modifier.testTag("quick_customize_chip")
        )
        AssistChip(
            onClick = onOpenTools,
            label = { Text(if (isBn) "বালু ঘড়ি" else "Sand Timer") },
            leadingIcon = { Icon(Icons.Rounded.HourglassBottom, contentDescription = null, modifier = Modifier.size(18.dp)) },
            colors = AssistChipDefaults.assistChipColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
            ),
            modifier = Modifier.testTag("quick_sand_chip")
        )
        AssistChip(
            onClick = onOpenVoiceWallpaper,
            label = { Text(if (isBn) "ওয়ালপেপার" else "Wallpaper") },
            leadingIcon = { Icon(Icons.Rounded.Wallpaper, contentDescription = null, modifier = Modifier.size(18.dp)) },
            colors = AssistChipDefaults.assistChipColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
            ),
            modifier = Modifier.testTag("quick_wallpaper_chip")
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ThemePresetStrip(
    settings: ClockSettings,
    onApplyPreset: (ClockThemePreset) -> Unit,
) {
    val isBn = settings.language == AppLanguage.BENGALI
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = if (isBn) "জনপ্রিয় থিমসমূহ" else "Curated Clock Themes",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ClockThemePreset.entries.forEach { preset ->
                val selected = settings.activeThemeId == preset.id
                Surface(
                    onClick = { onApplyPreset(preset) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                    border = androidx.compose.foundation.BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(Color(preset.dialColor.toInt()))
                                .padding(3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(Color(preset.bezelColor.toInt()))
                            )
                        }
                        Text(
                            text = if (isBn) preset.labelBn else preset.labelEn,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
