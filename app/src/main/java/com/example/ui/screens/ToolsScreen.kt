package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.model.AlarmItem
import com.example.model.AppLanguage
import com.example.model.ClockSettings
import com.example.model.DefaultWorldClockCities
import com.example.ui.components.GlassCard
import com.example.ui.components.LiveAnalogClock
import com.example.ui.theme.JetBrainsMonoFont
import com.example.util.BatteryStatus
import com.example.util.BengaliCalendar
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.TimeZone

@Composable
fun ToolsScreen(
    settings: ClockSettings,
    dialBitmap: Bitmap?,
    battery: BatteryStatus,
    alarms: List<AlarmItem>,
    onAddAlarm: (AlarmItem) -> Unit,
    onToggleAlarm: (Int, Boolean) -> Unit,
    onDeleteAlarm: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isBn = settings.language == AppLanguage.BENGALI
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = if (isBn) {
        listOf("বালু ঘড়ি", "কাউন্টডাউন", "স্টপওয়াচ", "অ্যালার্ম", "বিশ্ব সময়", "ডিজিটাল")
    } else {
        listOf("Sand Timer", "Countdown", "Stopwatch", "Alarms", "World Clock", "Digital")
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
                    modifier = Modifier.testTag("tools_tab_$idx")
                )
            }
        }

        when (selectedTab) {
            0 -> SandTimerTab(isBn)
            1 -> CountdownTimerTab(isBn)
            2 -> StopwatchTab(isBn)
            3 -> AlarmsTab(isBn, alarms, onAddAlarm, onToggleAlarm, onDeleteAlarm)
            4 -> WorldClockTab(settings, dialBitmap, isBn)
            5 -> DigitalClockTab(settings, battery, isBn)
        }
    }
}

private fun pulseVibrate(context: Context) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator.vibrate(VibrationEffect.createOneShot(450, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            val v = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(450, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(450)
            }
        }
    } catch (_: Exception) { }
}

@Composable
private fun SandTimerTab(isBn: Boolean) {
    val context = LocalContext.current
    val totalMs = 60_000L // 1-minute Sand Timer
    var remainingMs by remember { mutableLongStateOf(totalMs) }
    var running by remember { mutableStateOf(false) }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        var last = System.currentTimeMillis()
        while (running && remainingMs > 0L) {
            delay(40L)
            val now = System.currentTimeMillis()
            val dt = now - last
            last = now
            remainingMs = (remainingMs - dt).coerceAtLeast(0L)
        }
        if (remainingMs == 0L && running) {
            running = false
            pulseVibrate(context)
        }
    }

    val progress = 1f - (remainingMs.toFloat() / totalMs.toFloat())
    val secsLeft = ((remainingMs + 999L) / 1000L).toInt().coerceIn(0, 60)
    val goldColor = MaterialTheme.colorScheme.primary
    val frameColor = MaterialTheme.colorScheme.outline

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (isBn) "১ মিনিটের বালু ঘড়ি" else "1-Minute Sand Timer",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 24.dp) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Canvas(modifier = Modifier.size(width = 190.dp, height = 270.dp)) {
                    val w = size.width
                    val h = size.height
                    val cx = w / 2f
                    val topY = 18f
                    val botY = h - 18f
                    val midY = h / 2f
                    val neck = 10f
                    val halfW = w * 0.42f

                    // Upper sand fill
                    val topRemainingRatio = (1f - progress).coerceIn(0f, 1f)
                    if (topRemainingRatio > 0.01f) {
                        val sandTopY = midY - (midY - topY - 18f) * topRemainingRatio
                        val sandHalfW = halfW * (0.12f + 0.85f * topRemainingRatio)
                        val upperPath = Path().apply {
                            moveTo(cx - sandHalfW, sandTopY)
                            lineTo(cx + sandHalfW, sandTopY)
                            lineTo(cx + neck, midY)
                            lineTo(cx - neck, midY)
                            close()
                        }
                        drawPath(upperPath, Brush.verticalGradient(listOf(goldColor.copy(alpha = 0.9f), goldColor)))
                    }

                    // Falling sand stream
                    if (running && remainingMs > 0L) {
                        drawLine(
                            color = goldColor,
                            start = Offset(cx, midY),
                            end = Offset(cx, botY - (botY - midY - 20f) * progress),
                            strokeWidth = 5f,
                            cap = StrokeCap.Round
                        )
                        val ripple = ((System.currentTimeMillis() / 90L) % 6).toFloat()
                        for (i in 0..4) {
                            val py = midY + ((botY - midY) * ((i + ripple / 6f) / 5f))
                            drawCircle(goldColor.copy(alpha = 0.8f), 3.5f, Offset(cx + (if (i % 2 == 0) 2f else -2f), py))
                        }
                    }

                    // Lower sand pile
                    if (progress > 0.01f) {
                        val pileH = (botY - midY - 16f) * progress
                        val pileTopY = botY - pileH
                        val lowerPath = Path().apply {
                            moveTo(cx - halfW * 0.94f, botY - 4f)
                            quadraticTo(cx, pileTopY - 12f, cx + halfW * 0.94f, botY - 4f)
                            close()
                        }
                        drawPath(lowerPath, Brush.verticalGradient(listOf(goldColor.copy(alpha = 0.95f), goldColor.copy(alpha = 0.72f))))
                    }

                    // Glass outline
                    val glassPath = Path().apply {
                        moveTo(cx - halfW, topY)
                        lineTo(cx + halfW, topY)
                        quadraticTo(cx + halfW * 0.95f, midY - 45f, cx + neck, midY)
                        quadraticTo(cx + halfW * 0.95f, midY + 45f, cx + halfW, botY)
                        lineTo(cx - halfW, botY)
                        quadraticTo(cx - halfW * 0.95f, midY + 45f, cx - neck, midY)
                        quadraticTo(cx - halfW * 0.95f, midY - 45f, cx - halfW, topY)
                        close()
                    }
                    drawPath(glassPath, color = frameColor.copy(alpha = 0.85f), style = Stroke(width = 6f))
                    // Wooden/Brass caps
                    drawLine(goldColor, Offset(cx - halfW - 14f, topY), Offset(cx + halfW + 14f, topY), strokeWidth = 14f, cap = StrokeCap.Round)
                    drawLine(goldColor, Offset(cx - halfW - 14f, botY), Offset(cx + halfW + 14f, botY), strokeWidth = 14f, cap = StrokeCap.Round)
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    text = if (isBn) "${BengaliCalendar.toBengaliDigits(secsLeft)} সেকেন্ড" else "$secsLeft sec",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (remainingMs == 0L) {
                    Text(
                        text = if (isBn) "সময় শেষ!" else "Time's up!",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = {
                    if (remainingMs == 0L) remainingMs = totalMs
                    running = !running
                },
                modifier = Modifier.testTag("sand_timer_toggle_button")
            ) {
                Icon(if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(if (running) (if (isBn) "বিরতি" else "Pause") else (if (isBn) "শুরু করুন" else "Start"))
            }
            OutlinedButton(
                onClick = {
                    running = false
                    remainingMs = totalMs
                },
                modifier = Modifier.testTag("sand_timer_reset_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(if (isBn) "রিসেট" else "Reset")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CountdownTimerTab(isBn: Boolean) {
    val context = LocalContext.current
    var selectedSeconds by remember { mutableIntStateOf(60) }
    var remainingMs by remember { mutableLongStateOf(60_000L) }
    var running by remember { mutableStateOf(false) }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        var last = System.currentTimeMillis()
        while (running && remainingMs > 0L) {
            delay(50L)
            val now = System.currentTimeMillis()
            val dt = now - last
            last = now
            remainingMs = (remainingMs - dt).coerceAtLeast(0L)
        }
        if (remainingMs == 0L && running) {
            running = false
            pulseVibrate(context)
        }
    }

    val totalMs = (selectedSeconds * 1000L).coerceAtLeast(1000L)
    val sweep = (remainingMs.toFloat() / totalMs.toFloat()) * 360f
    val secsTotal = ((remainingMs + 999L) / 1000L).toInt()
    val min = secsTotal / 60
    val sec = secsTotal % 60
    val formatted = "%02d:%02d".format(min, sec)

    val ringColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(30 to "৩০ সে.", 60 to "১ মি.", 180 to "৩ মি.", 300 to "৫ মি.", 600 to "১০ মি.").forEach { (secVal, labelBn) ->
                FilterChip(
                    selected = selectedSeconds == secVal,
                    onClick = {
                        running = false
                        selectedSeconds = secVal
                        remainingMs = secVal * 1000L
                    },
                    label = { Text(if (isBn) labelBn else if (secVal < 60) "${secVal}s" else "${secVal / 60}m") }
                )
            }
        }

        Box(modifier = Modifier.size(230.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isBn) BengaliCalendar.toBengaliDigits(formatted) else formatted,
                    fontFamily = JetBrainsMonoFont,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold
                )
                if (remainingMs == 0L) {
                    Text(
                        text = if (isBn) "সম্পন্ন!" else "Done!",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = {
                    if (remainingMs == 0L) remainingMs = selectedSeconds * 1000L
                    running = !running
                },
                modifier = Modifier.testTag("countdown_toggle_button")
            ) {
                Icon(if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(if (running) (if (isBn) "বিরতি" else "Pause") else (if (isBn) "শুরু" else "Start"))
            }
            OutlinedButton(
                onClick = {
                    running = false
                    remainingMs = selectedSeconds * 1000L
                }
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(if (isBn) "রিসেট" else "Reset")
            }
        }
    }
}

@Composable
private fun StopwatchTab(isBn: Boolean) {
    var elapsedMs by remember { mutableLongStateOf(0L) }
    var running by remember { mutableStateOf(false) }
    val laps = remember { mutableStateListOf<Long>() }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        var last = System.currentTimeMillis()
        while (running) {
            delay(33L)
            val now = System.currentTimeMillis()
            elapsedMs += (now - last)
            last = now
        }
    }

    fun formatMs(ms: Long): String {
        val totalSec = ms / 1000L
        val m = totalSec / 60L
        val s = totalSec % 60L
        val cs = (ms % 1000L) / 10L
        return "%02d:%02d.%02d".format(m, s, cs)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 28.dp) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                Spacer(Modifier.height(8.dp))
                val formatted = formatMs(elapsedMs)
                Text(
                    text = if (isBn) BengaliCalendar.toBengaliDigits(formatted) else formatted,
                    fontFamily = JetBrainsMonoFont,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { running = !running },
                modifier = Modifier.testTag("stopwatch_toggle_button")
            ) {
                Icon(if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(if (running) (if (isBn) "বিরতি" else "Pause") else (if (isBn) "শুরু" else "Start"))
            }
            FilledTonalButton(
                onClick = { if (elapsedMs > 0L) laps.add(0, elapsedMs) },
                enabled = elapsedMs > 0L
            ) {
                Icon(Icons.Rounded.Flag, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(if (isBn) "ল্যাপ" else "Lap")
            }
            OutlinedButton(
                onClick = {
                    running = false
                    elapsedMs = 0L
                    laps.clear()
                }
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(if (isBn) "রিসেট" else "Reset")
            }
        }

        if (laps.isNotEmpty()) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                laps.forEachIndexed { idx, lapTime ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isBn) "ল্যাপ ${BengaliCalendar.toBengaliDigits(laps.size - idx)}" else "Lap ${laps.size - idx}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (isBn) BengaliCalendar.toBengaliDigits(formatMs(lapTime)) else formatMs(lapTime),
                            fontFamily = JetBrainsMonoFont,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AlarmsTab(
    isBn: Boolean,
    alarms: List<AlarmItem>,
    onAddAlarm: (AlarmItem) -> Unit,
    onToggleAlarm: (Int, Boolean) -> Unit,
    onDeleteAlarm: (Int) -> Unit,
) {
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }
    var editingAlarmId by remember { mutableStateOf<Int?>(null) }
    var alarmLabel by remember { mutableStateOf("") }
    var alarmVibrate by remember { mutableStateOf(true) }
    var alarmSpeak by remember { mutableStateOf(true) }
    var alarmRepeatDays by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var dialogInitialHour by remember { mutableIntStateOf(7) }
    var dialogInitialMinute by remember { mutableIntStateOf(0) }

    val weekDays = remember {
        listOf(
            Calendar.SUNDAY to ("রবি" to "Sun"),
            Calendar.MONDAY to ("সোম" to "Mon"),
            Calendar.TUESDAY to ("মঙ্গল" to "Tue"),
            Calendar.WEDNESDAY to ("বুধ" to "Wed"),
            Calendar.THURSDAY to ("বৃহ" to "Thu"),
            Calendar.FRIDAY to ("শুক্র" to "Fri"),
            Calendar.SATURDAY to ("শনি" to "Sat"),
        )
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { }
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (alarms.isEmpty()) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Alarm, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                        Text(
                            text = if (isBn) "কোনো অ্যালার্ম নেই। নতুন অ্যালার্ম যোগ করতে + বাটনে চাপ দিন।"
                            else "No alarms set yet. Tap + to create an alarm.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                alarms.forEach { alarm ->
                    val h12 = if (alarm.hour % 12 == 0) 12 else alarm.hour % 12
                    val amPm = if (alarm.hour < 12) (if (isBn) "সকাল" else "AM") else (if (isBn) "বিকাল/রাত" else "PM")
                    val timeStr = "%02d:%02d".format(h12, alarm.minute)
                    val repeatSummary = if (alarm.repeatDays.isEmpty()) {
                        if (isBn) "একবার" else "Once"
                    } else if (alarm.repeatDays.size == 7) {
                        if (isBn) "প্রতিদিন" else "Every day"
                    } else {
                        weekDays.filter { it.first in alarm.repeatDays }
                            .joinToString(", ") { if (isBn) it.second.first else it.second.second }
                    }

                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = 14.dp,
                        onClick = {
                            editingAlarmId = alarm.id
                            dialogInitialHour = alarm.hour
                            dialogInitialMinute = alarm.minute
                            alarmLabel = alarm.label
                            alarmVibrate = alarm.vibrate
                            alarmSpeak = alarm.speakLabel
                            alarmRepeatDays = alarm.repeatDays
                            showDialog = true
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${if (isBn) BengaliCalendar.toBengaliDigits(timeStr) else timeStr} $amPm",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (alarm.isEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(alarm.label, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = buildString {
                                        append(repeatSummary)
                                        if (alarm.speakLabel) append(if (isBn) " • ভয়েস" else " • Voice")
                                        if (alarm.vibrate) append(if (isBn) " • ভাইব্রেট" else " • Vibrate")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(
                                    checked = alarm.isEnabled,
                                    onCheckedChange = { onToggleAlarm(alarm.id, it) }
                                )
                                IconButton(onClick = { onDeleteAlarm(alarm.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete alarm", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(72.dp))
        }

        FloatingActionButton(
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val granted = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!granted) notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                editingAlarmId = null
                dialogInitialHour = 7
                dialogInitialMinute = 0
                alarmLabel = ""
                alarmVibrate = true
                alarmSpeak = true
                alarmRepeatDays = emptySet()
                showDialog = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_alarm_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = if (isBn) "অ্যালার্ম যোগ করুন" else "Add Alarm")
        }
    }

    if (showDialog) {
        val timePickerState = rememberTimePickerState(
            initialHour = dialogInitialHour,
            initialMinute = dialogInitialMinute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = {
                Text(
                    if (editingAlarmId != null) {
                        if (isBn) "অ্যালার্ম সম্পাদনা করুন" else "Edit Alarm"
                    } else {
                        if (isBn) "নতুন অ্যালার্ম সেট করুন" else "Add Alarm"
                    }
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TimePicker(state = timePickerState)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = alarmLabel,
                        onValueChange = { alarmLabel = it },
                        label = { Text(if (isBn) "লেবেল" else "Label") },
                        placeholder = { Text(if (isBn) "যেমন: ফজরের নামাজ / ব্যায়াম" else "e.g. Morning Walk") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (isBn) "পুনরাবৃত্তির দিনসমূহ (খালি রাখলে একবার)" else "Repeat Days (empty = once)",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(4.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        weekDays.forEach { (dayConst, labels) ->
                            val selected = dayConst in alarmRepeatDays
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    alarmRepeatDays = if (selected) alarmRepeatDays - dayConst else alarmRepeatDays + dayConst
                                },
                                label = { Text(if (isBn) labels.first else labels.second) }
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    SettingSwitchRow(
                        title = if (isBn) "ভাইব্রেশন" else "Vibrate",
                        checked = alarmVibrate,
                        onCheckedChange = { alarmVibrate = it }
                    )
                    SettingSwitchRow(
                        title = if (isBn) "সময় ও লেবেল বলে শোনাও" else "Speak Time & Label",
                        checked = alarmSpeak,
                        onCheckedChange = { alarmSpeak = it }
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val id = editingAlarmId ?: (System.currentTimeMillis() % 100000).toInt().coerceAtLeast(10)
                        onAddAlarm(
                            AlarmItem(
                                id = id,
                                hour = timePickerState.hour,
                                minute = timePickerState.minute,
                                label = alarmLabel.ifBlank { if (isBn) "অ্যালার্ম" else "Alarm" },
                                isEnabled = true,
                                vibrate = alarmVibrate,
                                speakLabel = alarmSpeak,
                                repeatDays = alarmRepeatDays
                            )
                        )
                        showDialog = false
                    },
                    modifier = Modifier.testTag("confirm_save_alarm_button")
                ) { Text(if (isBn) "সেভ" else "Save") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text(if (isBn) "বাতিল" else "Cancel") }
            }
        )
    }
}

@Composable
private fun WorldClockTab(
    settings: ClockSettings,
    dialBitmap: Bitmap?,
    isBn: Boolean,
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val miniSettings = remember(settings) {
        settings.copy(
            marqueeEnabled = false,
            showDate = false,
            showSecondHand = true,
            smoothSecondHand = false
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        DefaultWorldClockCities.forEach { city ->
            val tz = remember(city.timeZoneId) { TimeZone.getTimeZone(city.timeZoneId) }
            val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
            val digital = BengaliCalendar.formatDigitalTime(cal, settings.is24Hour, useBengaliDigits = isBn, includeSeconds = false)
            val date = BengaliCalendar.getFullDate(cal, settings.banglaCalendarMode)

            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    LiveAnalogClock(
                        settings = miniSettings,
                        dialBitmap = dialBitmap,
                        overrideCalendar = cal,
                        showSecondHand = true,
                        animateLive = false,
                        modifier = Modifier.size(64.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Text(if (isBn) city.nameBn else city.nameEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = if (isBn) "${date.weekdayBn} • ${date.englishInBanglaLine()}" else "${date.weekdayEn} • ${date.englishLine()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = digital,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun DigitalClockTab(
    settings: ClockSettings,
    battery: BatteryStatus,
    isBn: Boolean,
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val cal = remember(nowMillis) { Calendar.getInstance().apply { timeInMillis = nowMillis } }
    val date = remember(cal.get(Calendar.DAY_OF_YEAR), settings.banglaCalendarMode) {
        BengaliCalendar.getFullDate(cal, settings.banglaCalendarMode)
    }
    val timeStr = BengaliCalendar.formatDigitalTime(cal, settings.is24Hour, useBengaliDigits = isBn, includeSeconds = true)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 28.dp,
            contentPadding = 32.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
                Text(
                    text = timeStr,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Text(date.weekdayBn, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text(date.banglaLine(), style = MaterialTheme.typography.titleMedium)
                Text(date.englishInBanglaLine(), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(date.hijriInBanglaLine(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Spacer(Modifier.height(6.dp))
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                            contentDescription = "Battery",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isBn) "ব্যাটারি: ${BengaliCalendar.toBengaliDigits(battery.percentage)}%"
                            else "Battery: ${battery.percentage}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}
