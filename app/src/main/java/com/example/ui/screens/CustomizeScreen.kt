package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.AppThemeMode
import com.example.model.BanglaCalendarMode
import com.example.model.ClockDesignStyle
import com.example.model.ClockFontStyle
import com.example.model.ClockSettings
import com.example.model.ClockThemePreset
import com.example.model.DateFormatStyle
import com.example.model.DatePosition
import com.example.model.DialPhotoSource
import com.example.model.HandStyle
import com.example.model.MarqueePosition
import com.example.model.NumeralStyle
import com.example.model.SavedDesign
import com.example.ui.components.ColorPickerDialog
import com.example.ui.components.GlassCard
import com.example.ui.components.LiveAnalogClock
import kotlin.math.roundToInt

private data class ColorTarget(
    val title: String,
    val initial: Long,
    val onApply: (Long) -> Unit,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomizeScreen(
    settings: ClockSettings,
    dialBitmap: Bitmap?,
    savedDesigns: List<SavedDesign>,
    onUpdateSettings: ((ClockSettings) -> ClockSettings) -> Unit,
    onApplyPreset: (ClockThemePreset) -> Unit,
    onPhotoPicked: (Uri) -> Unit,
    onClearPhoto: () -> Unit,
    onSaveDesign: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onRestoreDesign: (SavedDesign) -> Unit,
    onDeleteDesign: (String) -> Unit,
    onResetDefault: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isBn = settings.language == AppLanguage.BENGALI
    var selectedTab by remember { mutableIntStateOf(0) }
    var colorTarget by remember { mutableStateOf<ColorTarget?>(null) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var saveName by remember { mutableStateOf("") }

    // Zero-permission Android Photo Picker (Google Play Policy Compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let(onPhotoPicked) }
    )

    val tabs = if (isBn) {
        listOf("ডিজাইন", "ছবি", "চলমান লেখা", "তারিখ ও থিম", "সংরক্ষিত")
    } else {
        listOf("Design", "Photo", "Moving Text", "Date & Look", "Saved")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Pinned Live Preview Banner
        Surface(
            color = Color(settings.bgStartColor.toInt()),
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LiveAnalogClock(
                    settings = settings,
                    dialBitmap = dialBitmap,
                    modifier = Modifier
                        .size(126.dp)
                        .testTag("customize_live_preview_clock")
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isBn) "লাইভ প্রিভিউ" else "Live Preview",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(settings.bezelColor.toInt())
                    )
                    Text(
                        text = if (isBn) "যেকোনো পরিবর্তন সাথে সাথেই ঘড়িতে দেখা যাবে"
                        else "Every tweak updates the dial instantaneously",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD1D5DB)
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { showSaveDialog = true },
                            modifier = Modifier.testTag("save_design_button")
                        ) {
                            Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isBn) "সংরক্ষণ" else "Save")
                        }
                    }
                }
            }
        }

        ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label) },
                    modifier = Modifier.testTag("customize_tab_$idx")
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
                0 -> DesignTabContent(settings, isBn, onUpdateSettings, onApplyPreset) { colorTarget = it }
                1 -> PhotoTabContent(
                    settings = settings,
                    isBn = isBn,
                    onUpdateSettings = onUpdateSettings,
                    onPickPhoto = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onClearPhoto = onClearPhoto
                )
                2 -> MovingTextTabContent(settings, isBn, onUpdateSettings) { colorTarget = it }
                3 -> DateLookTabContent(settings, isBn, onUpdateSettings, onResetDefault)
                4 -> SavedDesignsTabContent(
                    designs = savedDesigns,
                    isBn = isBn,
                    onSaveClick = { showSaveDialog = true },
                    onToggleFavorite = onToggleFavorite,
                    onRestore = onRestoreDesign,
                    onDelete = onDeleteDesign
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    colorTarget?.let { target ->
        ColorPickerDialog(
            title = target.title,
            initialColor = target.initial,
            onDismiss = { colorTarget = null },
            onColorSelected = { selectedColor ->
                target.onApply(selectedColor)
                colorTarget = null
            }
        )
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text(if (isBn) "ডিজাইন সংরক্ষণ করুন" else "Save Custom Design") },
            text = {
                OutlinedTextField(
                    value = saveName,
                    onValueChange = { saveName = it },
                    label = { Text(if (isBn) "ডিজাইনের নাম" else "Design Name") },
                    placeholder = { Text(if (isBn) "যেমন: আমার সোনালি ঘড়ি" else "e.g. Golden Classic") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("save_design_name_input")
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveDesign(saveName)
                        saveName = ""
                        showSaveDialog = false
                    },
                    modifier = Modifier.testTag("confirm_save_design_button")
                ) { Text(if (isBn) "সেভ" else "Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text(if (isBn) "বাতিল" else "Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DesignTabContent(
    settings: ClockSettings,
    isBn: Boolean,
    onUpdateSettings: ((ClockSettings) -> ClockSettings) -> Unit,
    onApplyPreset: (ClockThemePreset) -> Unit,
    onPickColor: (ColorTarget) -> Unit,
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(Icons.Rounded.Palette, if (isBn) "ঘড়ির ডিজাইন স্টাইল" else "Clock Design Style")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ClockDesignStyle.entries.forEach { style ->
                FilterChip(
                    selected = settings.clockDesign == style,
                    onClick = { onUpdateSettings { it.copy(clockDesign = style) } },
                    label = { Text(if (isBn) style.labelBn else style.labelEn) }
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        SectionHeader(Icons.Rounded.Tune, if (isBn) "কাঁটার ডিজাইন" else "Hand Style")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            HandStyle.entries.forEach { style ->
                FilterChip(
                    selected = settings.handStyle == style,
                    onClick = { onUpdateSettings { it.copy(handStyle = style) } },
                    label = { Text(if (isBn) style.labelBn else style.labelEn) }
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(if (isBn) "সংখ্যার ধরন" else "Numeral Style", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            NumeralStyle.entries.forEach { style ->
                FilterChip(
                    selected = settings.numeralStyle == style,
                    onClick = { onUpdateSettings { it.copy(numeralStyle = style) } },
                    label = { Text(if (isBn) style.labelBn else style.labelEn) }
                )
            }
        }
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(Icons.Rounded.Tune, if (isBn) "সাইজ, অবস্থান ও অ্যানিমেশন" else "Size, Position & Motion")
        SettingSwitchRow(
            title = if (isBn) "২৪ ঘণ্টা ফরম্যাট" else "24-Hour Dial",
            checked = settings.is24Hour,
            onCheckedChange = { v -> onUpdateSettings { it.copy(is24Hour = v) } }
        )
        SettingSwitchRow(
            title = if (isBn) "Smooth সেকেন্ড কাঁটা" else "Smooth Sweep Second Hand",
            checked = settings.smoothSecondHand,
            onCheckedChange = { v -> onUpdateSettings { it.copy(smoothSecondHand = v) } }
        )
        SettingSwitchRow(
            title = if (isBn) "সেকেন্ড কাঁটা দেখাও" else "Show Second Hand",
            checked = settings.showSecondHand,
            onCheckedChange = { v -> onUpdateSettings { it.copy(showSecondHand = v) } }
        )
        SettingSwitchRow(
            title = if (isBn) "ডায়াল শ্যাডো" else "Outer Shadow",
            checked = settings.showShadow,
            onCheckedChange = { v -> onUpdateSettings { it.copy(showShadow = v) } }
        )
        LabeledSlider(
            label = if (isBn) "ঘড়ির সাইজ: ${(settings.clockSizeScale * 100).roundToInt()}%" else "Clock Size: ${(settings.clockSizeScale * 100).roundToInt()}%",
            value = settings.clockSizeScale,
            range = 0.65f..1.04f,
            onValueChange = { v -> onUpdateSettings { it.copy(clockSizeScale = v) } }
        )
        LabeledSlider(
            label = if (isBn) "অনুভূমিক অবস্থান (X): ${settings.clockOffsetX.roundToInt()} dp" else "Offset X: ${settings.clockOffsetX.roundToInt()} dp",
            value = settings.clockOffsetX,
            range = -40f..40f,
            onValueChange = { v -> onUpdateSettings { it.copy(clockOffsetX = v) } }
        )
        LabeledSlider(
            label = if (isBn) "উল্লম্ব অবস্থান (Y): ${settings.clockOffsetY.roundToInt()} dp" else "Offset Y: ${settings.clockOffsetY.roundToInt()} dp",
            value = settings.clockOffsetY,
            range = -40f..40f,
            onValueChange = { v -> onUpdateSettings { it.copy(clockOffsetY = v) } }
        )
        LabeledSlider(
            label = if (isBn) "বর্ডার প্রস্থ: ${settings.borderWidthDp.roundToInt()} dp" else "Border Width: ${settings.borderWidthDp.roundToInt()} dp",
            value = settings.borderWidthDp,
            range = 1f..12f,
            onValueChange = { v -> onUpdateSettings { it.copy(borderWidthDp = v) } }
        )
        LabeledSlider(
            label = if (isBn) "ডায়ালের স্বচ্ছতা: ${(settings.dialTransparency * 100).roundToInt()}%" else "Dial Opacity: ${(settings.dialTransparency * 100).roundToInt()}%",
            value = settings.dialTransparency,
            range = 0.2f..1f,
            onValueChange = { v -> onUpdateSettings { it.copy(dialTransparency = v) } }
        )
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(Icons.Rounded.Palette, if (isBn) "রং কাস্টমাইজ করুন" else "Custom Colors")
        ColorPickerRow(if (isBn) "ডায়ালের রং" else "Dial Color", settings.dialColor) {
            onPickColor(ColorTarget(if (isBn) "ডায়ালের রং" else "Dial Color", settings.dialColor) { c -> onUpdateSettings { it.copy(dialColor = c) } })
        }
        ColorPickerRow(if (isBn) "বেজেল / বর্ডার রং" else "Bezel Color", settings.bezelColor) {
            onPickColor(ColorTarget(if (isBn) "বেজেল রং" else "Bezel Color", settings.bezelColor) { c -> onUpdateSettings { it.copy(bezelColor = c) } })
        }
        ColorPickerRow(if (isBn) "সংখ্যার রং" else "Numeral Color", settings.numeralColor) {
            onPickColor(ColorTarget(if (isBn) "সংখ্যার রং" else "Numeral Color", settings.numeralColor) { c -> onUpdateSettings { it.copy(numeralColor = c) } })
        }
        ColorPickerRow(if (isBn) "ঘণ্টার কাঁটার রং" else "Hour Hand Color", settings.hourHandColor) {
            onPickColor(ColorTarget(if (isBn) "ঘণ্টার কাঁটা" else "Hour Hand", settings.hourHandColor) { c -> onUpdateSettings { it.copy(hourHandColor = c) } })
        }
        ColorPickerRow(if (isBn) "মিনিটের কাঁটার রং" else "Minute Hand Color", settings.minuteHandColor) {
            onPickColor(ColorTarget(if (isBn) "মিনিটের কাঁটা" else "Minute Hand", settings.minuteHandColor) { c -> onUpdateSettings { it.copy(minuteHandColor = c) } })
        }
        ColorPickerRow(if (isBn) "সেকেন্ডের কাঁটার রং" else "Second Hand Color", settings.secondHandColor) {
            onPickColor(ColorTarget(if (isBn) "সেকেন্ডের কাঁটা" else "Second Hand", settings.secondHandColor) { c -> onUpdateSettings { it.copy(secondHandColor = c) } })
        }
        ColorPickerRow(if (isBn) "ব্যাকগ্রাউন্ড শুরু রং" else "Background Start", settings.bgStartColor) {
            onPickColor(ColorTarget(if (isBn) "ব্যাকগ্রাউন্ড শুরু" else "BG Start", settings.bgStartColor) { c -> onUpdateSettings { it.copy(bgStartColor = c) } })
        }
        ColorPickerRow(if (isBn) "ব্যাকগ্রাউন্ড শেষ রং" else "Background End", settings.bgEndColor) {
            onPickColor(ColorTarget(if (isBn) "ব্যাকগ্রাউন্ড শেষ" else "BG End", settings.bgEndColor) { c -> onUpdateSettings { it.copy(bgEndColor = c) } })
        }
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(if (isBn) "রেডিমেড থিম" else "Quick Presets", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ClockThemePreset.entries.forEach { preset ->
                FilterChip(
                    selected = settings.activeThemeId == preset.id,
                    onClick = { onApplyPreset(preset) },
                    label = { Text(if (isBn) preset.labelBn else preset.labelEn) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PhotoTabContent(
    settings: ClockSettings,
    isBn: Boolean,
    onUpdateSettings: ((ClockSettings) -> ClockSettings) -> Unit,
    onPickPhoto: () -> Unit,
    onClearPhoto: () -> Unit,
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(Icons.Rounded.Image, if (isBn) "ঘড়ির ভিতরে ছবি নির্বাচন" else "Dial Background Photo")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onPickPhoto,
                modifier = Modifier.weight(1f).testTag("pick_gallery_photo_button")
            ) {
                Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isBn) "গ্যালারি থেকে ছবি" else "Pick Photo")
            }
            OutlinedButton(
                onClick = onClearPhoto,
                modifier = Modifier.testTag("clear_photo_button")
            ) {
                Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (isBn) "মুছুন" else "Clear")
            }
        }
        Spacer(Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            DialPhotoSource.entries.forEach { source ->
                FilterChip(
                    selected = settings.photoSource == source,
                    onClick = {
                        if (source == DialPhotoSource.CUSTOM_GALLERY && settings.customPhotoPath == null) {
                            onPickPhoto()
                        } else {
                            onUpdateSettings { it.copy(photoSource = source) }
                        }
                    },
                    label = { Text(if (isBn) source.labelBn else source.labelEn) }
                )
            }
        }
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(Icons.Rounded.Tune, if (isBn) "ছবি সমন্বয় (Zoom, Blur, Brightness)" else "Photo Adjustments")
        SettingSwitchRow(
            title = if (isBn) "সেন্টার ক্রপ (Crop)" else "Center Crop",
            checked = settings.photoCenterCrop,
            onCheckedChange = { v -> onUpdateSettings { it.copy(photoCenterCrop = v) } }
        )
        LabeledSlider(
            label = if (isBn) "জুম: ${String.format("%.1f", settings.photoZoom)}×" else "Zoom: ${String.format("%.1f", settings.photoZoom)}×",
            value = settings.photoZoom,
            range = 1.0f..2.5f,
            onValueChange = { v -> onUpdateSettings { it.copy(photoZoom = v) } }
        )
        LabeledSlider(
            label = if (isBn) "ছবির উজ্জ্বলতা: ${(settings.photoBrightness * 100).roundToInt()}%" else "Brightness: ${(settings.photoBrightness * 100).roundToInt()}%",
            value = settings.photoBrightness,
            range = 0.25f..1.55f,
            onValueChange = { v -> onUpdateSettings { it.copy(photoBrightness = v) } }
        )
        LabeledSlider(
            label = if (isBn) "ব্লার (Blur): ${settings.photoBlurDp.roundToInt()}" else "Blur: ${settings.photoBlurDp.roundToInt()}",
            value = settings.photoBlurDp,
            range = 0f..14f,
            onValueChange = { v -> onUpdateSettings { it.copy(photoBlurDp = v) } }
        )
        LabeledSlider(
            label = if (isBn) "স্বচ্ছতা (Transparency): ${(settings.photoAlpha * 100).roundToInt()}%" else "Opacity: ${(settings.photoAlpha * 100).roundToInt()}%",
            value = settings.photoAlpha,
            range = 0f..1f,
            onValueChange = { v -> onUpdateSettings { it.copy(photoAlpha = v) } }
        )
        LabeledSlider(
            label = if (isBn) "ছবির অবস্থান (X): ${(settings.photoOffsetX * 100).roundToInt()}%" else "Pan X: ${(settings.photoOffsetX * 100).roundToInt()}%",
            value = settings.photoOffsetX,
            range = -0.8f..0.8f,
            onValueChange = { v -> onUpdateSettings { it.copy(photoOffsetX = v) } }
        )
        LabeledSlider(
            label = if (isBn) "ছবির অবস্থান (Y): ${(settings.photoOffsetY * 100).roundToInt()}%" else "Pan Y: ${(settings.photoOffsetY * 100).roundToInt()}%",
            value = settings.photoOffsetY,
            range = -0.8f..0.8f,
            onValueChange = { v -> onUpdateSettings { it.copy(photoOffsetY = v) } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MovingTextTabContent(
    settings: ClockSettings,
    isBn: Boolean,
    onUpdateSettings: ((ClockSettings) -> ClockSettings) -> Unit,
    onPickColor: (ColorTarget) -> Unit,
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(Icons.Rounded.TextFields, if (isBn) "ডায়ালের ভিতরে চলমান লেখা" else "Moving Text Inside Dial")
        SettingSwitchRow(
            title = if (isBn) "ডায়ালে লেখা চালু রাখো" else "Enable Dial Text",
            checked = settings.marqueeEnabled,
            onCheckedChange = { v -> onUpdateSettings { it.copy(marqueeEnabled = v) } }
        )
        SettingSwitchRow(
            title = if (isBn) "চলমান (বাম → ডান অ্যানিমেশন)" else "Moving Animation (Left → Right)",
            checked = settings.marqueeIsMoving,
            onCheckedChange = { v -> onUpdateSettings { it.copy(marqueeIsMoving = v) } }
        )
        SettingSwitchRow(
            title = if (isBn) "লেখার ব্যাকগ্রাউন্ড Transparent" else "Transparent Text Background",
            checked = settings.marqueeTransparentBg,
            onCheckedChange = { v -> onUpdateSettings { it.copy(marqueeTransparentBg = v) } }
        )

        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = settings.marqueeText,
            onValueChange = { txt -> onUpdateSettings { it.copy(marqueeText = txt) } },
            label = { Text(if (isBn) "নিজের লেখা (একাধিক লাইন সমর্থিত)" else "Custom Text (Multi-line)") },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth().testTag("marquee_text_input")
        )
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { onUpdateSettings { it.copy(marqueeText = "এখনই শুরু করো\nShimu") } }) {
                Text(if (isBn) "ডিফল্ট লেখা" else "Reset Default Text")
            }
        }
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(if (isBn) "লেখার অবস্থান" else "Text Position", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MarqueePosition.entries.forEach { pos ->
                FilterChip(
                    selected = settings.marqueePosition == pos,
                    onClick = { onUpdateSettings { it.copy(marqueePosition = pos) } },
                    label = { Text(if (isBn) pos.labelBn else pos.labelEn) }
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(if (isBn) "ফন্ট স্টাইল" else "Font Style", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ClockFontStyle.entries.forEach { font ->
                FilterChip(
                    selected = settings.marqueeFontStyle == font,
                    onClick = { onUpdateSettings { it.copy(marqueeFontStyle = font) } },
                    label = { Text(if (isBn) font.labelBn else font.labelEn) }
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        LabeledSlider(
            label = if (isBn) "ফন্ট সাইজ: ${settings.marqueeFontSizeSp.roundToInt()} sp" else "Font Size: ${settings.marqueeFontSizeSp.roundToInt()} sp",
            value = settings.marqueeFontSizeSp,
            range = 9f..20f,
            onValueChange = { v -> onUpdateSettings { it.copy(marqueeFontSizeSp = v) } }
        )
        LabeledSlider(
            label = if (isBn) "চলার গতি: ${String.format("%.1f", settings.marqueeSpeed)}×" else "Scroll Speed: ${String.format("%.1f", settings.marqueeSpeed)}×",
            value = settings.marqueeSpeed,
            range = 0.3f..2.6f,
            onValueChange = { v -> onUpdateSettings { it.copy(marqueeSpeed = v) } }
        )
        ColorPickerRow(if (isBn) "লেখার রং" else "Text Color", settings.marqueeTextColor) {
            onPickColor(ColorTarget(if (isBn) "লেখার রং" else "Text Color", settings.marqueeTextColor) { c -> onUpdateSettings { it.copy(marqueeTextColor = c) } })
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DateLookTabContent(
    settings: ClockSettings,
    isBn: Boolean,
    onUpdateSettings: ((ClockSettings) -> ClockSettings) -> Unit,
    onResetDefault: () -> Unit,
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(Icons.Rounded.Tune, if (isBn) "বাংলা তারিখ ও ক্যালেন্ডার" else "Date & Calendar")
        SettingSwitchRow(
            title = if (isBn) "তারিখ প্রদর্শন" else "Show Date",
            checked = settings.showDate,
            onCheckedChange = { v -> onUpdateSettings { it.copy(showDate = v) } }
        )
        SettingSwitchRow(
            title = if (isBn) "সপ্তাহের বার" else "Show Weekday",
            checked = settings.showWeekday,
            onCheckedChange = { v -> onUpdateSettings { it.copy(showWeekday = v) } }
        )
        SettingSwitchRow(
            title = if (isBn) "বাংলা তারিখ ও সন" else "Show Bangla Date",
            checked = settings.showBanglaDate,
            onCheckedChange = { v -> onUpdateSettings { it.copy(showBanglaDate = v) } }
        )
        SettingSwitchRow(
            title = if (isBn) "ইংরেজি তারিখ" else "Show English Date",
            checked = settings.showEnglishDate,
            onCheckedChange = { v -> onUpdateSettings { it.copy(showEnglishDate = v) } }
        )
        SettingSwitchRow(
            title = if (isBn) "হিজরি তারিখ (ঐচ্ছিক)" else "Show Hijri Date",
            checked = settings.showHijriDate,
            onCheckedChange = { v -> onUpdateSettings { it.copy(showHijriDate = v) } }
        )
        SettingSwitchRow(
            title = if (isBn) "ডিজিটাল সময় দেখাও" else "Show Digital Time",
            checked = settings.showDigitalReadout,
            onCheckedChange = { v -> onUpdateSettings { it.copy(showDigitalReadout = v) } }
        )
        SettingSwitchRow(
            title = if (isBn) "ব্যাটারি নির্দেশক" else "Show Battery Indicator",
            checked = settings.showBatteryIndicator,
            onCheckedChange = { v -> onUpdateSettings { it.copy(showBatteryIndicator = v) } }
        )

        Spacer(Modifier.height(8.dp))
        Text(if (isBn) "তারিখের ফরম্যাট" else "Date Format", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DateFormatStyle.entries.forEach { fmt ->
                FilterChip(
                    selected = settings.dateFormat == fmt,
                    onClick = { onUpdateSettings { it.copy(dateFormat = fmt) } },
                    label = { Text(if (isBn) fmt.labelBn else fmt.labelEn) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(if (isBn) "তারিখের অবস্থান" else "Date Position", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DatePosition.entries.forEach { pos ->
                FilterChip(
                    selected = settings.datePosition == pos,
                    onClick = { onUpdateSettings { it.copy(datePosition = pos) } },
                    label = { Text(if (isBn) pos.labelBn else pos.labelEn) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(if (isBn) "বাংলা পঞ্জিকা পদ্ধতি" else "Bengali Calendar Mode", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BanglaCalendarMode.entries.forEach { calMode ->
                FilterChip(
                    selected = settings.banglaCalendarMode == calMode,
                    onClick = { onUpdateSettings { it.copy(banglaCalendarMode = calMode) } },
                    label = { Text(if (isBn) calMode.labelBn else calMode.labelEn) },
                    modifier = Modifier.testTag("calendar_mode_${calMode.name.lowercase()}")
                )
            }
        }
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(Icons.Rounded.Palette, if (isBn) "অ্যাপের ভাষা ও থিম মোড" else "Language & Appearance")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppLanguage.entries.forEach { lang ->
                FilterChip(
                    selected = settings.language == lang,
                    onClick = { onUpdateSettings { it.copy(language = lang) } },
                    label = { Text(if (isBn) lang.labelBn else lang.labelEn) }
                )
            }
            AppThemeMode.entries.forEach { mode ->
                FilterChip(
                    selected = settings.appThemeMode == mode,
                    onClick = { onUpdateSettings { it.copy(appThemeMode = mode) } },
                    label = { Text(if (isBn) mode.labelBn else mode.labelEn) }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onResetDefault,
            modifier = Modifier.fillMaxWidth().testTag("reset_default_design_button")
        ) {
            Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (isBn) "সব সেটিংস ডিফল্টে ফিরিয়ে আনুন" else "Reset All to Default")
        }
    }
}

@Composable
private fun SavedDesignsTabContent(
    designs: List<SavedDesign>,
    isBn: Boolean,
    onSaveClick: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onRestore: (SavedDesign) -> Unit,
    onDelete: (String) -> Unit,
) {
    Button(
        onClick = onSaveClick,
        modifier = Modifier.fillMaxWidth().testTag("saved_tab_add_button")
    ) {
        Icon(Icons.Rounded.BookmarkAdd, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(if (isBn) "বর্তমান ডিজাইনটি সেভ করুন" else "Save Current Design")
    }

    if (designs.isEmpty()) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = if (isBn) "এখনো কোনো কাস্টম ডিজাইন সংরক্ষণ করা হয়নি। নিজের পছন্দের ঘড়ি সাজিয়ে এখানে সংরক্ষণ করুন!"
                else "No saved designs yet. Customize your clock and tap Save to keep presets here.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        designs.sortedByDescending { it.isFavorite }.forEach { design ->
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(design.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (design.isFavorite) {
                                if (isBn) "পছন্দের ডিজাইন" else "Favorite"
                            } else {
                                if (isBn) "সংরক্ষিত কাস্টম ডিজাইন" else "Saved Preset"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onToggleFavorite(design.id) }) {
                            Icon(
                                imageVector = if (design.isFavorite) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                                contentDescription = "Favorite",
                                tint = if (design.isFavorite) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onRestore(design) }) {
                            Icon(Icons.Rounded.Restore, contentDescription = "Restore", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { onDelete(design.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun SectionHeader(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = 8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    subtitle: String? = null,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
internal fun LabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Slider(value = value, onValueChange = onValueChange, valueRange = range)
    }
}

@Composable
internal fun ColorPickerRow(
    label: String,
    colorValue: Long,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color(colorValue.toInt()))
                .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
        )
    }
}
