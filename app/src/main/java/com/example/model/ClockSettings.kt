package com.example.model

import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class AppLanguage(val labelBn: String, val labelEn: String) {
    BENGALI("বাংলা", "Bengali"),
    ENGLISH("ইংরেজি", "English")
}

enum class AppThemeMode(val labelBn: String, val labelEn: String) {
    DARK("ডার্ক", "Dark"),
    LIGHT("লাইট", "Light")
}

enum class NumeralStyle(val labelBn: String, val labelEn: String) {
    BENGALI("বাংলা", "Bengali"),
    ENGLISH("ইংরেজি", "English"),
    ROMAN("রোমান", "Roman"),
    MINIMAL_DOTS("ডট/লাইন", "Minimal")
}

enum class ClockDesignStyle(val labelBn: String, val labelEn: String) {
    ROYAL_CLASSIC("রয়্যাল ক্লাসিক", "Royal Classic"),
    SWISS_MINIMAL("সুইস মিনিমাল", "Swiss Minimal"),
    GLASS_AURORA("গ্লাস অরোরা", "Glass Aurora"),
    HERITAGE_RING("হেরিটেজ রিং", "Heritage Ring"),
    CHRONO_SPORT("ক্রোনো স্পোর্ট", "Chrono Sport"),
    BENGAL_LOTUS("বাংলা শাপলা", "Bengal Lotus")
}

enum class HandStyle(val labelBn: String, val labelEn: String) {
    DAUPHINE("ডফিন", "Dauphine"),
    BATON("ব্যাটন", "Baton"),
    CATHEDRAL("ক্যাথিড্রাল", "Cathedral"),
    ARROW("অ্যারো", "Arrow"),
    SLIM_MODERN("স্লিম মডার্ন", "Slim Modern")
}

enum class ClockFontStyle(val labelBn: String, val labelEn: String) {
    HIND_SILIGURI("হিন্দ শিলিগুড়ি", "Hind Siliguri"),
    NOTO_SERIF("নোটো সেরিফ", "Noto Serif"),
    CINZEL("সিনজেল", "Cinzel"),
    JETBRAINS_MONO("মনো", "Mono"),
    PLUS_JAKARTA("জাকার্তা স্যান্স", "Jakarta Sans")
}

enum class MarqueePosition(val labelBn: String, val labelEn: String) {
    TOP("উপরে", "Top"),
    CENTER("মাঝখানে", "Center"),
    BOTTOM("নিচে", "Bottom")
}

enum class DateFormatStyle(val labelBn: String, val labelEn: String) {
    FULL("পূর্ণ তারিখ", "Full"),
    COMPACT("সংক্ষিপ্ত", "Compact"),
    BANGLA_ONLY("শুধু বাংলা", "Bangla Only"),
    BILINGUAL("বাংলা + ইংরেজি", "Bilingual")
}

enum class DatePosition(val labelBn: String, val labelEn: String) {
    BELOW_CLOCK("ঘড়ির নিচে", "Below Clock"),
    INSIDE_DIAL("ডায়ালের ভিতরে", "Inside Dial"),
    ABOVE_CLOCK("ঘড়ির উপরে", "Above Clock")
}

enum class BanglaCalendarMode(val labelBn: String, val labelEn: String) {
    REVISED_2019("বাংলা একাডেমি ২০১৯", "Revised 2019 (BD)"),
    TRADITIONAL("পুরাতন / সনাতন", "Traditional / Pre-2019")
}

enum class DialPhotoSource(val labelBn: String, val labelEn: String) {
    NONE("ছবি নেই", "None"),
    PRESET_AURORA("অরোরা ডায়াল", "Aurora Dial"),
    PRESET_BENGAL("বাংলার রাত", "Bengal Night"),
    CUSTOM_GALLERY("নিজের ছবি", "My Photo")
}

enum class VoiceGender(val labelBn: String, val labelEn: String) {
    FEMALE("নারী কণ্ঠ", "Female"),
    MALE("পুরুষ কণ্ঠ", "Male")
}

enum class WidgetClockMode(val labelBn: String, val labelEn: String) {
    ANALOG("এনালগ", "Analog"),
    DIGITAL("ডিজিটাল", "Digital"),
    BOTH("উভয়", "Both")
}

enum class WallpaperTarget(val labelBn: String, val labelEn: String) {
    HOME_ONLY("শুধু হোম স্ক্রিন", "Home Only"),
    LOCK_ONLY("শুধু লক স্ক্রিন", "Lock Only"),
    BOTH("হোম ও লক উভয়", "Both")
}

enum class ClockThemePreset(
    val id: String,
    val labelBn: String,
    val labelEn: String,
    val dialColor: Long,
    val bezelColor: Long,
    val numeralColor: Long,
    val hourHandColor: Long,
    val minuteHandColor: Long,
    val secondHandColor: Long,
    val textColor: Long,
    val design: ClockDesignStyle,
    val handStyle: HandStyle,
    val bgStartColor: Long,
    val bgEndColor: Long,
) {
    MIDNIGHT_GOLD(
        id = "midnight_gold",
        labelBn = "রাত সোনালি",
        labelEn = "Midnight Gold",
        dialColor = 0xFF0E1525L,
        bezelColor = 0xFFE8B86DL,
        numeralColor = 0xFFF5E6C8L,
        hourHandColor = 0xFFF5E6C8L,
        minuteHandColor = 0xFFE8B86DL,
        secondHandColor = 0xFFD97757L,
        textColor = 0xFFF6D99FL,
        design = ClockDesignStyle.ROYAL_CLASSIC,
        handStyle = HandStyle.DAUPHINE,
        bgStartColor = 0xFF090D16L,
        bgEndColor = 0xFF152038L
    ),
    ROYAL_IVORY(
        id = "royal_ivory",
        labelBn = "রাজকীয় সাদা",
        labelEn = "Royal Ivory",
        dialColor = 0xFFFAF6EEL,
        bezelColor = 0xFF9E6B2EL,
        numeralColor = 0xFF1C2333L,
        hourHandColor = 0xFF1C2333L,
        minuteHandColor = 0xFF9E6B2EL,
        secondHandColor = 0xFFBE123CL,
        textColor = 0xFF7A4E1DL,
        design = ClockDesignStyle.HERITAGE_RING,
        handStyle = HandStyle.CATHEDRAL,
        bgStartColor = 0xFFF6F1E6L,
        bgEndColor = 0xFFE8DFCDL
    ),
    EMERALD_HERITAGE(
        id = "emerald_heritage",
        labelBn = "পান্না ঐতিহ্য",
        labelEn = "Emerald Heritage",
        dialColor = 0xFF072B24L,
        bezelColor = 0xFFE2B862L,
        numeralColor = 0xFFF3E2B8L,
        hourHandColor = 0xFFF3E2B8L,
        minuteHandColor = 0xFFE2B862L,
        secondHandColor = 0xFFFB7185L,
        textColor = 0xFF99F6E4L,
        design = ClockDesignStyle.BENGAL_LOTUS,
        handStyle = HandStyle.DAUPHINE,
        bgStartColor = 0xFF041C17L,
        bgEndColor = 0xFF0B3B31L
    ),
    ROSE_MINIMAL(
        id = "rose_minimal",
        labelBn = "গোলাপি মিনিমাল",
        labelEn = "Rose Minimal",
        dialColor = 0xFF1B1726L,
        bezelColor = 0xFFF4A8B8L,
        numeralColor = 0xFFFFEEF2L,
        hourHandColor = 0xFFFFEEF2L,
        minuteHandColor = 0xFFF4A8B8L,
        secondHandColor = 0xFFFB7185L,
        textColor = 0xFFF9CBD4L,
        design = ClockDesignStyle.SWISS_MINIMAL,
        handStyle = HandStyle.BATON,
        bgStartColor = 0xFF120E1BL,
        bgEndColor = 0xFF281F36L
    ),
    GLASS_AURORA(
        id = "glass_aurora",
        labelBn = "গ্লাস অরোরা",
        labelEn = "Glass Aurora",
        dialColor = 0xB80E1E36L,
        bezelColor = 0xFF38BDF8L,
        numeralColor = 0xFFE0F2FEL,
        hourHandColor = 0xFFFFFFFFL,
        minuteHandColor = 0xFF38BDF8L,
        secondHandColor = 0xFF34D399L,
        textColor = 0xFF7DD3FCL,
        design = ClockDesignStyle.GLASS_AURORA,
        handStyle = HandStyle.ARROW,
        bgStartColor = 0xFF071326L,
        bgEndColor = 0xFF123257L
    ),
    OBSIDIAN_NIGHT(
        id = "obsidian_night",
        labelBn = "নাইট মোড",
        labelEn = "Obsidian Night",
        dialColor = 0xFF020305L,
        bezelColor = 0xFFF59E0BL,
        numeralColor = 0xFFFBBF24L,
        hourHandColor = 0xFFF59E0BL,
        minuteHandColor = 0xFFFCD34DL,
        secondHandColor = 0xFFEF4444L,
        textColor = 0xFFFDE68AL,
        design = ClockDesignStyle.CHRONO_SPORT,
        handStyle = HandStyle.SLIM_MODERN,
        bgStartColor = 0xFF000000L,
        bgEndColor = 0xFF080A0FL
    )
}

@Immutable
data class ClockSettings(
    // General App Theme & Language
    val language: AppLanguage = AppLanguage.BENGALI,
    val appThemeMode: AppThemeMode = AppThemeMode.DARK,
    val activeThemeId: String = ClockThemePreset.MIDNIGHT_GOLD.id,

    // Clock Core
    val is24Hour: Boolean = false,
    val smoothSecondHand: Boolean = true,
    val showSecondHand: Boolean = true,
    val numeralStyle: NumeralStyle = NumeralStyle.BENGALI,
    val clockDesign: ClockDesignStyle = ClockDesignStyle.ROYAL_CLASSIC,
    val handStyle: HandStyle = HandStyle.DAUPHINE,
    val clockSizeScale: Float = 0.92f, // 0.65f..1.05f
    val clockOffsetX: Float = 0f, // -40f..40f dp
    val clockOffsetY: Float = 0f, // -40f..40f dp
    val borderWidthDp: Float = 5f, // 1f..12f
    val showShadow: Boolean = true,
    val dialTransparency: Float = 1.0f, // 0.15f..1.0f

    // Clock Colors
    val dialColor: Long = ClockThemePreset.MIDNIGHT_GOLD.dialColor,
    val bezelColor: Long = ClockThemePreset.MIDNIGHT_GOLD.bezelColor,
    val numeralColor: Long = ClockThemePreset.MIDNIGHT_GOLD.numeralColor,
    val hourHandColor: Long = ClockThemePreset.MIDNIGHT_GOLD.hourHandColor,
    val minuteHandColor: Long = ClockThemePreset.MIDNIGHT_GOLD.minuteHandColor,
    val secondHandColor: Long = ClockThemePreset.MIDNIGHT_GOLD.secondHandColor,
    val bgStartColor: Long = ClockThemePreset.MIDNIGHT_GOLD.bgStartColor,
    val bgEndColor: Long = ClockThemePreset.MIDNIGHT_GOLD.bgEndColor,

    // Dial Background Photo
    val photoSource: DialPhotoSource = DialPhotoSource.PRESET_AURORA,
    val customPhotoPath: String? = null,
    val photoZoom: Float = 1.0f, // 1.0f..2.5f
    val photoOffsetX: Float = 0f, // -1f..1f
    val photoOffsetY: Float = 0f, // -1f..1f
    val photoBrightness: Float = 0.85f, // 0.2f..1.6f
    val photoBlurDp: Float = 0f, // 0f..16f
    val photoAlpha: Float = 0.65f, // 0.0f..1.0f
    val photoCenterCrop: Boolean = true,

    // Moving Text Inside Clock Dial
    val marqueeEnabled: Boolean = true,
    val marqueeText: String = "এখনই শুরু করো\nShimu",
    val marqueeIsMoving: Boolean = true,
    val marqueeSpeed: Float = 1.0f, // 0.3f..2.8f
    val marqueePosition: MarqueePosition = MarqueePosition.BOTTOM,
    val marqueeFontStyle: ClockFontStyle = ClockFontStyle.HIND_SILIGURI,
    val marqueeFontSizeSp: Float = 13f, // 9f..20f
    val marqueeTextColor: Long = ClockThemePreset.MIDNIGHT_GOLD.textColor,
    val marqueeTransparentBg: Boolean = true,

    // Bengali & English Date & Calendar
    val showDate: Boolean = true,
    val showWeekday: Boolean = true,
    val showBanglaDate: Boolean = true,
    val showEnglishDate: Boolean = true,
    val showHijriDate: Boolean = true,
    val dateFormat: DateFormatStyle = DateFormatStyle.FULL,
    val datePosition: DatePosition = DatePosition.BELOW_CLOCK,
    val banglaCalendarMode: BanglaCalendarMode = BanglaCalendarMode.REVISED_2019,
    val showDigitalReadout: Boolean = true,
    val showBatteryIndicator: Boolean = true,

    // Voice Time Announcement
    val voiceEnabled: Boolean = false,
    val voiceIntervalMinutes: Int = 30, // 1, 5, 15, 30, 60 or custom
    val voiceLanguage: AppLanguage = AppLanguage.BENGALI,
    val voiceGender: VoiceGender = VoiceGender.FEMALE,
    val voiceSpeed: Float = 0.95f, // 0.5f..1.6f
    val voiceVolume: Float = 0.9f, // 0.1f..1.0f
    val voiceStartHour: Int = 6,
    val voiceEndHour: Int = 23,
    val voiceSpecificWindowEnabled: Boolean = false,

    // Widget & Wallpaper & Display
    val widgetClockMode: WidgetClockMode = WidgetClockMode.BOTH,
    val widgetTransparentBg: Boolean = false,
    val widgetShowBanglaDate: Boolean = true,
    val widgetUsePhoto: Boolean = true,
    val wallpaperTarget: WallpaperTarget = WallpaperTarget.BOTH,
    val aodEnabled: Boolean = false,
    val aodBrightness: Float = 0.35f, // 0.08f..1.0f
    val screenBrightness: Float = -1f, // -1f means system default
) {
    fun applyPreset(preset: ClockThemePreset): ClockSettings = copy(
        activeThemeId = preset.id,
        dialColor = preset.dialColor,
        bezelColor = preset.bezelColor,
        numeralColor = preset.numeralColor,
        hourHandColor = preset.hourHandColor,
        minuteHandColor = preset.minuteHandColor,
        secondHandColor = preset.secondHandColor,
        marqueeTextColor = preset.textColor,
        clockDesign = preset.design,
        handStyle = preset.handStyle,
        bgStartColor = preset.bgStartColor,
        bgEndColor = preset.bgEndColor,
        appThemeMode = if (preset == ClockThemePreset.ROYAL_IVORY) AppThemeMode.LIGHT else AppThemeMode.DARK,
        photoSource = if (preset == ClockThemePreset.GLASS_AURORA) DialPhotoSource.PRESET_AURORA
        else if (preset == ClockThemePreset.OBSIDIAN_NIGHT) DialPhotoSource.NONE
        else photoSource
    )

    fun toJson(): JSONObject = JSONObject().apply {
        put("language", language.name)
        put("appThemeMode", appThemeMode.name)
        put("activeThemeId", activeThemeId)
        put("is24Hour", is24Hour)
        put("smoothSecondHand", smoothSecondHand)
        put("showSecondHand", showSecondHand)
        put("numeralStyle", numeralStyle.name)
        put("clockDesign", clockDesign.name)
        put("handStyle", handStyle.name)
        put("clockSizeScale", clockSizeScale.toDouble())
        put("clockOffsetX", clockOffsetX.toDouble())
        put("clockOffsetY", clockOffsetY.toDouble())
        put("borderWidthDp", borderWidthDp.toDouble())
        put("showShadow", showShadow)
        put("dialTransparency", dialTransparency.toDouble())
        put("dialColor", dialColor)
        put("bezelColor", bezelColor)
        put("numeralColor", numeralColor)
        put("hourHandColor", hourHandColor)
        put("minuteHandColor", minuteHandColor)
        put("secondHandColor", secondHandColor)
        put("bgStartColor", bgStartColor)
        put("bgEndColor", bgEndColor)
        put("photoSource", photoSource.name)
        put("customPhotoPath", customPhotoPath ?: "")
        put("photoZoom", photoZoom.toDouble())
        put("photoOffsetX", photoOffsetX.toDouble())
        put("photoOffsetY", photoOffsetY.toDouble())
        put("photoBrightness", photoBrightness.toDouble())
        put("photoBlurDp", photoBlurDp.toDouble())
        put("photoAlpha", photoAlpha.toDouble())
        put("photoCenterCrop", photoCenterCrop)
        put("marqueeEnabled", marqueeEnabled)
        put("marqueeText", marqueeText)
        put("marqueeIsMoving", marqueeIsMoving)
        put("marqueeSpeed", marqueeSpeed.toDouble())
        put("marqueePosition", marqueePosition.name)
        put("marqueeFontStyle", marqueeFontStyle.name)
        put("marqueeFontSizeSp", marqueeFontSizeSp.toDouble())
        put("marqueeTextColor", marqueeTextColor)
        put("marqueeTransparentBg", marqueeTransparentBg)
        put("showDate", showDate)
        put("showWeekday", showWeekday)
        put("showBanglaDate", showBanglaDate)
        put("showEnglishDate", showEnglishDate)
        put("showHijriDate", showHijriDate)
        put("dateFormat", dateFormat.name)
        put("datePosition", datePosition.name)
        put("banglaCalendarMode", banglaCalendarMode.name)
        put("showDigitalReadout", showDigitalReadout)
        put("showBatteryIndicator", showBatteryIndicator)
        put("voiceEnabled", voiceEnabled)
        put("voiceIntervalMinutes", voiceIntervalMinutes)
        put("voiceLanguage", voiceLanguage.name)
        put("voiceGender", voiceGender.name)
        put("voiceSpeed", voiceSpeed.toDouble())
        put("voiceVolume", voiceVolume.toDouble())
        put("voiceStartHour", voiceStartHour)
        put("voiceEndHour", voiceEndHour)
        put("voiceSpecificWindowEnabled", voiceSpecificWindowEnabled)
        put("widgetClockMode", widgetClockMode.name)
        put("widgetTransparentBg", widgetTransparentBg)
        put("widgetShowBanglaDate", widgetShowBanglaDate)
        put("widgetUsePhoto", widgetUsePhoto)
        put("wallpaperTarget", wallpaperTarget.name)
        put("aodEnabled", aodEnabled)
        put("aodBrightness", aodBrightness.toDouble())
        put("screenBrightness", screenBrightness.toDouble())
    }

    companion object {
        private inline fun <reified T : Enum<T>> JSONObject.optEnum(key: String, default: T): T {
            val raw = optString(key, default.name)
            return enumValues<T>().firstOrNull { it.name == raw } ?: default
        }

        fun fromJson(jsonStr: String?): ClockSettings {
            if (jsonStr.isNullOrBlank()) return ClockSettings()
            return try {
                val obj = JSONObject(jsonStr)
                val d = ClockSettings()
                ClockSettings(
                    language = obj.optEnum("language", d.language),
                    appThemeMode = obj.optEnum("appThemeMode", d.appThemeMode),
                    activeThemeId = obj.optString("activeThemeId", d.activeThemeId),
                    is24Hour = obj.optBoolean("is24Hour", d.is24Hour),
                    smoothSecondHand = obj.optBoolean("smoothSecondHand", d.smoothSecondHand),
                    showSecondHand = obj.optBoolean("showSecondHand", d.showSecondHand),
                    numeralStyle = obj.optEnum("numeralStyle", d.numeralStyle),
                    clockDesign = obj.optEnum("clockDesign", d.clockDesign),
                    handStyle = obj.optEnum("handStyle", d.handStyle),
                    clockSizeScale = obj.optDouble("clockSizeScale", d.clockSizeScale.toDouble()).toFloat().coerceIn(0.6f, 1.1f),
                    clockOffsetX = obj.optDouble("clockOffsetX", d.clockOffsetX.toDouble()).toFloat().coerceIn(-50f, 50f),
                    clockOffsetY = obj.optDouble("clockOffsetY", d.clockOffsetY.toDouble()).toFloat().coerceIn(-50f, 50f),
                    borderWidthDp = obj.optDouble("borderWidthDp", d.borderWidthDp.toDouble()).toFloat().coerceIn(1f, 14f),
                    showShadow = obj.optBoolean("showShadow", d.showShadow),
                    dialTransparency = obj.optDouble("dialTransparency", d.dialTransparency.toDouble()).toFloat().coerceIn(0.15f, 1f),
                    dialColor = obj.optLong("dialColor", d.dialColor),
                    bezelColor = obj.optLong("bezelColor", d.bezelColor),
                    numeralColor = obj.optLong("numeralColor", d.numeralColor),
                    hourHandColor = obj.optLong("hourHandColor", d.hourHandColor),
                    minuteHandColor = obj.optLong("minuteHandColor", d.minuteHandColor),
                    secondHandColor = obj.optLong("secondHandColor", d.secondHandColor),
                    bgStartColor = obj.optLong("bgStartColor", d.bgStartColor),
                    bgEndColor = obj.optLong("bgEndColor", d.bgEndColor),
                    photoSource = obj.optEnum("photoSource", d.photoSource),
                    customPhotoPath = obj.optString("customPhotoPath", "").ifBlank { null },
                    photoZoom = obj.optDouble("photoZoom", d.photoZoom.toDouble()).toFloat().coerceIn(1f, 2.5f),
                    photoOffsetX = obj.optDouble("photoOffsetX", d.photoOffsetX.toDouble()).toFloat().coerceIn(-1f, 1f),
                    photoOffsetY = obj.optDouble("photoOffsetY", d.photoOffsetY.toDouble()).toFloat().coerceIn(-1f, 1f),
                    photoBrightness = obj.optDouble("photoBrightness", d.photoBrightness.toDouble()).toFloat().coerceIn(0.2f, 1.6f),
                    photoBlurDp = obj.optDouble("photoBlurDp", d.photoBlurDp.toDouble()).toFloat().coerceIn(0f, 16f),
                    photoAlpha = obj.optDouble("photoAlpha", d.photoAlpha.toDouble()).toFloat().coerceIn(0f, 1f),
                    photoCenterCrop = obj.optBoolean("photoCenterCrop", d.photoCenterCrop),
                    marqueeEnabled = obj.optBoolean("marqueeEnabled", d.marqueeEnabled),
                    marqueeText = obj.optString("marqueeText", d.marqueeText),
                    marqueeIsMoving = obj.optBoolean("marqueeIsMoving", d.marqueeIsMoving),
                    marqueeSpeed = obj.optDouble("marqueeSpeed", d.marqueeSpeed.toDouble()).toFloat().coerceIn(0.3f, 2.8f),
                    marqueePosition = obj.optEnum("marqueePosition", d.marqueePosition),
                    marqueeFontStyle = obj.optEnum("marqueeFontStyle", d.marqueeFontStyle),
                    marqueeFontSizeSp = obj.optDouble("marqueeFontSizeSp", d.marqueeFontSizeSp.toDouble()).toFloat().coerceIn(9f, 20f),
                    marqueeTextColor = obj.optLong("marqueeTextColor", d.marqueeTextColor),
                    marqueeTransparentBg = obj.optBoolean("marqueeTransparentBg", d.marqueeTransparentBg),
                    showDate = obj.optBoolean("showDate", d.showDate),
                    showWeekday = obj.optBoolean("showWeekday", d.showWeekday),
                    showBanglaDate = obj.optBoolean("showBanglaDate", d.showBanglaDate),
                    showEnglishDate = obj.optBoolean("showEnglishDate", d.showEnglishDate),
                    showHijriDate = obj.optBoolean("showHijriDate", d.showHijriDate),
                    dateFormat = obj.optEnum("dateFormat", d.dateFormat),
                    datePosition = obj.optEnum("datePosition", d.datePosition),
                    banglaCalendarMode = obj.optEnum("banglaCalendarMode", d.banglaCalendarMode),
                    showDigitalReadout = obj.optBoolean("showDigitalReadout", d.showDigitalReadout),
                    showBatteryIndicator = obj.optBoolean("showBatteryIndicator", d.showBatteryIndicator),
                    voiceEnabled = obj.optBoolean("voiceEnabled", d.voiceEnabled),
                    voiceIntervalMinutes = obj.optInt("voiceIntervalMinutes", d.voiceIntervalMinutes).coerceIn(1, 720),
                    voiceLanguage = obj.optEnum("voiceLanguage", d.voiceLanguage),
                    voiceGender = obj.optEnum("voiceGender", d.voiceGender),
                    voiceSpeed = obj.optDouble("voiceSpeed", d.voiceSpeed.toDouble()).toFloat().coerceIn(0.5f, 1.6f),
                    voiceVolume = obj.optDouble("voiceVolume", d.voiceVolume.toDouble()).toFloat().coerceIn(0.1f, 1f),
                    voiceStartHour = obj.optInt("voiceStartHour", d.voiceStartHour).coerceIn(0, 23),
                    voiceEndHour = obj.optInt("voiceEndHour", d.voiceEndHour).coerceIn(0, 23),
                    voiceSpecificWindowEnabled = obj.optBoolean("voiceSpecificWindowEnabled", d.voiceSpecificWindowEnabled),
                    widgetClockMode = obj.optEnum("widgetClockMode", d.widgetClockMode),
                    widgetTransparentBg = obj.optBoolean("widgetTransparentBg", d.widgetTransparentBg),
                    widgetShowBanglaDate = obj.optBoolean("widgetShowBanglaDate", d.widgetShowBanglaDate),
                    widgetUsePhoto = obj.optBoolean("widgetUsePhoto", d.widgetUsePhoto),
                    wallpaperTarget = obj.optEnum("wallpaperTarget", d.wallpaperTarget),
                    aodEnabled = obj.optBoolean("aodEnabled", d.aodEnabled),
                    aodBrightness = obj.optDouble("aodBrightness", d.aodBrightness.toDouble()).toFloat().coerceIn(0.08f, 1f),
                    screenBrightness = obj.optDouble("screenBrightness", d.screenBrightness.toDouble()).toFloat(),
                )
            } catch (_: Exception) {
                ClockSettings()
            }
        }
    }
}

@Immutable
data class SavedDesign(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val isFavorite: Boolean = false,
    val savedAtMillis: Long = System.currentTimeMillis(),
    val settingsJson: String,
) {
    companion object {
        fun listToJson(list: List<SavedDesign>): String {
            val arr = JSONArray()
            list.forEach { item ->
                arr.put(JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("isFavorite", item.isFavorite)
                    put("savedAtMillis", item.savedAtMillis)
                    put("settingsJson", item.settingsJson)
                })
            }
            return arr.toString()
        }

        fun listFromJson(jsonStr: String?): List<SavedDesign> {
            if (jsonStr.isNullOrBlank()) return emptyList()
            return try {
                val arr = JSONArray(jsonStr)
                buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
                            SavedDesign(
                                id = o.optString("id", UUID.randomUUID().toString()),
                                name = o.optString("name", "Custom Design"),
                                isFavorite = o.optBoolean("isFavorite", false),
                                savedAtMillis = o.optLong("savedAtMillis", 0L),
                                settingsJson = o.optString("settingsJson", "{}"),
                            )
                        )
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}

@Immutable
data class AlarmItem(
    val id: Int,
    val hour: Int,
    val minute: Int,
    val label: String = "অ্যালার্ম",
    val isEnabled: Boolean = true,
    val vibrate: Boolean = true,
    val speakLabel: Boolean = true,
    val repeatDays: Set<Int> = emptySet(), // Calendar.SUNDAY..SATURDAY; empty = one-time
) {
    companion object {
        fun listToJson(list: List<AlarmItem>): String {
            val arr = JSONArray()
            list.forEach { item ->
                arr.put(JSONObject().apply {
                    put("id", item.id)
                    put("hour", item.hour)
                    put("minute", item.minute)
                    put("label", item.label)
                    put("isEnabled", item.isEnabled)
                    put("vibrate", item.vibrate)
                    put("speakLabel", item.speakLabel)
                    val daysArr = JSONArray()
                    item.repeatDays.sorted().forEach { daysArr.put(it) }
                    put("repeatDays", daysArr)
                })
            }
            return arr.toString()
        }

        fun listFromJson(jsonStr: String?): List<AlarmItem> {
            if (jsonStr.isNullOrBlank()) return emptyList()
            return try {
                val arr = JSONArray(jsonStr)
                buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        val daysJson = o.optJSONArray("repeatDays")
                        val days = mutableSetOf<Int>()
                        if (daysJson != null) {
                            for (j in 0 until daysJson.length()) {
                                days.add(daysJson.getInt(j))
                            }
                        }
                        add(
                            AlarmItem(
                                id = o.getInt("id"),
                                hour = o.getInt("hour"),
                                minute = o.getInt("minute"),
                                label = o.optString("label", "অ্যালার্ম"),
                                isEnabled = o.optBoolean("isEnabled", true),
                                vibrate = o.optBoolean("vibrate", true),
                                speakLabel = o.optBoolean("speakLabel", true),
                                repeatDays = days,
                            )
                        )
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}

@Immutable
data class WorldClockCity(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val timeZoneId: String,
)

val DefaultWorldClockCities = listOf(
    WorldClockCity("dhaka", "ঢাকা", "Dhaka", "Asia/Dhaka"),
    WorldClockCity("kolkata", "কলকাতা", "Kolkata", "Asia/Kolkata"),
    WorldClockCity("mecca", "মক্কা", "Mecca", "Asia/Riyadh"),
    WorldClockCity("dubai", "দুবাই", "Dubai", "Asia/Dubai"),
    WorldClockCity("london", "লন্ডন", "London", "Europe/London"),
    WorldClockCity("new_york", "নিউ ইয়র্ক", "New York", "America/New_York"),
    WorldClockCity("tokyo", "টোকিও", "Tokyo", "Asia/Tokyo"),
    WorldClockCity("sydney", "সিডনি", "Sydney", "Australia/Sydney"),
)
