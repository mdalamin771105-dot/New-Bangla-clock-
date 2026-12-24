package com.example

import com.example.model.AlarmItem
import com.example.model.AppLanguage
import com.example.model.BanglaCalendarMode
import com.example.model.ClockSettings
import com.example.model.MarqueePosition
import com.example.model.NumeralStyle
import com.example.util.BengaliCalendar
import com.example.util.VoiceTimeFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
class SmartClockLogicTest {

    @Test
    fun bengaliCalendar_dec24_2026_revised2019MatchesNinePoush() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 24, 10, 30, 0)
        }
        val full = BengaliCalendar.getFullDate(cal, BanglaCalendarMode.REVISED_2019)
        assertEquals("বৃহস্পতিবার", full.weekdayBn)
        assertEquals(9, full.banglaDay)
        assertEquals("পৌষ", full.banglaMonthBn)
        assertEquals(1433, full.banglaYear)
        assertEquals("৯ পৌষ ১৪৩৩ বঙ্গাব্দ", full.banglaLine())
        assertEquals("২৪ ডিসেম্বর ২০২৬", full.englishInBanglaLine())
    }

    @Test
    fun bengaliCalendar_dec24_2026_traditionalMatchesTenPoush() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 24, 10, 30, 0)
        }
        val full = BengaliCalendar.getFullDate(cal, BanglaCalendarMode.TRADITIONAL)
        assertEquals("বৃহস্পতিবার", full.weekdayBn)
        assertEquals(10, full.banglaDay)
        assertEquals("পৌষ", full.banglaMonthBn)
        assertEquals(1433, full.banglaYear)
        assertEquals("১০ পৌষ ১৪৩৩ বঙ্গাব্দ", full.banglaLine())
    }

    @Test
    fun bengaliCalendar_pohelaBoishakh_isApril14() {
        val (year, month0, day) = BengaliCalendar.gregorianToBangla(2026, 4, 14)
        assertEquals(1433, year)
        assertEquals(0, month0) // বৈশাখ
        assertEquals(1, day)
    }

    @Test
    fun bengaliCalendar_chaitraLastDay_isApril13() {
        val (year, month0, day) = BengaliCalendar.gregorianToBangla(2026, 4, 13)
        assertEquals(1432, year)
        assertEquals(11, month0) // চৈত্র
        assertEquals(30, day)
    }

    @Test
    fun voiceTimeFormatter_bengaliAnnouncementExactPhrase() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 24, 7, 30, 0)
        }
        val phrase = VoiceTimeFormatter.formatAnnouncement(cal, AppLanguage.BENGALI)
        assertEquals("এখন সময় সকাল সাতটা ত্রিশ মিনিট।", phrase)
    }

    @Test
    fun voiceTimeFormatter_englishAnnouncement() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 24, 9, 5, 0)
        }
        val phrase = VoiceTimeFormatter.formatAnnouncement(cal, AppLanguage.ENGLISH)
        assertEquals("The time is 9 oh 5 AM.", phrase)
    }

    @Test
    fun clockSettings_jsonRoundTripPreservesCustomization() {
        val original = ClockSettings(
            marqueeText = "এখনই শুরু করো\nShimu",
            marqueePosition = MarqueePosition.TOP,
            marqueeSpeed = 1.7f,
            numeralStyle = NumeralStyle.ROMAN,
            banglaCalendarMode = BanglaCalendarMode.TRADITIONAL,
            is24Hour = true,
            voiceIntervalMinutes = 15,
            voiceEnabled = true
        )
        val restored = ClockSettings.fromJson(original.toJson().toString())
        assertEquals(original.marqueeText, restored.marqueeText)
        assertEquals(original.marqueePosition, restored.marqueePosition)
        assertEquals(original.numeralStyle, restored.numeralStyle)
        assertEquals(original.banglaCalendarMode, restored.banglaCalendarMode)
        assertEquals(original.is24Hour, restored.is24Hour)
        assertEquals(original.voiceIntervalMinutes, restored.voiceIntervalMinutes)
        assertTrue(restored.voiceEnabled)
    }

    @Test
    fun alarmItem_jsonRoundTripPreservesRepeatDays() {
        val original = listOf(
            AlarmItem(
                id = 42,
                hour = 6,
                minute = 15,
                label = "ফজরের সময়",
                isEnabled = true,
                vibrate = true,
                speakLabel = true,
                repeatDays = setOf(Calendar.FRIDAY, Calendar.SUNDAY)
            )
        )
        val restored = AlarmItem.listFromJson(AlarmItem.listToJson(original))
        assertEquals(1, restored.size)
        assertEquals(42, restored[0].id)
        assertEquals("ফজরের সময়", restored[0].label)
        assertEquals(setOf(Calendar.FRIDAY, Calendar.SUNDAY), restored[0].repeatDays)
    }
}
